package com.anmo.user.service.impl;

import com.anmo.user.common.BizException;
import com.anmo.user.common.PageResult;
import com.anmo.user.common.enums.OrderStatus;
import com.anmo.user.common.enums.SlotStatus;
import com.anmo.user.dto.CreateOrderRequest;
import com.anmo.user.entity.Address;
import com.anmo.user.entity.Availability;
import com.anmo.user.entity.Order;
import com.anmo.user.entity.ServiceItem;
import com.anmo.user.entity.Technician;
import com.anmo.user.mapper.AddressMapper;
import com.anmo.user.mapper.AvailabilityMapper;
import com.anmo.user.mapper.OrderMapper;
import com.anmo.user.mapper.ServiceItemMapper;
import com.anmo.user.mapper.TechnicianMapper;
import com.anmo.user.service.OrderService;
import com.anmo.user.vo.AddressVO;
import com.anmo.user.vo.OrderVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final TechnicianMapper technicianMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final AvailabilityMapper availabilityMapper;
    private final AddressMapper addressMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public OrderVO create(Long userId, CreateOrderRequest request) {
        ServiceItem service = serviceItemMapper.selectById(request.getServiceId());
        if (service == null || !service.getTechnicianId().equals(request.getTechnicianId())) {
            throw BizException.badRequest("服务项目不属于该技师");
        }
        Technician technician = technicianMapper.selectById(request.getTechnicianId());
        if (technician == null) {
            throw BizException.notFound("技师不存在");
        }
        Address address = addressMapper.selectById(request.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw BizException.notFound("地址不存在");
        }

        Availability slot = resolveSlot(request.getSlotId(), technician.getId());

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTechnicianId(technician.getId());
        order.setServiceId(service.getId());
        order.setAddressSnapshot(writeAddressSnapshot(address));
        order.setAppointmentTime(slot.getStartTime());
        order.setAmount(service.getPrice());
        order.setStatus(OrderStatus.PENDING_PAYMENT.name());
        orderMapper.insert(order);

        // 原子预占：并发抢同一时段时影响行数为 0，抛异常回滚整单
        if (availabilityMapper.bookSlot(slot.getId(), order.getId()) == 0) {
            throw BizException.badRequest("该时段已被预约，请重新选择");
        }
        Order bind = new Order();
        bind.setId(order.getId());
        bind.setAvailabilityId(slot.getId());
        orderMapper.updateById(bind);
        order.setAvailabilityId(slot.getId());

        return loadVO(order);
    }

    @Override
    public OrderVO get(Long userId, Long orderId) {
        return loadVO(requireOwn(userId, orderId));
    }

    @Override
    public PageResult<OrderVO> list(Long userId, String status, long pageNum, long pageSize) {
        OrderStatus orderStatus = parseStatus(status);
        IPage<Order> page = orderMapper.selectPage(new Page<>(pageNum, pageSize),
                Wrappers.<Order>lambdaQuery()
                        .eq(Order::getUserId, userId)
                        .eq(orderStatus != null, Order::getStatus, status)
                        .orderByDesc(Order::getId));
        return PageResult.of(page, this::loadVO);
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order order = requireOwn(userId, orderId);
        transfer(order.getId(), current(order), OrderStatus.CANCELLED);
        if (order.getAvailabilityId() != null) {
            availabilityMapper.releaseSlot(order.getAvailabilityId());
        }
    }

    @Override
    @Transactional
    public void complete(Long userId, Long orderId) {
        Order order = requireOwn(userId, orderId);
        transfer(order.getId(), current(order), OrderStatus.COMPLETED);
    }

    @Override
    @Transactional
    public void markPaid(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        OrderStatus status = current(order);
        if (status == OrderStatus.PAID) {
            // 幂等：渠道重复回调直接视为成功
            return;
        }
        transfer(orderId, status, OrderStatus.PAID);
    }

    @Override
    @Transactional
    public void markReviewed(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        transfer(orderId, current(order), OrderStatus.REVIEWED);
    }

    /**
     * 状态机校验 + 条件更新（WHERE status = from），非法迁移或并发冲突抛错。
     */
    private void transfer(Long orderId, OrderStatus from, OrderStatus to) {
        if (!from.canTransferTo(to)) {
            throw BizException.badRequest("订单当前状态不允许该操作: " + from + " -> " + to);
        }
        Order update = new Order();
        update.setStatus(to.name());
        switch (to) {
            case PAID -> update.setPaidAt(LocalDateTime.now());
            case COMPLETED -> update.setCompletedAt(LocalDateTime.now());
            case CANCELLED -> update.setCancelledAt(LocalDateTime.now());
            default -> {
            }
        }
        int rows = orderMapper.update(update, Wrappers.<Order>lambdaUpdate()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, from.name()));
        if (rows == 0) {
            throw BizException.badRequest("订单状态已变更，请刷新后重试");
        }
    }

    private OrderStatus current(Order order) {
        return OrderStatus.valueOf(order.getStatus());
    }

    private Order requireOwn(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权访问该订单");
        }
        return order;
    }

    private OrderStatus parseStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw BizException.badRequest("非法的订单状态: " + status);
        }
    }

    private Availability resolveSlot(Long slotId, Long technicianId) {
        LocalDateTime now = LocalDateTime.now();
        if (slotId != null) {
            Availability slot = availabilityMapper.selectById(slotId);
            if (slot == null || !slot.getTechnicianId().equals(technicianId)) {
                throw BizException.badRequest("时段不存在");
            }
            if (!SlotStatus.AVAILABLE.name().equals(slot.getStatus()) || slot.getStartTime().isBefore(now)) {
                throw BizException.badRequest("该时段不可预约");
            }
            return slot;
        }
        Availability slot = availabilityMapper.selectOne(Wrappers.<Availability>lambdaQuery()
                .eq(Availability::getTechnicianId, technicianId)
                .eq(Availability::getStatus, SlotStatus.AVAILABLE.name())
                .gt(Availability::getStartTime, now)
                .orderByAsc(Availability::getStartTime)
                .last("LIMIT 1"));
        if (slot == null) {
            throw BizException.badRequest("该技师暂无可约时段");
        }
        return slot;
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(ORDER_NO_FORMAT)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }

    private String writeAddressSnapshot(Address address) {
        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        try {
            return objectMapper.writeValueAsString(vo);
        } catch (JsonProcessingException e) {
            throw new BizException("地址快照序列化失败");
        }
    }

    private OrderVO loadVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        try {
            vo.setAddress(objectMapper.readValue(order.getAddressSnapshot(), AddressVO.class));
        } catch (JsonProcessingException e) {
            vo.setAddress(null);
        }
        Technician tech = technicianMapper.selectById(order.getTechnicianId());
        if (tech != null) {
            vo.setTechnicianName(tech.getName());
            vo.setTechnicianAvatar(tech.getAvatar());
        }
        ServiceItem service = serviceItemMapper.selectById(order.getServiceId());
        if (service != null) {
            vo.setServiceTitle(service.getTitle());
            vo.setServiceDurationMin(service.getDurationMin());
        }
        return vo;
    }
}

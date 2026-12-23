package com.anmo.user.service.impl;

import com.anmo.user.common.BizException;
import com.anmo.user.common.PageResult;
import com.anmo.user.config.AnmoProperties;
import com.anmo.user.dto.NearbyQuery;
import com.anmo.user.entity.Availability;
import com.anmo.user.entity.ServiceItem;
import com.anmo.user.entity.Technician;
import com.anmo.user.mapper.AvailabilityMapper;
import com.anmo.user.mapper.ServiceItemMapper;
import com.anmo.user.mapper.TechnicianMapper;
import com.anmo.user.service.TechnicianService;
import com.anmo.user.util.GeoUtil;
import com.anmo.user.vo.AvailabilityVO;
import com.anmo.user.vo.NearbyRow;
import com.anmo.user.vo.NearbyTechnicianVO;
import com.anmo.user.vo.ServiceItemVO;
import com.anmo.user.vo.TechnicianDetailVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TechnicianServiceImpl implements TechnicianService {

    private final TechnicianMapper technicianMapper;
    private final AvailabilityMapper availabilityMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final AnmoProperties properties;

    @Override
    public PageResult<NearbyTechnicianVO> nearby(NearbyQuery query) {
        IPage<NearbyRow> rows = technicianMapper.selectNearby(
                new Page<>(query.getPageNum(), query.getPageSize()),
                query.getLat().doubleValue(), query.getLng().doubleValue(),
                query.getRadius(), query.getGender(),
                Boolean.TRUE.equals(query.getOnlineOnly()) ? 1 : 0);

        List<Long> techIds = rows.getRecords().stream().map(NearbyRow::getId).toList();
        Map<Long, LocalDateTime> earliest = techIds.isEmpty() ? Map.of()
                : availabilityMapper.selectEarliestSlots(techIds, LocalDateTime.now()).stream()
                .collect(Collectors.toMap(AvailabilityMapper.EarliestSlot::getTechnicianId,
                        AvailabilityMapper.EarliestSlot::getEarliest));

        return PageResult.of(rows, row -> toNearbyVO(row, earliest.get(row.getId())));
    }

    @Override
    public TechnicianDetailVO detail(Long id, Double lat, Double lng) {
        Technician tech = technicianMapper.selectById(id);
        if (tech == null) {
            throw BizException.notFound("技师不存在");
        }
        TechnicianDetailVO vo = new TechnicianDetailVO();
        BeanUtils.copyProperties(tech, vo);

        if (lat != null && lng != null) {
            Long distance = technicianMapper.selectDistance(id, lat, lng);
            if (distance != null) {
                vo.setDistanceMeters(distance);
                vo.setDistanceText(GeoUtil.formatDistance(distance));
                vo.setEtaMinutes(etaMinutes(distance));
            }
            vo.setEarliestAvailable(availabilityMapper
                    .selectEarliestSlots(List.of(id), LocalDateTime.now())
                    .stream().findFirst().map(AvailabilityMapper.EarliestSlot::getEarliest).orElse(null));
        }
        return vo;
    }

    @Override
    public List<ServiceItemVO> services(Long technicianId) {
        if (technicianMapper.selectById(technicianId) == null) {
            throw BizException.notFound("技师不存在");
        }
        return serviceItemMapper.selectList(Wrappers.<ServiceItem>lambdaQuery()
                        .eq(ServiceItem::getTechnicianId, technicianId)
                        .eq(ServiceItem::getEnabled, 1)
                        .orderByAsc(ServiceItem::getPrice))
                .stream().map(item -> {
                    ServiceItemVO vo = new ServiceItemVO();
                    BeanUtils.copyProperties(item, vo);
                    return vo;
                }).toList();
    }

    @Override
    public List<AvailabilityVO> availabilities(Long technicianId, int days) {
        LocalDateTime from = LocalDateTime.now();
        LocalDateTime to = from.plusDays(days);
        return availabilityMapper.selectList(Wrappers.<Availability>lambdaQuery()
                        .eq(Availability::getTechnicianId, technicianId)
                        .ge(Availability::getStartTime, from)
                        .lt(Availability::getStartTime, to)
                        .orderByAsc(Availability::getStartTime))
                .stream().map(slot -> {
                    AvailabilityVO vo = new AvailabilityVO();
                    BeanUtils.copyProperties(slot, vo);
                    return vo;
                }).toList();
    }

    private NearbyTechnicianVO toNearbyVO(NearbyRow row, LocalDateTime earliest) {
        NearbyTechnicianVO vo = new NearbyTechnicianVO();
        BeanUtils.copyProperties(row, vo);
        vo.setDistanceText(GeoUtil.formatDistance(row.getDistanceMeters()));
        vo.setEtaMinutes(etaMinutes(row.getDistanceMeters()));
        vo.setEarliestAvailable(earliest);
        return vo;
    }

    private int etaMinutes(long distanceMeters) {
        return GeoUtil.etaMinutes(distanceMeters,
                properties.getEta().getAvgSpeedKmh(), properties.getEta().getBufferMinutes());
    }
}

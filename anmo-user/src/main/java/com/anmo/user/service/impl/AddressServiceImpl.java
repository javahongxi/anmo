package com.anmo.user.service.impl;

import com.anmo.user.common.BizException;
import com.anmo.user.dto.AddressRequest;
import com.anmo.user.entity.Address;
import com.anmo.user.mapper.AddressMapper;
import com.anmo.user.service.AddressService;
import com.anmo.user.vo.AddressVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressMapper addressMapper;

    @Override
    @Transactional
    public AddressVO create(Long userId, AddressRequest request) {
        boolean first = addressMapper.selectCount(
                Wrappers.<Address>lambdaQuery().eq(Address::getUserId, userId)) == 0;
        boolean asDefault = first || Boolean.TRUE.equals(request.getIsDefault());

        Address address = new Address();
        BeanUtils.copyProperties(request, address, "isDefault");
        address.setUserId(userId);
        address.setIsDefault(asDefault ? 1 : 0);
        if (asDefault) {
            clearOtherDefaults(userId);
        }
        addressMapper.insert(address);
        return toVO(address);
    }

    @Override
    public List<AddressVO> list(Long userId) {
        return addressMapper.selectList(Wrappers.<Address>lambdaQuery()
                        .eq(Address::getUserId, userId)
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getId))
                .stream().map(this::toVO).toList();
    }

    @Override
    public AddressVO defaultAddress(Long userId) {
        Address address = addressMapper.selectOne(Wrappers.<Address>lambdaQuery()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getId)
                .last("LIMIT 1"));
        if (address == null) {
            throw BizException.notFound("请先添加服务地址");
        }
        return toVO(address);
    }

    @Override
    public void delete(Long userId, Long addressId) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw BizException.notFound("地址不存在");
        }
        addressMapper.deleteById(addressId);
    }

    private void clearOtherDefaults(Long userId) {
        Address reset = new Address();
        reset.setIsDefault(0);
        addressMapper.update(reset, Wrappers.<Address>lambdaUpdate()
                .eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1));
    }

    private AddressVO toVO(Address address) {
        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        return vo;
    }
}

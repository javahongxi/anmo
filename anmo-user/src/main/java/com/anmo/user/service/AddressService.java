package com.anmo.user.service;

import com.anmo.user.dto.AddressRequest;
import com.anmo.user.vo.AddressVO;

import java.util.List;

/**
 * 用户地址服务。
 */
public interface AddressService {

    AddressVO create(Long userId, AddressRequest request);

    List<AddressVO> list(Long userId);

    /** 默认地址；无默认时返回最近一条；都没有则 404 */
    AddressVO defaultAddress(Long userId);

    void delete(Long userId, Long addressId);
}

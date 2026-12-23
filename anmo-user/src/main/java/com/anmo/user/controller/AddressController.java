package com.anmo.user.controller;

import com.anmo.user.common.Result;
import com.anmo.user.dto.AddressRequest;
import com.anmo.user.security.LoginUserHolder;
import com.anmo.user.service.AddressService;
import com.anmo.user.vo.AddressVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户地址管理（下单上门地址）。
 */
@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
@Tag(name = "地址")
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public Result<AddressVO> create(@Valid @RequestBody AddressRequest request) {
        return Result.ok(addressService.create(LoginUserHolder.require(), request));
    }

    @GetMapping
    public Result<List<AddressVO>> list() {
        return Result.ok(addressService.list(LoginUserHolder.require()));
    }

    /** 首页选地址：返回默认（或最近）地址 */
    @GetMapping("/default")
    public Result<AddressVO> defaultAddress() {
        return Result.ok(addressService.defaultAddress(LoginUserHolder.require()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(LoginUserHolder.require(), id);
        return Result.ok();
    }
}

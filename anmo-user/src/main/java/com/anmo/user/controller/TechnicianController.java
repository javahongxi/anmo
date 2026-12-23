package com.anmo.user.controller;

import com.anmo.user.common.PageResult;
import com.anmo.user.common.Result;
import com.anmo.user.dto.NearbyQuery;
import com.anmo.user.security.NoAuth;
import com.anmo.user.service.TechnicianService;
import com.anmo.user.vo.AvailabilityVO;
import com.anmo.user.vo.NearbyTechnicianVO;
import com.anmo.user.vo.ServiceItemVO;
import com.anmo.user.vo.TechnicianDetailVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 技师浏览（匿名可访问，对应 App 首页/列表页/详情页）。
 */
@NoAuth
@RestController
@RequestMapping("/api/v1/technicians")
@RequiredArgsConstructor
@Tag(name = "技师")
public class TechnicianController {

    private final TechnicianService technicianService;

    /** 选地址后看附近在线技师 */
    @GetMapping("/nearby")
    public Result<PageResult<NearbyTechnicianVO>> nearby(@Valid NearbyQuery query) {
        return Result.ok(technicianService.nearby(query));
    }

    @GetMapping("/{id}")
    public Result<TechnicianDetailVO> detail(@PathVariable Long id,
                                             @RequestParam(required = false) Double lat,
                                             @RequestParam(required = false) Double lng) {
        return Result.ok(technicianService.detail(id, lat, lng));
    }

    @GetMapping("/{id}/services")
    public Result<List<ServiceItemVO>> services(@PathVariable Long id) {
        return Result.ok(technicianService.services(id));
    }

    /** 可约时段（最早可订时间由 earliestAvailable 体现） */
    @GetMapping("/{id}/availability")
    public Result<List<AvailabilityVO>> availability(@PathVariable Long id,
                                                     @RequestParam(defaultValue = "2") Integer days) {
        return Result.ok(technicianService.availabilities(id, days));
    }
}

package com.anmo.user.service;

import com.anmo.user.common.PageResult;
import com.anmo.user.dto.NearbyQuery;
import com.anmo.user.vo.AvailabilityVO;
import com.anmo.user.vo.NearbyTechnicianVO;
import com.anmo.user.vo.ServiceItemVO;
import com.anmo.user.vo.TechnicianDetailVO;

import java.util.List;

/**
 * 技师浏览与 LBS 检索。
 */
public interface TechnicianService {

    /** 附近在线技师（距离升序，含最早可约/ETA） */
    PageResult<NearbyTechnicianVO> nearby(NearbyQuery query);

    /** 技师详情；传用户坐标时附带距离/ETA/最早可约 */
    TechnicianDetailVO detail(Long id, Double lat, Double lng);

    List<ServiceItemVO> services(Long technicianId);

    /** 未来 days 天可约时段（含已约，前端可置灰） */
    List<AvailabilityVO> availabilities(Long technicianId, int days);
}

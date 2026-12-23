package com.anmo.user.mapper;

import com.anmo.user.entity.Technician;
import com.anmo.user.vo.NearbyRow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 技师查询。附近检索用 MySQL ST_Distance_Sphere（一期数据量无需空间索引）。
 */
public interface TechnicianMapper extends BaseMapper<Technician> {

    /**
     * 附近技师：排除离线，半径 = min(技师服务半径, 请求半径)，按距离升序。
     *
     * @param lat        用户纬度
     * @param lng        用户经度
     * @param radiusM    请求检索半径（米）
     * @param gender     性别过滤，null 不限
     * @param onlineOnly 1 = 仅严格在线（ONLINE），0 = ONLINE+BUSY 都出
     */
    @Select("""
            SELECT id, name, gender, age_tag, avatar, online_status, rating_avg, review_count, order_count,
                   ST_Distance_Sphere(POINT(lng, lat), POINT(#{lng}, #{lat})) AS distance_meters
            FROM t_technician
            WHERE deleted = 0
              AND online_status != 'OFFLINE'
              AND (#{onlineOnly} = 0 OR online_status = 'ONLINE')
              AND ST_Distance_Sphere(POINT(lng, lat), POINT(#{lng}, #{lat})) <= service_radius_km * 1000
              AND ST_Distance_Sphere(POINT(lng, lat), POINT(#{lng}, #{lat})) <= #{radiusM}
              AND (#{gender} IS NULL OR gender = #{gender})
            ORDER BY distance_meters ASC
            """)
    IPage<NearbyRow> selectNearby(IPage<NearbyRow> page,
                                  @Param("lat") double lat,
                                  @Param("lng") double lng,
                                  @Param("radiusM") double radiusM,
                                  @Param("gender") Integer gender,
                                  @Param("onlineOnly") int onlineOnly);

    /**
     * 单个技师到用户坐标的直线距离（米），详情页用。
     */
    @Select("""
            SELECT FLOOR(ST_Distance_Sphere(POINT(lng, lat), POINT(#{lng}, #{lat})))
            FROM t_technician WHERE id = #{id} AND deleted = 0
            """)
    Long selectDistance(@Param("id") Long id, @Param("lat") double lat, @Param("lng") double lng);
}

package com.anmo.user.mapper;

import com.anmo.user.entity.Availability;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 可约时段：查询与原子预占/释放。
 */
public interface AvailabilityMapper extends BaseMapper<Availability> {

    /**
     * 批量取每位技师最早的可约时段开始时间（晚于当前时间）。
     */
    @Select("""
            <script>
            SELECT technician_id AS technicianId, MIN(start_time) AS earliest
            FROM t_availability
            WHERE deleted = 0 AND status = 'AVAILABLE' AND start_time &gt; #{now}
              AND technician_id IN
              <foreach collection="techIds" item="t" open="(" separator="," close=")">#{t}</foreach>
            GROUP BY technician_id
            </script>
            """)
    List<EarliestSlot> selectEarliestSlots(@Param("techIds") List<Long> techIds, @Param("now") LocalDateTime now);

    /**
     * 原子预占时段：仅当仍为 AVAILABLE 时置 BOOKED，返回 0 表示已被并发抢占。
     */
    @Update("""
            UPDATE t_availability SET status = 'BOOKED', order_id = #{orderId}
            WHERE id = #{slotId} AND status = 'AVAILABLE' AND deleted = 0
            """)
    int bookSlot(@Param("slotId") Long slotId, @Param("orderId") Long orderId);

    /**
     * 释放时段（订单取消时回滚占用）。
     */
    @Update("""
            UPDATE t_availability SET status = 'AVAILABLE', order_id = NULL
            WHERE id = #{slotId} AND status = 'BOOKED' AND deleted = 0
            """)
    int releaseSlot(@Param("slotId") Long slotId);

    /**
     * 技师最早可约时间投影。
     */
    class EarliestSlot {
        private Long technicianId;
        private LocalDateTime earliest;

        public Long getTechnicianId() {
            return technicianId;
        }

        public void setTechnicianId(Long technicianId) {
            this.technicianId = technicianId;
        }

        public LocalDateTime getEarliest() {
            return earliest;
        }

        public void setEarliest(LocalDateTime earliest) {
            this.earliest = earliest;
        }
    }
}

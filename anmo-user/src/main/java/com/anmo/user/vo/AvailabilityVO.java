package com.anmo.user.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 技师可约时段。
 */
@Data
public class AvailabilityVO {

    private Long id;
    private LocalDate slotDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    /** AVAILABLE / BOOKED */
    private String status;
}

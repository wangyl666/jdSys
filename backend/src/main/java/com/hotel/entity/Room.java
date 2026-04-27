package com.hotel.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Room {
    private Long id;
    private String roomNumber;
    private Long roomTypeId;
    private String roomTypeName;
    private BigDecimal price;
    private String floor;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

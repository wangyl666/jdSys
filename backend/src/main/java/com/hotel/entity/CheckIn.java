package com.hotel.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CheckIn {
    private Long id;
    private String orderNo;
    private Long roomId;
    private String roomNumber;
    private Long roomTypeId;
    private String roomTypeName;
    private String guestName;
    private String idCard;
    private String phone;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private BigDecimal roomPrice;
    private BigDecimal totalAmount;
    private BigDecimal deposit;
    private String status;
    private String remark;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

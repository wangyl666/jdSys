package com.hotel.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime checkInTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime expectedCheckOutTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime checkOutTime;
    
    private Integer stayDays;
    private BigDecimal roomPrice;
    private BigDecimal totalAmount;
    private BigDecimal refundAmount;
    private BigDecimal deposit;
    private String status;
    private String remark;
    private Long createBy;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;
    
    private List<Guest> guests;
    private List<ConsumptionOrder> consumptionOrders;
    private BigDecimal consumptionTotal;
    private BigDecimal consumptionRefundTotal;
}

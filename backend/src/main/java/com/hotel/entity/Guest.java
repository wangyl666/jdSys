package com.hotel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Guest {
    private Long id;
    private Long checkInId;
    private String name;
    private String idCard;
    private String phone;
    private Boolean isPrimary;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

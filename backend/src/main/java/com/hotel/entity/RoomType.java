package com.hotel.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RoomType {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer bedCount;
    private Integer maxGuests;
    private Integer totalRooms;
    private Integer availableRooms;
    private String facilities;
    private String imageUrl;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

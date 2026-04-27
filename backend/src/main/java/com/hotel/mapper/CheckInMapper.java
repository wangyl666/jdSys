package com.hotel.mapper;

import com.hotel.entity.CheckIn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CheckInMapper {
    List<CheckIn> selectAll();
    
    CheckIn selectById(@Param("id") Long id);
    
    CheckIn selectByOrderNo(@Param("orderNo") String orderNo);
    
    List<CheckIn> selectByStatus(@Param("status") String status);
    
    CheckIn selectActiveByRoomId(@Param("roomId") Long roomId);
    
    int insert(CheckIn checkIn);
    
    int update(CheckIn checkIn);
    
    int deleteById(@Param("id") Long id);
}

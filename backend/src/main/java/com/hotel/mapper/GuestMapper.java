package com.hotel.mapper;

import com.hotel.entity.Guest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GuestMapper {
    List<Guest> selectAll();
    
    Guest selectById(@Param("id") Long id);
    
    List<Guest> selectByCheckInId(@Param("checkInId") Long checkInId);
    
    int insert(Guest guest);
    
    int batchInsert(@Param("guests") List<Guest> guests);
    
    int update(Guest guest);
    
    int deleteById(@Param("id") Long id);
    
    int deleteByCheckInId(@Param("checkInId") Long checkInId);
}

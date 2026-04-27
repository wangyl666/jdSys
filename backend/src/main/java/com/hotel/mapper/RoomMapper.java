package com.hotel.mapper;

import com.hotel.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMapper {
    List<Room> selectAll();
    
    Room selectById(@Param("id") Long id);
    
    Room selectByRoomNumber(@Param("roomNumber") String roomNumber);
    
    List<Room> selectByStatus(@Param("status") String status);
    
    List<Room> selectByRoomTypeId(@Param("roomTypeId") Long roomTypeId);
    
    int insert(Room room);
    
    int update(Room room);
    
    int deleteById(@Param("id") Long id);
    
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}

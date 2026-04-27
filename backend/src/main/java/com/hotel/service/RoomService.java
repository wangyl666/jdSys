package com.hotel.service;

import com.hotel.common.Result;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.mapper.RoomMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    public Result<List<Room>> list() {
        List<Room> list = roomMapper.selectAll();
        return Result.success(list);
    }

    public Result<List<Room>> listByStatus(String status) {
        List<Room> list = roomMapper.selectByStatus(status);
        return Result.success(list);
    }

    public Result<Room> getById(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            return Result.error("房间不存在");
        }
        return Result.success(room);
    }

    public Result<Room> add(Room room) {
        Room existing = roomMapper.selectByRoomNumber(room.getRoomNumber());
        if (existing != null) {
            return Result.error("房间号已存在");
        }
        
        if (room.getRoomTypeId() != null) {
            RoomType roomType = roomTypeMapper.selectById(room.getRoomTypeId());
            if (roomType != null) {
                room.setRoomTypeName(roomType.getName());
                if (room.getPrice() == null) {
                    room.setPrice(roomType.getPrice());
                }
            }
        }
        
        if (room.getStatus() == null) {
            room.setStatus("空闲");
        }
        
        int result = roomMapper.insert(room);
        if (result > 0) {
            return Result.success("添加成功", room);
        }
        return Result.error("添加失败");
    }

    public Result<Room> update(Room room) {
        Room existing = roomMapper.selectById(room.getId());
        if (existing == null) {
            return Result.error("房间不存在");
        }
        
        if (room.getRoomTypeId() != null) {
            RoomType roomType = roomTypeMapper.selectById(room.getRoomTypeId());
            if (roomType != null) {
                room.setRoomTypeName(roomType.getName());
            }
        }
        
        int result = roomMapper.update(room);
        if (result > 0) {
            return Result.success("更新成功", room);
        }
        return Result.error("更新失败");
    }

    public Result<Void> delete(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            return Result.error("房间不存在");
        }
        if ("入住".equals(room.getStatus())) {
            return Result.error("房间正在使用中，无法删除");
        }
        int result = roomMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}

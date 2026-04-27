package com.hotel.service;

import com.hotel.common.Result;
import com.hotel.entity.RoomType;
import com.hotel.mapper.RoomTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomTypeService {

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    public Result<List<RoomType>> list() {
        List<RoomType> list = roomTypeMapper.selectAll();
        return Result.success(list);
    }

    public Result<RoomType> getById(Long id) {
        RoomType roomType = roomTypeMapper.selectById(id);
        if (roomType == null) {
            return Result.error("房型不存在");
        }
        return Result.success(roomType);
    }

    public Result<RoomType> add(RoomType roomType) {
        roomType.setStatus(1);
        if (roomType.getAvailableRooms() == null) {
            roomType.setAvailableRooms(roomType.getTotalRooms());
        }
        int result = roomTypeMapper.insert(roomType);
        if (result > 0) {
            return Result.success("添加成功", roomType);
        }
        return Result.error("添加失败");
    }

    public Result<RoomType> update(RoomType roomType) {
        RoomType existing = roomTypeMapper.selectById(roomType.getId());
        if (existing == null) {
            return Result.error("房型不存在");
        }
        int result = roomTypeMapper.update(roomType);
        if (result > 0) {
            return Result.success("更新成功", roomType);
        }
        return Result.error("更新失败");
    }

    public Result<Void> delete(Long id) {
        RoomType roomType = roomTypeMapper.selectById(id);
        if (roomType == null) {
            return Result.error("房型不存在");
        }
        int result = roomTypeMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}

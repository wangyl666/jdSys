package com.hotel.service;

import com.hotel.common.Result;
import com.hotel.entity.CheckIn;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.mapper.CheckInMapper;
import com.hotel.mapper.RoomMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class CheckInService {

    @Autowired
    private CheckInMapper checkInMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    public Result<List<CheckIn>> list() {
        List<CheckIn> list = checkInMapper.selectAll();
        return Result.success(list);
    }

    public Result<List<CheckIn>> listActive() {
        List<CheckIn> list = checkInMapper.selectByStatus("入住中");
        return Result.success(list);
    }

    public Result<CheckIn> getById(Long id) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        return Result.success(checkIn);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<CheckIn> checkIn(CheckIn checkIn) {
        Room room = roomMapper.selectById(checkIn.getRoomId());
        if (room == null) {
            return Result.error("房间不存在");
        }
        
        if (!"空闲".equals(room.getStatus())) {
            return Result.error("房间当前不可用");
        }
        
        CheckIn activeCheckIn = checkInMapper.selectActiveByRoomId(checkIn.getRoomId());
        if (activeCheckIn != null) {
            return Result.error("该房间已有入住记录");
        }
        
        if (checkIn.getRoomTypeId() != null) {
            RoomType roomType = roomTypeMapper.selectById(checkIn.getRoomTypeId());
            if (roomType != null) {
                checkIn.setRoomTypeName(roomType.getName());
                if (checkIn.getRoomPrice() == null) {
                    checkIn.setRoomPrice(roomType.getPrice());
                }
            }
        }
        
        checkIn.setRoomNumber(room.getRoomNumber());
        checkIn.setOrderNo(generateOrderNo());
        checkIn.setCheckInTime(LocalDateTime.now());
        checkIn.setStatus("入住中");
        checkIn.setCreateTime(LocalDateTime.now());
        checkIn.setUpdateTime(LocalDateTime.now());
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            checkIn.setCreateBy(1L);
        }
        
        int result = checkInMapper.insert(checkIn);
        if (result > 0) {
            roomMapper.updateStatus(room.getId(), "入住");
            return Result.success("入住登记成功", checkIn);
        }
        return Result.error("入住登记失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<CheckIn> checkOut(Long id) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        
        if (!"入住中".equals(checkIn.getStatus())) {
            return Result.error("该记录不是入住中状态");
        }
        
        LocalDateTime checkOutTime = LocalDateTime.now();
        checkIn.setCheckOutTime(checkOutTime);
        
        long days = ChronoUnit.DAYS.between(checkIn.getCheckInTime(), checkOutTime);
        if (days < 1) {
            days = 1;
        }
        
        BigDecimal totalAmount = checkIn.getRoomPrice().multiply(BigDecimal.valueOf(days));
        checkIn.setTotalAmount(totalAmount);
        checkIn.setStatus("已退房");
        checkIn.setUpdateTime(LocalDateTime.now());
        
        int result = checkInMapper.update(checkIn);
        if (result > 0) {
            Room room = roomMapper.selectByRoomNumber(checkIn.getRoomNumber());
            if (room != null) {
                roomMapper.updateStatus(room.getId(), "空闲");
            }
            return Result.success("退房成功", checkIn);
        }
        return Result.error("退房失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Void> cancel(Long id) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        
        if (!"入住中".equals(checkIn.getStatus())) {
            return Result.error("该记录不是入住中状态");
        }
        
        checkIn.setStatus("已取消");
        checkIn.setUpdateTime(LocalDateTime.now());
        
        int result = checkInMapper.update(checkIn);
        if (result > 0) {
            Room room = roomMapper.selectByRoomNumber(checkIn.getRoomNumber());
            if (room != null) {
                roomMapper.updateStatus(room.getId(), "空闲");
            }
            return Result.success("取消成功", null);
        }
        return Result.error("取消失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<CheckIn> extend(Long id, int days) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        
        if (!"入住中".equals(checkIn.getStatus())) {
            return Result.error("该记录不是入住中状态");
        }
        
        BigDecimal extendAmount = checkIn.getRoomPrice().multiply(BigDecimal.valueOf(days));
        BigDecimal currentTotal = checkIn.getTotalAmount() != null ? checkIn.getTotalAmount() : BigDecimal.ZERO;
        checkIn.setTotalAmount(currentTotal.add(extendAmount));
        checkIn.setUpdateTime(LocalDateTime.now());
        
        int result = checkInMapper.update(checkIn);
        if (result > 0) {
            return Result.success("续住成功", checkIn);
        }
        return Result.error("续住失败");
    }

    private String generateOrderNo() {
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return "CI" + System.currentTimeMillis() + uuid;
    }
}

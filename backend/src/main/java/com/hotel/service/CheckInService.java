package com.hotel.service;

import com.hotel.common.Result;
import com.hotel.entity.CheckIn;
import com.hotel.entity.Guest;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.entity.ConsumptionOrder;
import com.hotel.mapper.CheckInMapper;
import com.hotel.mapper.ConsumptionOrderMapper;
import com.hotel.mapper.GuestMapper;
import com.hotel.mapper.RoomMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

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
    private GuestMapper guestMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Autowired
    private ConsumptionOrderMapper consumptionOrderMapper;

    public Result<List<CheckIn>> list() {
        List<CheckIn> list = checkInMapper.selectAll();
        for (CheckIn checkIn : list) {
            List<Guest> guests = guestMapper.selectByCheckInId(checkIn.getId());
            checkIn.setGuests(guests);
            loadConsumptionOrders(checkIn);
        }
        return Result.success(list);
    }

    public Result<List<CheckIn>> listActive() {
        List<CheckIn> list = checkInMapper.selectByStatus("入住中");
        for (CheckIn checkIn : list) {
            List<Guest> guests = guestMapper.selectByCheckInId(checkIn.getId());
            checkIn.setGuests(guests);
            loadConsumptionOrders(checkIn);
        }
        return Result.success(list);
    }

    public Result<CheckIn> getById(Long id) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        List<Guest> guests = guestMapper.selectByCheckInId(id);
        checkIn.setGuests(guests);
        loadConsumptionOrders(checkIn);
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
        
        if (checkIn.getStayDays() == null || checkIn.getStayDays() <= 0) {
            checkIn.setStayDays(1);
        }
        
        if (checkIn.getExpectedCheckOutTime() == null) {
            LocalDateTime checkInTime = LocalDateTime.now();
            checkIn.setExpectedCheckOutTime(checkInTime.plusDays(checkIn.getStayDays()));
        }
        
        if (checkIn.getRoomPrice() != null && checkIn.getStayDays() != null) {
            BigDecimal totalAmount = checkIn.getRoomPrice().multiply(BigDecimal.valueOf(checkIn.getStayDays()));
            checkIn.setTotalAmount(totalAmount);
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
            
            if (!CollectionUtils.isEmpty(checkIn.getGuests())) {
                for (Guest guest : checkIn.getGuests()) {
                    guest.setCheckInId(checkIn.getId());
                }
                guestMapper.batchInsert(checkIn.getGuests());
            }
            
            return Result.success("入住登记成功", checkIn);
        }
        return Result.error("入住登记失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<CheckIn> checkOut(Long id, BigDecimal refundAmount) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        
        if (!"入住中".equals(checkIn.getStatus())) {
            return Result.error("该记录不是入住中状态");
        }
        
        LocalDateTime checkOutTime = LocalDateTime.now();
        checkIn.setCheckOutTime(checkOutTime);
        
        CheckOutCalculation calculation = calculateTotalAmountAndDays(checkIn, checkOutTime);
        checkIn.setTotalAmount(calculation.totalAmount);
        checkIn.setStayDays((int) calculation.actualDays);
        
        if (refundAmount != null) {
            checkIn.setRefundAmount(refundAmount);
        }
        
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
    
    private static class CheckOutCalculation {
        BigDecimal totalAmount;
        long actualDays;
        
        CheckOutCalculation(BigDecimal totalAmount, long actualDays) {
            this.totalAmount = totalAmount;
            this.actualDays = actualDays;
        }
    }
    
    private CheckOutCalculation calculateTotalAmountAndDays(CheckIn checkIn, LocalDateTime checkOutTime) {
        LocalDateTime checkInTime = checkIn.getCheckInTime();
        
        long days = ChronoUnit.DAYS.between(checkInTime.toLocalDate(), checkOutTime.toLocalDate());
        long actualDays = days;
        
        if (days == 0) {
            int checkOutHour = checkOutTime.getHour();
            if (checkOutHour < 18) {
                return new CheckOutCalculation(BigDecimal.ZERO, 0);
            } else {
                return new CheckOutCalculation(checkIn.getRoomPrice(), 1);
            }
        }
        
        LocalDateTime expectedCheckOutTime = checkIn.getExpectedCheckOutTime();
        if (expectedCheckOutTime != null) {
            LocalDateTime expectedCheckOutDate = expectedCheckOutTime.toLocalDate().atTime(18, 0);
            
            if (checkOutTime.isBefore(expectedCheckOutDate)) {
                return new CheckOutCalculation(
                    checkIn.getRoomPrice().multiply(BigDecimal.valueOf(days)), 
                    days
                );
            } else {
                actualDays = days + 1;
                return new CheckOutCalculation(
                    checkIn.getRoomPrice().multiply(BigDecimal.valueOf(actualDays)), 
                    actualDays
                );
            }
        }
        
        int checkOutHour = checkOutTime.getHour();
        if (checkOutHour < 18) {
            return new CheckOutCalculation(
                checkIn.getRoomPrice().multiply(BigDecimal.valueOf(days)), 
                days
            );
        } else {
            actualDays = days + 1;
            return new CheckOutCalculation(
                checkIn.getRoomPrice().multiply(BigDecimal.valueOf(actualDays)), 
                actualDays
            );
        }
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
        
        if (checkIn.getStayDays() != null) {
            checkIn.setStayDays(checkIn.getStayDays() + days);
        } else {
            checkIn.setStayDays(days + 1);
        }
        
        if (checkIn.getExpectedCheckOutTime() != null) {
            checkIn.setExpectedCheckOutTime(checkIn.getExpectedCheckOutTime().plusDays(days));
        } else {
            LocalDateTime now = LocalDateTime.now();
            checkIn.setExpectedCheckOutTime(now.plusDays(days));
        }
        
        checkIn.setUpdateTime(LocalDateTime.now());
        
        int result = checkInMapper.update(checkIn);
        if (result > 0) {
            List<Guest> guests = guestMapper.selectByCheckInId(id);
            checkIn.setGuests(guests);
            return Result.success("续住成功", checkIn);
        }
        return Result.error("续住失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<CheckIn> lateCheckOut(Long id, int hours) {
        CheckIn checkIn = checkInMapper.selectById(id);
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        
        if (!"入住中".equals(checkIn.getStatus())) {
            return Result.error("该记录不是入住中状态");
        }
        
        BigDecimal lateAmount = BigDecimal.valueOf(hours * 20);
        BigDecimal currentTotal = checkIn.getTotalAmount() != null ? checkIn.getTotalAmount() : BigDecimal.ZERO;
        checkIn.setTotalAmount(currentTotal.add(lateAmount));
        
        if (checkIn.getExpectedCheckOutTime() != null) {
            checkIn.setExpectedCheckOutTime(checkIn.getExpectedCheckOutTime().plusHours(hours));
        } else {
            LocalDateTime now = LocalDateTime.now();
            checkIn.setExpectedCheckOutTime(now.plusHours(hours));
        }
        
        checkIn.setUpdateTime(LocalDateTime.now());
        
        int result = checkInMapper.update(checkIn);
        if (result > 0) {
            List<Guest> guests = guestMapper.selectByCheckInId(id);
            checkIn.setGuests(guests);
            return Result.success("延迟退房成功", checkIn);
        }
        return Result.error("延迟退房失败");
    }

    private String generateOrderNo() {
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return "CI" + System.currentTimeMillis() + uuid;
    }

    private void loadConsumptionOrders(CheckIn checkIn) {
        List<ConsumptionOrder> orders = consumptionOrderMapper.selectByCheckInId(checkIn.getId());
        checkIn.setConsumptionOrders(orders);
        
        BigDecimal consumptionTotal = BigDecimal.ZERO;
        BigDecimal consumptionRefundTotal = BigDecimal.ZERO;
        
        for (ConsumptionOrder order : orders) {
            if ("已创建".equals(order.getStatus()) && order.getAmount() != null) {
                consumptionTotal = consumptionTotal.add(order.getAmount());
            }
            if ("已取消".equals(order.getStatus()) && order.getRefundAmount() != null) {
                consumptionRefundTotal = consumptionRefundTotal.add(order.getRefundAmount());
            }
        }
        
        checkIn.setConsumptionTotal(consumptionTotal);
        checkIn.setConsumptionRefundTotal(consumptionRefundTotal);
    }
}

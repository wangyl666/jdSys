package com.hotel.service;

import com.hotel.common.Result;
import com.hotel.entity.CheckIn;
import com.hotel.entity.ConsumptionOrder;
import com.hotel.mapper.CheckInMapper;
import com.hotel.mapper.ConsumptionOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ConsumptionOrderService {

    @Autowired
    private ConsumptionOrderMapper consumptionOrderMapper;

    @Autowired
    private CheckInMapper checkInMapper;

    public Result<List<ConsumptionOrder>> list() {
        List<ConsumptionOrder> list = consumptionOrderMapper.selectAll();
        return Result.success(list);
    }

    public Result<List<ConsumptionOrder>> listByCheckInId(Long checkInId) {
        List<ConsumptionOrder> list = consumptionOrderMapper.selectByCheckInId(checkInId);
        return Result.success(list);
    }

    public Result<ConsumptionOrder> getById(Long id) {
        ConsumptionOrder order = consumptionOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("消费订单不存在");
        }
        return Result.success(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<ConsumptionOrder> create(ConsumptionOrder order) {
        CheckIn checkIn = checkInMapper.selectById(order.getCheckInId());
        if (checkIn == null) {
            return Result.error("入住记录不存在");
        }
        
        if (!"入住中".equals(checkIn.getStatus())) {
            return Result.error("该入住记录已退房或已取消");
        }
        
        order.setOrderNo(generateOrderNo());
        order.setStatus("已创建");
        order.setRefundAmount(BigDecimal.ZERO);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            order.setCreateBy(1L);
        }
        
        int result = consumptionOrderMapper.insert(order);
        if (result > 0) {
            updateCheckInTotalAmount(order.getCheckInId());
            return Result.success("创建消费订单成功", order);
        }
        return Result.error("创建消费订单失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<ConsumptionOrder> cancel(Long id, String reason) {
        ConsumptionOrder order = consumptionOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("消费订单不存在");
        }
        
        if (!"已创建".equals(order.getStatus())) {
            return Result.error("该订单不可取消");
        }
        
        order.setStatus("已取消");
        order.setRefundAmount(order.getAmount());
        order.setRemark(reason != null ? reason : "取消订单退款");
        order.setUpdateTime(LocalDateTime.now());
        
        int result = consumptionOrderMapper.update(order);
        if (result > 0) {
            updateCheckInTotalAmount(order.getCheckInId());
            return Result.success("取消订单成功，已退款", order);
        }
        return Result.error("取消订单失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<ConsumptionOrder> update(ConsumptionOrder order) {
        ConsumptionOrder existing = consumptionOrderMapper.selectById(order.getId());
        if (existing == null) {
            return Result.error("消费订单不存在");
        }
        
        if ("已取消".equals(existing.getStatus())) {
            return Result.error("已取消的订单不可修改");
        }
        
        order.setUpdateTime(LocalDateTime.now());
        
        int result = consumptionOrderMapper.update(order);
        if (result > 0) {
            updateCheckInTotalAmount(order.getCheckInId());
            return Result.success("更新成功", order);
        }
        return Result.error("更新失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        ConsumptionOrder order = consumptionOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("消费订单不存在");
        }
        
        Long checkInId = order.getCheckInId();
        int result = consumptionOrderMapper.deleteById(id);
        if (result > 0) {
            updateCheckInTotalAmount(checkInId);
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }

    private void updateCheckInTotalAmount(Long checkInId) {
        CheckIn checkIn = checkInMapper.selectById(checkInId);
        if (checkIn == null) {
            return;
        }
        
        BigDecimal roomAmount = BigDecimal.ZERO;
        if (checkIn.getRoomPrice() != null && checkIn.getStayDays() != null) {
            roomAmount = checkIn.getRoomPrice().multiply(BigDecimal.valueOf(checkIn.getStayDays()));
        } else if (checkIn.getTotalAmount() != null) {
            roomAmount = checkIn.getTotalAmount();
        }
        
        List<ConsumptionOrder> orders = consumptionOrderMapper.selectByCheckInId(checkInId);
        BigDecimal consumptionTotal = BigDecimal.ZERO;
        BigDecimal refundTotal = BigDecimal.ZERO;
        
        for (ConsumptionOrder order : orders) {
            if ("已创建".equals(order.getStatus()) && order.getAmount() != null) {
                consumptionTotal = consumptionTotal.add(order.getAmount());
            }
            if ("已取消".equals(order.getStatus()) && order.getRefundAmount() != null) {
                refundTotal = refundTotal.add(order.getRefundAmount());
            }
        }
        
        checkIn.setTotalAmount(roomAmount.add(consumptionTotal));
        checkIn.setRefundAmount(refundTotal);
        checkIn.setUpdateTime(LocalDateTime.now());
        
        checkInMapper.update(checkIn);
    }

    private String generateOrderNo() {
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return "CO" + System.currentTimeMillis() + uuid;
    }
}

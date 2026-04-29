package com.hotel.mapper;

import com.hotel.entity.ConsumptionOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ConsumptionOrderMapper {
    List<ConsumptionOrder> selectAll();
    
    ConsumptionOrder selectById(@Param("id") Long id);
    
    ConsumptionOrder selectByOrderNo(@Param("orderNo") String orderNo);
    
    List<ConsumptionOrder> selectByCheckInId(@Param("checkInId") Long checkInId);
    
    List<ConsumptionOrder> selectByCheckInIdAndStatus(@Param("checkInId") Long checkInId, @Param("status") String status);
    
    int insert(ConsumptionOrder order);
    
    int update(ConsumptionOrder order);
    
    int deleteById(@Param("id") Long id);
    
    int deleteByCheckInId(@Param("checkInId") Long checkInId);
}

package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.entity.ConsumptionOrder;
import com.hotel.service.ConsumptionOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consumption-orders")
public class ConsumptionOrderController {

    @Autowired
    private ConsumptionOrderService consumptionOrderService;

    @GetMapping
    public Result<List<ConsumptionOrder>> list() {
        return consumptionOrderService.list();
    }

    @GetMapping("/check-in/{checkInId}")
    public Result<List<ConsumptionOrder>> listByCheckInId(@PathVariable Long checkInId) {
        return consumptionOrderService.listByCheckInId(checkInId);
    }

    @GetMapping("/{id}")
    public Result<ConsumptionOrder> getById(@PathVariable Long id) {
        return consumptionOrderService.getById(id);
    }

    @PostMapping
    public Result<ConsumptionOrder> create(@RequestBody ConsumptionOrder order) {
        return consumptionOrderService.create(order);
    }

    @PostMapping("/{id}/cancel")
    public Result<ConsumptionOrder> cancel(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        String reason = params != null ? params.get("reason") : null;
        return consumptionOrderService.cancel(id, reason);
    }

    @PutMapping
    public Result<ConsumptionOrder> update(@RequestBody ConsumptionOrder order) {
        return consumptionOrderService.update(order);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return consumptionOrderService.delete(id);
    }
}

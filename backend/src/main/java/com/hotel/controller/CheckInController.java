package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.entity.CheckIn;
import com.hotel.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/check-ins")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;

    @GetMapping
    public Result<List<CheckIn>> list() {
        return checkInService.list();
    }

    @GetMapping("/active")
    public Result<List<CheckIn>> listActive() {
        return checkInService.listActive();
    }

    @GetMapping("/{id}")
    public Result<CheckIn> getById(@PathVariable Long id) {
        return checkInService.getById(id);
    }

    @PostMapping
    public Result<CheckIn> checkIn(@RequestBody CheckIn checkIn) {
        return checkInService.checkIn(checkIn);
    }

    @PostMapping("/{id}/check-out")
    public Result<CheckIn> checkOut(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> params) {
        BigDecimal refundAmount = null;
        if (params != null && params.containsKey("refundAmount")) {
            Object value = params.get("refundAmount");
            if (value != null) {
                if (value instanceof BigDecimal) {
                    refundAmount = (BigDecimal) value;
                } else if (value instanceof Number) {
                    refundAmount = BigDecimal.valueOf(((Number) value).doubleValue());
                } else {
                    try {
                        refundAmount = new BigDecimal(value.toString());
                    } catch (NumberFormatException e) {
                        // ignore, use null
                    }
                }
            }
        }
        return checkInService.checkOut(id, refundAmount);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        return checkInService.cancel(id);
    }

    @PostMapping("/{id}/extend")
    public Result<CheckIn> extend(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer days = params.get("days");
        if (days == null || days <= 0) {
            return Result.error("续住天数必须大于0");
        }
        return checkInService.extend(id, days);
    }

    @PostMapping("/{id}/late-check-out")
    public Result<CheckIn> lateCheckOut(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer hours = params.get("hours");
        if (hours == null || hours <= 0) {
            return Result.error("延迟退房小时数必须大于0");
        }
        return checkInService.lateCheckOut(id, hours);
    }
}

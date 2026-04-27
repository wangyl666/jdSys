package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.entity.CheckIn;
import com.hotel.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Result<CheckIn> checkOut(@PathVariable Long id) {
        return checkInService.checkOut(id);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        return checkInService.cancel(id);
    }
}

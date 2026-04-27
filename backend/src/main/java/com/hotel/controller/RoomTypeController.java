package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.entity.RoomType;
import com.hotel.service.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-types")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    @GetMapping
    public Result<List<RoomType>> list() {
        return roomTypeService.list();
    }

    @GetMapping("/{id}")
    public Result<RoomType> getById(@PathVariable Long id) {
        return roomTypeService.getById(id);
    }

    @PostMapping
    public Result<RoomType> add(@RequestBody RoomType roomType) {
        return roomTypeService.add(roomType);
    }

    @PutMapping
    public Result<RoomType> update(@RequestBody RoomType roomType) {
        return roomTypeService.update(roomType);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return roomTypeService.delete(id);
    }
}

package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.entity.Room;
import com.hotel.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    public Result<List<Room>> list() {
        return roomService.list();
    }

    @GetMapping("/status/{status}")
    public Result<List<Room>> listByStatus(@PathVariable String status) {
        return roomService.listByStatus(status);
    }

    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        return roomService.getById(id);
    }

    @PostMapping
    public Result<Room> add(@RequestBody Room room) {
        return roomService.add(room);
    }

    @PutMapping
    public Result<Room> update(@RequestBody Room room) {
        return roomService.update(room);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return roomService.delete(id);
    }
}

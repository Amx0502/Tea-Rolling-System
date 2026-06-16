package com.yongxing.tea.controller;

import com.yongxing.tea.dto.ApiResponse;
import com.yongxing.tea.entity.Equipment;
import com.yongxing.tea.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping("/list")
    public ApiResponse<List<Equipment>> list() {
        return ApiResponse.success(equipmentService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Equipment> getById(@PathVariable Integer id) {
        return ApiResponse.success(equipmentService.findById(id));
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@RequestBody Equipment equipment) {
        equipmentService.save(equipment);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        equipmentService.delete(id);
        return ApiResponse.success();
    }
}

package com.yongxing.tea.controller;

import com.yongxing.tea.dto.ApiResponse;
import com.yongxing.tea.entity.TeaCategory;
import com.yongxing.tea.entity.TeaVariety;
import com.yongxing.tea.service.TeaCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class TeaCategoryController {

    private final TeaCategoryService teaCategoryService;

    @GetMapping("/list")
    public ApiResponse<List<TeaCategory>> list() {
        return ApiResponse.success(teaCategoryService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<TeaCategory> getById(@PathVariable Integer id) {
        return ApiResponse.success(teaCategoryService.findById(id));
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@RequestBody TeaCategory category) {
        teaCategoryService.saveCategory(category);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        teaCategoryService.deleteCategory(id);
        return ApiResponse.success();
    }

    @GetMapping("/varieties/{categoryId}")
    public ApiResponse<List<TeaVariety>> varieties(@PathVariable Integer categoryId) {
        return ApiResponse.success(teaCategoryService.findVarietiesByCategoryId(categoryId));
    }

    @GetMapping("/variety/all")
    public ApiResponse<List<TeaVariety>> allVarieties() {
        return ApiResponse.success(teaCategoryService.findAllVarieties());
    }

    @PostMapping("/variety/save")
    public ApiResponse<Void> saveVariety(@RequestBody TeaVariety variety) {
        teaCategoryService.saveVariety(variety);
        return ApiResponse.success();
    }

    @DeleteMapping("/variety/{id}")
    public ApiResponse<Void> deleteVariety(@PathVariable Integer id) {
        teaCategoryService.deleteVariety(id);
        return ApiResponse.success();
    }
}

package com.yongxing.tea.controller;

import com.yongxing.tea.dto.ApiResponse;
import com.yongxing.tea.entity.Origin;
import com.yongxing.tea.service.OriginService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/origin")
@RequiredArgsConstructor
public class OriginController {

    private final OriginService originService;

    @GetMapping("/list")
    public ApiResponse<List<Origin>> list() {
        return ApiResponse.success(originService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Origin> getById(@PathVariable Integer id) {
        return ApiResponse.success(originService.findById(id));
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@RequestBody Origin origin) {
        originService.save(origin);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        originService.delete(id);
        return ApiResponse.success();
    }
}

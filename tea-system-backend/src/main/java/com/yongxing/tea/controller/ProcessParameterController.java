package com.yongxing.tea.controller;

import com.yongxing.tea.dto.ApiResponse;
import com.yongxing.tea.dto.ProcessParamRequest;
import com.yongxing.tea.entity.ProcessParameter;
import com.yongxing.tea.service.ProcessParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/process-param")
@RequiredArgsConstructor
public class ProcessParameterController {

    private final ProcessParameterService processParameterService;

    @PostMapping("/list")
    public ApiResponse<List<ProcessParameter>> list(@RequestBody ProcessParameter param) {
        return ApiResponse.success(processParameterService.findByCondition(param));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProcessParameter> getById(@PathVariable Integer id) {
        return ApiResponse.success(processParameterService.findById(id));
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@Valid @RequestBody ProcessParamRequest request) {
        processParameterService.save(request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        processParameterService.delete(id);
        return ApiResponse.success();
    }
}

package com.yongxing.tea.controller;

import com.yongxing.tea.dto.ApiResponse;
import com.yongxing.tea.entity.ProcessRecord;
import com.yongxing.tea.service.ProcessRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/process-record")
@RequiredArgsConstructor
public class ProcessRecordController {

    private final ProcessRecordService processRecordService;

    @GetMapping("/list")
    public ApiResponse<List<ProcessRecord>> list() {
        return ApiResponse.success(processRecordService.findAll());
    }

    @PostMapping("/query")
    public ApiResponse<List<ProcessRecord>> query(@RequestBody ProcessRecord condition) {
        return ApiResponse.success(processRecordService.findByCondition(condition));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProcessRecord> getById(@PathVariable Integer id) {
        return ApiResponse.success(processRecordService.getById(id));
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@RequestBody ProcessRecord record) {
        processRecordService.save(record);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        processRecordService.delete(id);
        return ApiResponse.success();
    }
}

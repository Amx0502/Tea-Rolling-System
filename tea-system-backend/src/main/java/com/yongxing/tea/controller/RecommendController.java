package com.yongxing.tea.controller;

import com.yongxing.tea.dto.ApiResponse;
import com.yongxing.tea.dto.OptimizeRequest;
import com.yongxing.tea.dto.OptimizeResponse;
import com.yongxing.tea.dto.QueryRecommendRequest;
import com.yongxing.tea.dto.RecommendResult;
import com.yongxing.tea.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    @PostMapping("/query")
    public ApiResponse<List<RecommendResult>> query(@RequestBody QueryRecommendRequest request) {
        return ApiResponse.success(recommendService.queryRecommend(request));
    }

    @PostMapping("/optimize")
    public ApiResponse<OptimizeResponse> optimize(@Valid @RequestBody OptimizeRequest request) {
        return ApiResponse.success(recommendService.optimize(request));
    }
}

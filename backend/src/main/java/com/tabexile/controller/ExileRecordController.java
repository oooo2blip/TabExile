package com.tabexile.controller;

import com.tabexile.dto.ApiResponse;
import com.tabexile.dto.ExileRecordResponse;
import com.tabexile.service.ExileRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exile-records")
@RequiredArgsConstructor
public class ExileRecordController {
    
    private final ExileRecordService exileRecordService;
    
    @GetMapping
    public ApiResponse<List<ExileRecordResponse>> getAllRecords() {
        List<ExileRecordResponse> records = exileRecordService.getAllRecords();
        return ApiResponse.success(records);
    }
}

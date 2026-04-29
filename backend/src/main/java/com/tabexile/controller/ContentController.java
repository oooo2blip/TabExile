package com.tabexile.controller;

import com.tabexile.dto.ApiResponse;
import com.tabexile.dto.ContentResponse;
import com.tabexile.dto.CreateContentRequest;
import com.tabexile.entity.Content;
import com.tabexile.service.ContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contents")
@RequiredArgsConstructor
public class ContentController {
    
    private final ContentService contentService;
    
    @PostMapping
    public ApiResponse<ContentResponse> createContent(@RequestBody CreateContentRequest request) {
        try {
            Content content = contentService.createContent(request.getText());
            return ApiResponse.success("创建成功", contentService.toResponse(content));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping
    public ApiResponse<List<ContentResponse>> getActiveContents() {
        List<ContentResponse> contents = contentService.getActiveContents();
        return ApiResponse.success(contents);
    }
    
    @PostMapping("/{id}/keep")
    public ApiResponse<ContentResponse> keepContent(@PathVariable Long id) {
        try {
            Content content = contentService.keepContent(id);
            return ApiResponse.success("保留成功", contentService.toResponse(content));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/{id}/final-keep")
    public ApiResponse<ContentResponse> setFinalKeep(@PathVariable Long id) {
        try {
            Content content = contentService.setFinalKeep(id);
            return ApiResponse.success("已标记为最终保留", contentService.toResponse(content));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/{id}/exile")
    public ApiResponse<Void> exileContent(@PathVariable Long id) {
        try {
            contentService.exileContent(id, false);
            return ApiResponse.success("流放成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/batch-exile")
    public ApiResponse<Void> batchExile(@RequestBody List<Long> contentIds) {
        try {
            contentService.exileMultipleContents(contentIds, false);
            return ApiResponse.success("批量流放成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}

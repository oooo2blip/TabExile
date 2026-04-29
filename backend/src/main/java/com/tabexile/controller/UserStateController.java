package com.tabexile.controller;

import com.tabexile.dto.ApiResponse;
import com.tabexile.dto.UserStateResponse;
import com.tabexile.service.UserStateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-state")
@RequiredArgsConstructor
public class UserStateController {
    
    private final UserStateService userStateService;
    
    @GetMapping
    public ApiResponse<UserStateResponse> getUserState() {
        UserStateResponse state = userStateService.getUserStateResponse();
        return ApiResponse.success(state);
    }
}

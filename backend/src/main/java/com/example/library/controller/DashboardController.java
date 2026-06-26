package com.example.library.controller;

import com.example.library.dto.ApiResponse;
import com.example.library.dto.DashboardDto;
import com.example.library.service.DashboardService;
import com.example.library.service.NotificationSchedulerService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DashboardController {

    private final DashboardService dashboardService;
    private final NotificationSchedulerService notificationSchedulerService;

    public DashboardController(
            DashboardService dashboardService,
            NotificationSchedulerService notificationSchedulerService
    ) {
        this.dashboardService = dashboardService;
        this.notificationSchedulerService = notificationSchedulerService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardDto> dashboard(Authentication authentication) {
        notificationSchedulerService.tryRunDailyIfDue();
        UUID userId = (UUID) authentication.getPrincipal();
        return ApiResponse.ok(dashboardService.getDashboard(userId));
    }
}

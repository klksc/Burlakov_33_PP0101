package com.example.library.controller;

import com.example.library.dto.ApiResponse;
import com.example.library.service.NotificationSchedulerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    private final NotificationSchedulerService notificationSchedulerService;

    public HealthController(NotificationSchedulerService notificationSchedulerService) {
        this.notificationSchedulerService = notificationSchedulerService;
    }

    @GetMapping({"/api/v1/health", "/health"})
    public ApiResponse<Map<String, String>> health() {
        notificationSchedulerService.tryRunDailyIfDue();
        return ApiResponse.ok(Map.of("status", "ok"));
    }
}

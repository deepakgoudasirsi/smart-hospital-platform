package com.smarthospital.notification.controller;

import com.smarthospital.common.dto.ApiResponse;
import com.smarthospital.notification.service.NotificationDispatcher;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationDispatcher dispatcher;

    public NotificationController(NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @PostMapping("/send")
    public ApiResponse<String> send(@RequestBody Map<String, String> body) {
        dispatcher.dispatch(
                body.getOrDefault("channel", "EMAIL"),
                body.get("recipient"),
                body.get("subject"),
                body.get("body"));
        return ApiResponse.ok("Notification dispatched");
    }
}

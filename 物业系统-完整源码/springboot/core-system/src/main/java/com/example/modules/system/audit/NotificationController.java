package com.example.modules.system.audit;

import com.example.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }
    @GetMapping("/mine")
    public Result mine(@RequestHeader("X-User-Id") Long userId, @RequestParam(defaultValue = "20") int limit) { return Result.success(service.list(userId, limit)); }
    @PostMapping("/{id}/read")
    public Result read(@PathVariable Long id, @RequestHeader("X-User-Id") Long userId) { service.markRead(id, userId); return Result.success(); }
    @PostMapping("/read-all")
    public Result readAll(@RequestHeader("X-User-Id") Long userId) { return Result.success(service.markAllRead(userId)); }
}

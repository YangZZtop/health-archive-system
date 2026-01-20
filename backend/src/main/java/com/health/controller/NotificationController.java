package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.Result;
import com.health.entity.Notification;
import com.health.mapper.NotificationMapper;
import com.health.security.UserContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 通知消息控制器
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationMapper notificationMapper;
    
    /**
     * 获取通知列表
     */
    @GetMapping
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        UserContext ctx = UserContext.get();
        
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>()
                .orderByDesc(Notification::getCreatedAt);
        
        // 根据角色过滤
        if (ctx.isDoctor()) {
            // 医生看到发给自己社区的通知
            wrapper.and(w -> w
                    .eq(Notification::getTargetType, "all")
                    .or().eq(Notification::getSenderType, "doctor").eq(Notification::getSenderId, ctx.getUserId())
            );
        } else if (ctx.isResident()) {
            // 居民看到发给自己的通知
            wrapper.eq(Notification::getTargetType, "all");
        }
        
        Page<Notification> pageResult = notificationMapper.selectPage(new Page<>(page, pageSize), wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        
        return Result.success(result);
    }
    
    /**
     * 发送通知
     */
    @PostMapping
    public Result<?> send(@RequestBody NotificationDTO dto) {
        UserContext ctx = UserContext.get();
        
        if (!ctx.isAdmin() && !ctx.isDoctor()) {
            return Result.error("无权限发送通知");
        }
        
        Notification notification = new Notification();
        notification.setSenderType(ctx.isAdmin() ? "admin" : "doctor");
        notification.setSenderId(ctx.getUserId());
        notification.setTargetType(dto.getTargetType());
        notification.setTargetValue(dto.getTargetValue());
        notification.setTitle(dto.getTitle());
        notification.setContent(dto.getContent());
        notification.setNotifyType(dto.getNotifyType());
        
        notificationMapper.insert(notification);
        
        return Result.success(notification);
    }
    
    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        notificationMapper.deleteById(id);
        return Result.success();
    }
    
    @Data
    static class NotificationDTO {
        private String targetType; // all/community/population
        private String targetValue;
        private String title;
        private String content;
        private String notifyType;
    }
}

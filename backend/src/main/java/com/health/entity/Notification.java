package com.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 通知消息实体
 */
@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 发送者类型：admin/doctor */
    private String senderType;
    
    private Long senderId;
    
    /** 目标类型：all/community/population */
    private String targetType;
    
    private String targetValue;
    
    private String title;
    
    private String content;
    
    /** 通知类型 */
    private String notifyType;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableLogic
    private Integer deleted;
    
    // 非数据库字段
    @TableField(exist = false)
    private String senderName;
    
    @TableField(exist = false)
    private Boolean isRead;
}

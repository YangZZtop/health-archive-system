package com.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 体检档案实体
 */
@Data
@TableName(value = "checkup_record", autoResultMap = true)
public class CheckupRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long residentId;
    
    /** 类型：adult/child */
    private String type;
    
    private LocalDate checkupDate;
    
    private String doctorName;
    
    /** 体检数据（JSON） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> data;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
    
    // 非数据库字段
    @TableField(exist = false)
    private String residentName;
    
    @TableField(exist = false)
    private Integer residentAge;
    
    @TableField(exist = false)
    private String familyCode;
}

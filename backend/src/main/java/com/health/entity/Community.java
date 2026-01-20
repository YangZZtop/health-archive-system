package com.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 社区实体
 */
@Data
@TableName("community")
public class Community {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long regionId;
    
    private String name;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
    
    // 非数据库字段
    @TableField(exist = false)
    private List<District> districts;
    
    @TableField(exist = false)
    private List<Doctor> doctors;
}

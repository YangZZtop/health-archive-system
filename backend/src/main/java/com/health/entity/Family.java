package com.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 家庭实体
 */
@Data
@TableName("family")
public class Family {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 家庭编号 */
    private String familyCode;
    
    private Long districtId;
    
    private String address;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
    
    // 非数据库字段
    @TableField(exist = false)
    private List<Resident> members;
    
    @TableField(exist = false)
    private String districtName;
    
    @TableField(exist = false)
    private String communityName;
}

package com.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * 居民实体
 */
@Data
@TableName("resident")
public class Resident {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long familyId;
    
    private String name;
    
    /** 性别：M/F */
    private String gender;
    
    private LocalDate birthDate;
    
    /** 身份证号 */
    private String idCard;
    
    private String phone;
    
    /** 是否户主 */
    private Integer isHouseholder;
    
    /** 疾病标签：hypertension,diabetes */
    private String diseaseTags;
    
    /** 人群标签：child,mental_disorder */
    private String populationTag;
    
    /** 登记医生 */
    private String registerDoctor;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
    
    // 非数据库字段
    @TableField(exist = false)
    private String familyCode;
    
    @TableField(exist = false)
    private String districtName;
    
    @TableField(exist = false)
    private String communityName;
    
    @TableField(exist = false)
    private String address;
    
    /** 计算年龄 */
    public Integer getAge() {
        if (birthDate == null) return null;
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}

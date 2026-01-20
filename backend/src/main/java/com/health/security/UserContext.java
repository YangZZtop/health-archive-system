package com.health.security;

import lombok.Data;

/**
 * 当前登录用户上下文
 */
@Data
public class UserContext {
    private Long userId;
    private String userType; // admin/doctor/resident
    private String name;
    private Long regionId;    // 管理员所属区域
    private Long communityId; // 医生所属社区
    private String districtIds; // 医生管辖小区
    
    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();
    
    public static void set(UserContext context) {
        CONTEXT.set(context);
    }
    
    public static UserContext get() {
        return CONTEXT.get();
    }
    
    public static void clear() {
        CONTEXT.remove();
    }
    
    public boolean isAdmin() {
        return "admin".equals(userType);
    }
    
    public boolean isDoctor() {
        return "doctor".equals(userType);
    }
    
    public boolean isResident() {
        return "resident".equals(userType);
    }
}

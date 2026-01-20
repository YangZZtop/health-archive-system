package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.common.Result;
import com.health.entity.Admin;
import com.health.mapper.AdminMapper;
import com.health.security.UserContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 区域管理员控制器
 */
@RestController
@RequestMapping("/api/admins")
@RequiredArgsConstructor
public class AdminController {
    
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 获取本区域管理员列表
     */
    @GetMapping
    public Result<?> list() {
        UserContext ctx = UserContext.get();
        if (!ctx.isAdmin()) {
            return Result.error("无权限");
        }
        
        List<Admin> admins = adminMapper.selectList(
            new LambdaQueryWrapper<Admin>().eq(Admin::getRegionId, ctx.getRegionId())
        );
        
        List<Map<String, Object>> result = admins.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("username", a.getPhone()); // 用手机号作为用户名
            map.put("name", a.getName());
            map.put("phone", a.getPhone());
            map.put("status", a.getStatus() != null ? a.getStatus() : "active");
            map.put("createdAt", a.getCreatedAt());
            return map;
        }).toList();
        
        return Result.success(result);
    }
    
    /**
     * 新增管理员
     */
    @PostMapping
    public Result<?> create(@RequestBody AdminDTO dto) {
        UserContext ctx = UserContext.get();
        if (!ctx.isAdmin()) {
            return Result.error("无权限");
        }
        
        // 检查手机号是否已存在
        if (adminMapper.selectCount(new LambdaQueryWrapper<Admin>().eq(Admin::getPhone, dto.getPhone())) > 0) {
            return Result.error("该手机号已注册");
        }
        
        Admin admin = new Admin();
        admin.setRegionId(ctx.getRegionId());
        admin.setName(dto.getName());
        admin.setPhone(dto.getPhone());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        adminMapper.insert(admin);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", admin.getId());
        result.put("name", admin.getName());
        result.put("phone", admin.getPhone());
        
        return Result.success(result);
    }
    
    /**
     * 更新管理员
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody AdminDTO dto) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        
        if (dto.getName() != null) admin.setName(dto.getName());
        if (dto.getPhone() != null) admin.setPhone(dto.getPhone());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        
        adminMapper.updateById(admin);
        return Result.success();
    }
    
    /**
     * 删除管理员
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        UserContext ctx = UserContext.get();
        
        // 不能删除自己
        if (ctx.getUserId().equals(id)) {
            return Result.error("不能删除自己");
        }
        
        adminMapper.deleteById(id);
        return Result.success();
    }
    
    /**
     * 切换管理员状态
     */
    @PutMapping("/{id}/toggle-status")
    public Result<?> toggleStatus(@PathVariable Long id) {
        UserContext ctx = UserContext.get();
        
        // 不能禁用自己
        if (ctx.getUserId().equals(id)) {
            return Result.error("不能禁用自己");
        }
        
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        
        String currentStatus = admin.getStatus() != null ? admin.getStatus() : "active";
        admin.setStatus("active".equals(currentStatus) ? "disabled" : "active");
        adminMapper.updateById(admin);
        
        return Result.success();
    }
    
    @Data
    static class AdminDTO {
        private String name;
        private String phone;
        private String password;
    }
}

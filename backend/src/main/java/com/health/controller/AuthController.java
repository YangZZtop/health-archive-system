package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.common.Result;
import com.health.entity.*;
import com.health.mapper.*;
import com.health.security.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AdminMapper adminMapper;
    private final DoctorMapper doctorMapper;
    private final ResidentMapper residentMapper;
    private final RegionMapper regionMapper;
    private final CommunityMapper communityMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 管理员注册
     */
    @PostMapping("/admin/register")
    public Result<?> adminRegister(@RequestBody AdminRegisterDTO dto) {
        // 检查手机号是否已存在
        if (adminMapper.selectCount(new LambdaQueryWrapper<Admin>().eq(Admin::getPhone, dto.getPhone())) > 0) {
            return Result.error("该手机号已注册");
        }
        
        // 创建区域
        Region region = new Region();
        region.setName(dto.getRegionName());
        regionMapper.insert(region);
        
        // 创建管理员
        Admin admin = new Admin();
        admin.setRegionId(region.getId());
        admin.setName(dto.getName());
        admin.setPhone(dto.getPhone());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        adminMapper.insert(admin);
        
        // 生成 Token
        String token = jwtUtil.generateToken(admin.getId(), "admin", admin.getName());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildAdminInfo(admin, region));
        
        return Result.success(result);
    }
    
    /**
     * 管理员登录
     */
    @PostMapping("/admin/login")
    public Result<?> adminLogin(@RequestBody LoginDTO dto) {
        Admin admin = adminMapper.selectOne(
            new LambdaQueryWrapper<Admin>().eq(Admin::getPhone, dto.getPhone())
        );
        
        if (admin == null || !passwordEncoder.matches(dto.getPassword(), admin.getPassword())) {
            return Result.error("手机号或密码错误");
        }
        
        Region region = regionMapper.selectById(admin.getRegionId());
        String token = jwtUtil.generateToken(admin.getId(), "admin", admin.getName());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildAdminInfo(admin, region));
        
        return Result.success(result);
    }
    
    /**
     * 医生登录
     */
    @PostMapping("/doctor/login")
    public Result<?> doctorLogin(@RequestBody LoginDTO dto) {
        Doctor doctor = doctorMapper.selectOne(
            new LambdaQueryWrapper<Doctor>().eq(Doctor::getPhone, dto.getPhone())
        );
        
        if (doctor == null || !passwordEncoder.matches(dto.getPassword(), doctor.getPassword())) {
            return Result.error("手机号或密码错误");
        }
        
        Community community = communityMapper.selectById(doctor.getCommunityId());
        String token = jwtUtil.generateToken(doctor.getId(), "doctor", doctor.getName());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildDoctorInfo(doctor, community));
        
        return Result.success(result);
    }
    
    /**
     * 居民登录（身份证号）
     */
    @PostMapping("/resident/login")
    public Result<?> residentLogin(@RequestBody ResidentLoginDTO dto) {
        Resident resident = residentMapper.selectOne(
            new LambdaQueryWrapper<Resident>().eq(Resident::getIdCard, dto.getIdCard())
        );
        
        if (resident == null) {
            return Result.error("该身份证号未登记，请联系社区医生");
        }
        
        String token = jwtUtil.generateToken(resident.getId(), "resident", resident.getName());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildResidentInfo(resident));
        
        return Result.success(result);
    }
    
    private Map<String, Object> buildAdminInfo(Admin admin, Region region) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", admin.getId());
        info.put("name", admin.getName());
        info.put("phone", admin.getPhone());
        info.put("role", "admin");
        info.put("regionId", region.getId());
        info.put("regionName", region.getName());
        return info;
    }
    
    private Map<String, Object> buildDoctorInfo(Doctor doctor, Community community) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", doctor.getId());
        info.put("name", doctor.getName());
        info.put("phone", doctor.getPhone());
        info.put("role", "doctor");
        info.put("communityId", community.getId());
        info.put("communityName", community.getName());
        info.put("districtIds", doctor.getDistrictIds());
        return info;
    }
    
    private Map<String, Object> buildResidentInfo(Resident resident) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", resident.getId());
        info.put("name", resident.getName());
        info.put("gender", resident.getGender());
        info.put("age", resident.getAge());
        info.put("role", "resident");
        return info;
    }
    
    @Data
    static class AdminRegisterDTO {
        private String regionName;
        private String name;
        private String phone;
        private String password;
    }
    
    @Data
    static class LoginDTO {
        private String phone;
        private String password;
    }
    
    @Data
    static class ResidentLoginDTO {
        private String idCard;
    }
}

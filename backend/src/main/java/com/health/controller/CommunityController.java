package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.common.Result;
import com.health.entity.*;
import com.health.mapper.*;
import com.health.security.UserContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 社区管理控制器（含小区、医生）
 */
@RestController
@RequestMapping("/api/communities")
@RequiredArgsConstructor
public class CommunityController {
    
    private final CommunityMapper communityMapper;
    private final DistrictMapper districtMapper;
    private final DoctorMapper doctorMapper;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 获取社区列表（含小区和医生）
     */
    @GetMapping
    public Result<?> list() {
        UserContext ctx = UserContext.get();
        if (!ctx.isAdmin()) {
            return Result.error("无权限");
        }
        
        List<Community> communities = communityMapper.selectList(
            new LambdaQueryWrapper<Community>().eq(Community::getRegionId, ctx.getRegionId())
        );
        
        List<Map<String, Object>> result = communities.stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            
            // 小区列表
            List<District> districts = districtMapper.selectList(
                new LambdaQueryWrapper<District>().eq(District::getCommunityId, c.getId())
            );
            map.put("districts", districts.stream().map(d -> {
                Map<String, Object> dm = new HashMap<>();
                dm.put("id", d.getId());
                dm.put("name", d.getName());
                return dm;
            }).toList());
            
            // 医生列表
            List<Doctor> doctors = doctorMapper.selectList(
                new LambdaQueryWrapper<Doctor>().eq(Doctor::getCommunityId, c.getId())
            );
            map.put("doctors", doctors.stream().map(doc -> {
                Map<String, Object> dm = new HashMap<>();
                dm.put("id", doc.getId());
                dm.put("name", doc.getName());
                dm.put("phone", doc.getPhone());
                dm.put("districtIds", doc.getDistrictIds());
                return dm;
            }).toList());
            
            return map;
        }).toList();
        
        return Result.success(result);
    }
    
    /**
     * 新增社区
     */
    @PostMapping
    public Result<?> createCommunity(@RequestBody CommunityDTO dto) {
        UserContext ctx = UserContext.get();
        if (!ctx.isAdmin()) {
            return Result.error("无权限");
        }
        
        Community community = new Community();
        community.setRegionId(ctx.getRegionId());
        community.setName(dto.getName());
        communityMapper.insert(community);
        
        return Result.success(community);
    }
    
    /**
     * 更新社区
     */
    @PutMapping("/{id}")
    public Result<?> updateCommunity(@PathVariable Long id, @RequestBody CommunityDTO dto) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            return Result.error("社区不存在");
        }
        community.setName(dto.getName());
        communityMapper.updateById(community);
        return Result.success(community);
    }
    
    /**
     * 删除社区
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteCommunity(@PathVariable Long id) {
        communityMapper.deleteById(id);
        return Result.success();
    }
    
    // ========== 小区管理 ==========
    
    /**
     * 新增小区
     */
    @PostMapping("/{communityId}/districts")
    public Result<?> createDistrict(@PathVariable Long communityId, @RequestBody DistrictDTO dto) {
        District district = new District();
        district.setCommunityId(communityId);
        district.setName(dto.getName());
        districtMapper.insert(district);
        return Result.success(district);
    }
    
    /**
     * 更新小区
     */
    @PutMapping("/districts/{id}")
    public Result<?> updateDistrict(@PathVariable Long id, @RequestBody DistrictDTO dto) {
        District district = districtMapper.selectById(id);
        if (district == null) {
            return Result.error("小区不存在");
        }
        district.setName(dto.getName());
        districtMapper.updateById(district);
        return Result.success(district);
    }
    
    /**
     * 删除小区
     */
    @DeleteMapping("/districts/{id}")
    public Result<?> deleteDistrict(@PathVariable Long id) {
        districtMapper.deleteById(id);
        return Result.success();
    }
    
    // ========== 医生管理 ==========
    
    /**
     * 新增医生
     */
    @PostMapping("/{communityId}/doctors")
    public Result<?> createDoctor(@PathVariable Long communityId, @RequestBody DoctorDTO dto) {
        // 检查手机号是否已存在
        if (doctorMapper.selectCount(new LambdaQueryWrapper<Doctor>().eq(Doctor::getPhone, dto.getPhone())) > 0) {
            return Result.error("该手机号已注册");
        }
        
        Doctor doctor = new Doctor();
        doctor.setCommunityId(communityId);
        doctor.setName(dto.getName());
        doctor.setPhone(dto.getPhone());
        doctor.setPassword(passwordEncoder.encode(dto.getPassword()));
        doctor.setDistrictIds(dto.getDistrictIds());
        doctorMapper.insert(doctor);
        
        return Result.success(doctor);
    }
    
    /**
     * 更新医生
     */
    @PutMapping("/doctors/{id}")
    public Result<?> updateDoctor(@PathVariable Long id, @RequestBody DoctorDTO dto) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) {
            return Result.error("医生不存在");
        }
        
        if (dto.getName() != null) doctor.setName(dto.getName());
        if (dto.getPhone() != null) doctor.setPhone(dto.getPhone());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            doctor.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getDistrictIds() != null) doctor.setDistrictIds(dto.getDistrictIds());
        
        doctorMapper.updateById(doctor);
        return Result.success(doctor);
    }
    
    /**
     * 删除医生
     */
    @DeleteMapping("/doctors/{id}")
    public Result<?> deleteDoctor(@PathVariable Long id) {
        doctorMapper.deleteById(id);
        return Result.success();
    }
    
    @Data
    static class CommunityDTO {
        private String name;
    }
    
    @Data
    static class DistrictDTO {
        private String name;
    }
    
    @Data
    static class DoctorDTO {
        private String name;
        private String phone;
        private String password;
        private String districtIds;
    }
}

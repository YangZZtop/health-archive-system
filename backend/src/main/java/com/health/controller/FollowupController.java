package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.common.Result;
import com.health.entity.*;
import com.health.mapper.*;
import com.health.security.UserContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

/**
 * 随访记录控制器
 */
@RestController
@RequestMapping("/api/followups")
@RequiredArgsConstructor
public class FollowupController {
    
    private final FollowupRecordMapper followupRecordMapper;
    private final ResidentMapper residentMapper;
    private final FamilyMapper familyMapper;
    
    /**
     * 获取居民的随访记录列表
     */
    @GetMapping
    public Result<?> list(
            @RequestParam Long residentId,
            @RequestParam(required = false) String type
    ) {
        LambdaQueryWrapper<FollowupRecord> wrapper = new LambdaQueryWrapper<FollowupRecord>()
                .eq(FollowupRecord::getResidentId, residentId)
                .orderByDesc(FollowupRecord::getFollowupDate);
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(FollowupRecord::getType, type);
        }
        
        List<FollowupRecord> records = followupRecordMapper.selectList(wrapper);
        
        Resident resident = residentMapper.selectById(residentId);
        Family family = resident != null ? familyMapper.selectById(resident.getFamilyId()) : null;
        
        List<Map<String, Object>> list = records.stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("type", r.getType());
            map.put("followupDate", r.getFollowupDate());
            map.put("doctorName", r.getDoctorName());
            map.put("doctorSignature", r.getDoctorSignature());
            map.put("nextFollowupDate", r.getNextFollowupDate());
            map.put("data", r.getData());
            map.put("createdAt", r.getCreatedAt());
            if (resident != null) {
                map.put("residentName", resident.getName());
                map.put("residentAge", resident.getAge());
            }
            if (family != null) {
                map.put("familyCode", family.getFamilyCode());
            }
            return map;
        }).toList();
        
        return Result.success(list);
    }
    
    /**
     * 获取随访记录详情
     */
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        FollowupRecord record = followupRecordMapper.selectById(id);
        if (record == null) {
            return Result.error("记录不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("type", record.getType());
        result.put("followupDate", record.getFollowupDate());
        result.put("doctorName", record.getDoctorName());
        result.put("doctorSignature", record.getDoctorSignature());
        result.put("nextFollowupDate", record.getNextFollowupDate());
        result.put("data", record.getData());
        result.put("createdAt", record.getCreatedAt());
        
        Resident resident = residentMapper.selectById(record.getResidentId());
        if (resident != null) {
            result.put("residentName", resident.getName());
            result.put("residentAge", resident.getAge());
            Family family = familyMapper.selectById(resident.getFamilyId());
            if (family != null) {
                result.put("familyCode", family.getFamilyCode());
            }
        }
        
        return Result.success(result);
    }
    
    /**
     * 新增随访记录
     */
    @PostMapping
    public Result<?> create(@RequestBody FollowupDTO dto) {
        UserContext ctx = UserContext.get();
        
        Resident resident = residentMapper.selectById(dto.getResidentId());
        if (resident == null) {
            return Result.error("居民不存在");
        }
        
        // 精神障碍随访：检查居民是否已标记
        if ("mental_disorder".equals(dto.getType())) {
            if (!"mental_disorder".equals(resident.getPopulationTag())) {
                return Result.error("该居民未被标记为精神障碍患者，无法添加精神障碍随访");
            }
        }
        
        FollowupRecord record = new FollowupRecord();
        record.setResidentId(dto.getResidentId());
        record.setType(dto.getType());
        record.setFollowupDate(dto.getFollowupDate() != null ? dto.getFollowupDate() : LocalDate.now());
        record.setDoctorName(dto.getDoctorName());
        record.setDoctorSignature(dto.getDoctorSignature());
        record.setNextFollowupDate(dto.getNextFollowupDate());
        record.setData(dto.getData());
        
        followupRecordMapper.insert(record);
        
        return Result.success(record);
    }
    
    /**
     * 更新随访记录
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody FollowupDTO dto) {
        FollowupRecord record = followupRecordMapper.selectById(id);
        if (record == null) {
            return Result.error("记录不存在");
        }
        
        if (dto.getFollowupDate() != null) record.setFollowupDate(dto.getFollowupDate());
        if (dto.getDoctorName() != null) record.setDoctorName(dto.getDoctorName());
        if (dto.getDoctorSignature() != null) record.setDoctorSignature(dto.getDoctorSignature());
        if (dto.getNextFollowupDate() != null) record.setNextFollowupDate(dto.getNextFollowupDate());
        if (dto.getData() != null) record.setData(dto.getData());
        
        followupRecordMapper.updateById(record);
        
        return Result.success(record);
    }
    
    /**
     * 删除随访记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        followupRecordMapper.deleteById(id);
        return Result.success();
    }
    
    @Data
    static class FollowupDTO {
        private Long residentId;
        private String type; // hypertension/diabetes/mental_disorder
        private LocalDate followupDate;
        private String doctorName;
        private String doctorSignature;
        private LocalDate nextFollowupDate;
        private Map<String, Object> data;
    }
}

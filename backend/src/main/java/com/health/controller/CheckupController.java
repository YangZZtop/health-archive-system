package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.common.Result;
import com.health.entity.*;
import com.health.mapper.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

/**
 * 体检档案控制器
 */
@RestController
@RequestMapping("/api/checkups")
@RequiredArgsConstructor
public class CheckupController {
    
    private final CheckupRecordMapper checkupRecordMapper;
    private final ResidentMapper residentMapper;
    private final FamilyMapper familyMapper;
    
    /**
     * 获取居民的体检档案列表
     */
    @GetMapping
    public Result<?> list(@RequestParam Long residentId) {
        List<CheckupRecord> records = checkupRecordMapper.selectList(
            new LambdaQueryWrapper<CheckupRecord>()
                .eq(CheckupRecord::getResidentId, residentId)
                .orderByDesc(CheckupRecord::getCheckupDate)
        );
        
        Resident resident = residentMapper.selectById(residentId);
        Family family = resident != null ? familyMapper.selectById(resident.getFamilyId()) : null;
        
        List<Map<String, Object>> list = records.stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("type", r.getType());
            map.put("checkupDate", r.getCheckupDate());
            map.put("doctorName", r.getDoctorName());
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
     * 获取体检档案详情
     */
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        CheckupRecord record = checkupRecordMapper.selectById(id);
        if (record == null) {
            return Result.error("档案不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("type", record.getType());
        result.put("checkupDate", record.getCheckupDate());
        result.put("doctorName", record.getDoctorName());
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
     * 新增体检档案
     */
    @PostMapping
    public Result<?> create(@RequestBody CheckupDTO dto) {
        Resident resident = residentMapper.selectById(dto.getResidentId());
        if (resident == null) {
            return Result.error("居民不存在");
        }
        
        // 根据年龄自动判断类型
        String type = dto.getType();
        if (type == null) {
            type = resident.getAge() != null && resident.getAge() < 18 ? "child" : "adult";
        }
        
        CheckupRecord record = new CheckupRecord();
        record.setResidentId(dto.getResidentId());
        record.setType(type);
        record.setCheckupDate(dto.getCheckupDate() != null ? dto.getCheckupDate() : LocalDate.now());
        record.setDoctorName(dto.getDoctorName());
        record.setData(dto.getData());
        
        checkupRecordMapper.insert(record);
        
        return Result.success(record);
    }
    
    /**
     * 更新体检档案
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody CheckupDTO dto) {
        CheckupRecord record = checkupRecordMapper.selectById(id);
        if (record == null) {
            return Result.error("档案不存在");
        }
        
        if (dto.getCheckupDate() != null) record.setCheckupDate(dto.getCheckupDate());
        if (dto.getDoctorName() != null) record.setDoctorName(dto.getDoctorName());
        if (dto.getData() != null) record.setData(dto.getData());
        
        checkupRecordMapper.updateById(record);
        
        return Result.success(record);
    }
    
    /**
     * 删除体检档案
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        checkupRecordMapper.deleteById(id);
        return Result.success();
    }
    
    @Data
    static class CheckupDTO {
        private Long residentId;
        private String type;
        private LocalDate checkupDate;
        private String doctorName;
        private Map<String, Object> data;
    }
}

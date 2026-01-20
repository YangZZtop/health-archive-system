package com.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.Result;
import com.health.entity.*;
import com.health.mapper.*;
import com.health.security.UserContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 居民管理控制器
 */
@RestController
@RequestMapping("/api/residents")
@RequiredArgsConstructor
public class ResidentController {
    
    private final ResidentMapper residentMapper;
    private final FamilyMapper familyMapper;
    private final DistrictMapper districtMapper;
    private final CommunityMapper communityMapper;
    
    /**
     * 居民列表（分页+筛选）
     */
    @GetMapping
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String diseaseTag,
            @RequestParam(required = false) String populationTag,
            @RequestParam(required = false) Integer ageMin,
            @RequestParam(required = false) Integer ageMax
    ) {
        UserContext ctx = UserContext.get();
        
        // 构建查询条件
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<>();
        
        // 权限过滤：医生只能看管辖小区
        if (ctx.isDoctor() && StringUtils.hasText(ctx.getDistrictIds())) {
            List<Long> districtIdList = Arrays.stream(ctx.getDistrictIds().split(","))
                    .map(Long::parseLong).collect(Collectors.toList());
            List<Long> familyIds = familyMapper.selectList(
                    new LambdaQueryWrapper<Family>().in(Family::getDistrictId, districtIdList)
            ).stream().map(Family::getId).collect(Collectors.toList());
            
            if (familyIds.isEmpty()) {
                return Result.success(Map.of("list", List.of(), "total", 0));
            }
            wrapper.in(Resident::getFamilyId, familyIds);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Resident::getName, keyword)
                    .or().exists("SELECT 1 FROM family f WHERE f.id = resident.family_id AND f.family_code LIKE '%" + keyword + "%'"));
        }
        
        // 性别筛选
        if (StringUtils.hasText(gender)) {
            wrapper.eq(Resident::getGender, gender);
        }
        
        // 疾病标签筛选
        if (StringUtils.hasText(diseaseTag)) {
            wrapper.like(Resident::getDiseaseTags, diseaseTag);
        }
        
        // 人群标签筛选
        if (StringUtils.hasText(populationTag)) {
            wrapper.eq(Resident::getPopulationTag, populationTag);
        }
        
        // 年龄筛选
        if (ageMin != null) {
            LocalDate maxBirth = LocalDate.now().minusYears(ageMin);
            wrapper.le(Resident::getBirthDate, maxBirth);
        }
        if (ageMax != null) {
            LocalDate minBirth = LocalDate.now().minusYears(ageMax + 1);
            wrapper.gt(Resident::getBirthDate, minBirth);
        }
        
        // 小区筛选
        if (districtId != null) {
            List<Long> familyIds = familyMapper.selectList(
                    new LambdaQueryWrapper<Family>().eq(Family::getDistrictId, districtId)
            ).stream().map(Family::getId).collect(Collectors.toList());
            if (familyIds.isEmpty()) {
                return Result.success(Map.of("list", List.of(), "total", 0));
            }
            wrapper.in(Resident::getFamilyId, familyIds);
        }
        
        // 分页查询
        Page<Resident> pageResult = residentMapper.selectPage(new Page<>(page, pageSize), wrapper);
        
        // 填充关联信息
        List<Map<String, Object>> list = pageResult.getRecords().stream().map(this::enrichResident).collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", pageResult.getTotal());
        
        return Result.success(result);
    }
    
    /**
     * 统计数据
     */
    @GetMapping("/stats")
    public Result<?> stats() {
        UserContext ctx = UserContext.get();
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<>();
        
        // 权限过滤
        if (ctx.isDoctor() && StringUtils.hasText(ctx.getDistrictIds())) {
            List<Long> districtIdList = Arrays.stream(ctx.getDistrictIds().split(","))
                    .map(Long::parseLong).collect(Collectors.toList());
            List<Long> familyIds = familyMapper.selectList(
                    new LambdaQueryWrapper<Family>().in(Family::getDistrictId, districtIdList)
            ).stream().map(Family::getId).collect(Collectors.toList());
            if (!familyIds.isEmpty()) {
                wrapper.in(Resident::getFamilyId, familyIds);
            }
        }
        
        List<Resident> all = residentMapper.selectList(wrapper);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", all.size());
        stats.put("hypertension", all.stream().filter(r -> r.getDiseaseTags() != null && r.getDiseaseTags().contains("hypertension")).count());
        stats.put("diabetes", all.stream().filter(r -> r.getDiseaseTags() != null && r.getDiseaseTags().contains("diabetes")).count());
        stats.put("children", all.stream().filter(r -> "child".equals(r.getPopulationTag())).count());
        stats.put("mentalDisorder", all.stream().filter(r -> "mental_disorder".equals(r.getPopulationTag())).count());
        
        return Result.success(stats);
    }
    
    /**
     * 居民详情
     */
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Resident resident = residentMapper.selectById(id);
        if (resident == null) {
            return Result.error("居民不存在");
        }
        return Result.success(enrichResident(resident));
    }
    
    /**
     * 新增居民
     */
    @PostMapping
    public Result<?> create(@RequestBody ResidentDTO dto) {
        UserContext ctx = UserContext.get();
        
        // 检查身份证是否已存在
        if (residentMapper.selectCount(new LambdaQueryWrapper<Resident>().eq(Resident::getIdCard, dto.getIdCard())) > 0) {
            return Result.error("该身份证号已登记");
        }
        
        // 处理家庭
        Family family;
        if (StringUtils.hasText(dto.getFamilyCode())) {
            family = familyMapper.selectOne(new LambdaQueryWrapper<Family>().eq(Family::getFamilyCode, dto.getFamilyCode()));
            if (family == null) {
                // 创建新家庭
                family = new Family();
                family.setFamilyCode(dto.getFamilyCode());
                family.setDistrictId(dto.getDistrictId());
                family.setAddress(dto.getAddress());
                familyMapper.insert(family);
            }
        } else {
            // 自动生成家庭编码
            family = new Family();
            family.setFamilyCode("F" + System.currentTimeMillis());
            family.setDistrictId(dto.getDistrictId());
            family.setAddress(dto.getAddress());
            familyMapper.insert(family);
        }
        
        // 创建居民
        Resident resident = new Resident();
        resident.setFamilyId(family.getId());
        resident.setName(dto.getName());
        resident.setGender(dto.getGender());
        resident.setBirthDate(dto.getBirthDate());
        resident.setIdCard(dto.getIdCard());
        resident.setPhone(dto.getPhone());
        resident.setIsHouseholder(dto.getIsHouseholder() != null && dto.getIsHouseholder() ? 1 : 0);
        resident.setDiseaseTags(dto.getDiseaseTags());
        resident.setRegisterDoctor(ctx.getName());
        
        // 自动标记儿童
        if (resident.getAge() != null && resident.getAge() < 18) {
            resident.setPopulationTag("child");
        } else if (StringUtils.hasText(dto.getPopulationTag())) {
            // 精神障碍标记仅管理员可设置
            if ("mental_disorder".equals(dto.getPopulationTag()) && !ctx.isAdmin()) {
                return Result.error("精神障碍标记仅管理员可操作");
            }
            resident.setPopulationTag(dto.getPopulationTag());
        }
        
        residentMapper.insert(resident);
        
        return Result.success(enrichResident(resident));
    }
    
    /**
     * 更新居民
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody ResidentDTO dto) {
        UserContext ctx = UserContext.get();
        Resident resident = residentMapper.selectById(id);
        if (resident == null) {
            return Result.error("居民不存在");
        }
        
        // 更新基本信息
        if (StringUtils.hasText(dto.getName())) resident.setName(dto.getName());
        if (StringUtils.hasText(dto.getGender())) resident.setGender(dto.getGender());
        if (dto.getBirthDate() != null) resident.setBirthDate(dto.getBirthDate());
        if (StringUtils.hasText(dto.getPhone())) resident.setPhone(dto.getPhone());
        if (dto.getIsHouseholder() != null) resident.setIsHouseholder(dto.getIsHouseholder() ? 1 : 0);
        if (dto.getDiseaseTags() != null) resident.setDiseaseTags(dto.getDiseaseTags());
        
        // 人群标记
        if (dto.getPopulationTag() != null) {
            if ("mental_disorder".equals(dto.getPopulationTag()) && !ctx.isAdmin()) {
                return Result.error("精神障碍标记仅管理员可操作");
            }
            resident.setPopulationTag(dto.getPopulationTag());
        }
        
        residentMapper.updateById(resident);
        
        return Result.success(enrichResident(resident));
    }
    
    /**
     * 删除居民
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        residentMapper.deleteById(id);
        return Result.success();
    }
    
    /**
     * 填充居民关联信息
     */
    private Map<String, Object> enrichResident(Resident resident) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", resident.getId());
        map.put("name", resident.getName());
        map.put("gender", resident.getGender());
        map.put("age", resident.getAge());
        map.put("birthDate", resident.getBirthDate());
        map.put("idCard", resident.getIdCard());
        map.put("phone", resident.getPhone());
        map.put("isHouseholder", resident.getIsHouseholder() == 1);
        map.put("diseaseTags", resident.getDiseaseTags());
        map.put("populationTag", resident.getPopulationTag());
        map.put("registerDoctor", resident.getRegisterDoctor());
        
        // 家庭信息
        Family family = familyMapper.selectById(resident.getFamilyId());
        if (family != null) {
            map.put("familyCode", family.getFamilyCode());
            map.put("address", family.getAddress());
            
            District district = districtMapper.selectById(family.getDistrictId());
            if (district != null) {
                map.put("districtId", district.getId());
                map.put("districtName", district.getName());
                
                Community community = communityMapper.selectById(district.getCommunityId());
                if (community != null) {
                    map.put("communityId", community.getId());
                    map.put("communityName", community.getName());
                }
            }
        }
        
        return map;
    }
    
    @Data
    static class ResidentDTO {
        private String name;
        private String gender;
        private LocalDate birthDate;
        private String idCard;
        private String phone;
        private Boolean isHouseholder;
        private String diseaseTags;
        private String populationTag;
        private String familyCode;
        private Long districtId;
        private String address;
    }
}

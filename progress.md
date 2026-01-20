# Project: 社区居民健康档案管理系统
_Last updated: 2026-01-20_

## Pinned（关键约束）
- 三端架构：区域管理端(PC) + 社区医生端(PC) + 居民端(H5)
- 严重精神障碍患者标记：仅区域管理员可操作
- 所有档案操作必须记录责任医生姓名
- 居民使用身份证号登录（无注册功能）
- 后端技术栈：Java Spring Boot
- 图标库：MingCute（不使用 emoji）

## Decisions（决策记录）
- 2026-01-20: 档案分为体检档案（成人/儿童）和随访档案（高血压/糖尿病/精神障碍）
- 2026-01-20: 精神障碍随访按钮仅对已标记者显示
- 2026-01-20: 搜索姓名/家庭编号时显示所有家庭成员
- 2026-01-20: 设计策略采用混合模式 - PC端 Shadcn 风格 + H5端毛玻璃风格
- 2026-01-20: 主色调选用医疗蓝（#2563eb / #3b82f6）
- 2026-01-20: 前端使用 Vue 3 + TailwindCSS + Pinia
- 2026-01-20: MingCute CSS 移除硬编码颜色，让图标继承父元素颜色

## TODO（待办清单）
（无）

## In Progress
（无）

## Done（已完成，最近的在前）
- 2026-01-20: [#16] 移除所有 H5 页面 emoji，替换为 MingCute 图标（Home/Checkup/CheckupDetail/Followup/Messages）
- 2026-01-20: [#15] 添加体检/随访报告打印功能（window.print + 打印样式）
- 2026-01-20: [#14] 添加体检/随访报告查看详情弹窗（admin/doctor ResidentDetail.vue）
- 2026-01-20: [#13] 修复 400 错误（data: JSON.stringify → data: data 直接传对象）
- 2026-01-20: [#8] 接入 ECharts 图表库（admin/Analytics.vue + doctor/Analytics.vue）
- 2026-01-20: [#12] 修复 MingCute 图标颜色问题（移除 CSS 中的硬编码颜色）
- 2026-01-20: [#11] 修复 Accounts.vue API 路径（/accounts → /admins）
- 2026-01-20: [#10] 添加 Admin 实体 status 字段和 toggleStatus 接口
- 2026-01-20: [#9] 完成 Communities.vue、Accounts.vue、doctor/ResidentDetail.vue 真实 API 集成
- 2026-01-20: [#7] 完成 Docker 部署配置并成功启动
  - 前端：http://localhost:8082
  - 后端：http://localhost:8081
  - MySQL：localhost:3306
- 2026-01-20: [#6] 完成前后端联调（evidence: api.js, Login.vue, Residents.vue）
- 2026-01-20: 完成后端 API 开发（evidence: backend/src/main/java/com/health/）
- 2026-01-20: 完成数据库设计（evidence: backend/src/main/resources/schema.sql）
- 2026-01-20: 完善居民管理页面 - 添加统计卡片、年龄/性别筛选、分页、删除功能
- 2026-01-20: 完成体检/随访表单组件（evidence: src/components/*.vue）
- 2026-01-20: 完成分页组件（evidence: src/components/Pagination.vue）
- 2026-01-20: 完成前端所有页面开发（evidence: src/views/）
- 2026-01-20: 完成三端布局组件（evidence: src/layouts/）
- 2026-01-20: 完成路由配置和状态管理（evidence: src/router/, src/stores/）
- 2026-01-20: 完成设计规范文档（evidence: DESIGN_SPEC.md）
- 2026-01-20: 完成需求分析和 PRD 文档（evidence: PRD.md）

## Notes
- 2026-01-20: 图表区域预留占位，需接入 ECharts
- 2026-01-20: 表单组件已按 PRD 5.2-5.6 完整实现所有字段

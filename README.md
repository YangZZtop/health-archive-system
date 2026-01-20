# 社区居民健康档案管理系统

> 项目状态：前端开发完成  
> 更新时间：2026-01-20

## 项目概述

面向基层社区卫生服务机构的居民健康档案数字化管理平台，支持多级组织架构（区域-社区-小区-家庭）和精准人群健康服务。

## 技术栈

- 前端：Vue 3 + TailwindCSS + Pinia + Vue Router
- 后端：Java 17 + Spring Boot 3.2 + MyBatis-Plus + JWT
- 数据库：MySQL 8.0

## 系统角色

| 角色 | 端 | 说明 |
|------|-----|------|
| 区域管理员 | PC Web | 最高权限，管理组织架构和所有数据 |
| 社区医生 | PC Web | 执行权限，管理本社区居民档案 |
| 社区居民 | H5 移动端 | 查询权限，查看个人档案和通知 |

## 核心功能

- 多级组织架构管理（区域→社区→小区→家庭）
- 居民信息管理（家庭式登记）
- 健康档案管理（成人体检/儿童体检）
- 随访记录管理（高血压/糖尿病/精神障碍）
- 人群标记与筛选
- 统计分析（图表）
- 消息通知

## 开发进度

| 阶段 | 状态 | 输出物 |
|------|:----:|--------|
| 需求分析 | ✅ 已完成 | PRD.md |
| 设计规范 | ✅ 已完成 | DESIGN_SPEC.md |
| 前端开发 | ✅ 已完成 | Vue 3 项目 |
| 后端开发 | ✅ 已完成 | Java Spring Boot |
| 前后端联调 | ✅ 已完成 | API 对接 |
| Docker 部署 | ✅ 已完成 | docker-compose.yml |

## 前端页面清单

### 区域管理端 (PC)
| 页面 | 路径 | 状态 |
|------|------|:----:|
| 登录页 | /admin/login | ✅ |
| 居民管理 | /admin/residents | ✅ |
| 居民详情 | /admin/resident/:id | ✅ |
| 区域账号管理 | /admin/accounts | ✅ |
| 社区管理 | /admin/communities | ✅ |
| 图表分析 | /admin/analytics | ✅ |
| 消息通知 | /admin/notifications | ✅ |

### 社区医生端 (PC)
| 页面 | 路径 | 状态 |
|------|------|:----:|
| 登录页 | /doctor/login | ✅ |
| 居民管理 | /doctor/residents | ✅ |
| 居民详情 | /doctor/resident/:id | ✅ |
| 图表分析 | /doctor/analytics | ✅ |
| 消息通知 | /doctor/notifications | ✅ |

### 居民端 (H5)
| 页面 | 路径 | 状态 |
|------|------|:----:|
| 登录页 | /h5/login | ✅ |
| 首页 | /h5 | ✅ |
| 体检档案 | /h5/checkup | ✅ |
| 体检详情 | /h5/checkup/:id | ✅ |
| 随访记录 | /h5/followup | ✅ |
| 消息中心 | /h5/messages | ✅ |

## 设计策略

- PC端（区域管理端 + 社区医生端）：Shadcn 简约风
- H5端（居民端）：毛玻璃质感风
- 主色调：医疗蓝 #2563eb / #3b82f6
- 图标库：MingCute（本地）

## 文档索引

- [PRD.md](./PRD.md) - 产品需求文档
- [DESIGN_SPEC.md](./DESIGN_SPEC.md) - 设计规范文档
- [progress.md](./progress.md) - 开发进度记录

## 启动项目

### 前端
```bash
cd frontend
npm install
npm run dev
```

### 后端
```bash
# 1. 创建数据库
mysql -u root -p < backend/src/main/resources/schema.sql

# 2. 修改数据库配置
# 编辑 backend/src/main/resources/application.yml

# 3. 启动后端
cd backend
mvn spring-boot:run
```

## 后端 API 接口

| 模块 | 接口 | 方法 | 说明 |
|------|------|------|------|
| 认证 | /api/auth/admin/register | POST | 管理员注册 |
| | /api/auth/admin/login | POST | 管理员登录 |
| | /api/auth/doctor/login | POST | 医生登录 |
| | /api/auth/resident/login | POST | 居民登录 |
| 居民 | /api/residents | GET/POST | 列表/新增 |
| | /api/residents/{id} | GET/PUT/DELETE | 详情/编辑/删除 |
| | /api/residents/stats | GET | 统计数据 |
| 档案 | /api/checkups | GET/POST | 体检档案 |
| | /api/followups | GET/POST | 随访记录 |
| 组织 | /api/communities | CRUD | 社区管理 |
| | /api/admins | CRUD | 管理员账号 |
| 通知 | /api/notifications | GET/POST | 消息通知 |

## 下一步

系统开发已完成，可进行以下操作：

### 方式一：Docker 一键部署（推荐）

```bash
cd health-archive-system

# 构建并启动所有服务
docker-compose up -d --build

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

启动后访问：
- 前端：http://localhost:8082
- 后端 API：http://localhost:8081
- MySQL：localhost:3306

### 方式二：本地开发

**启动后端**
```bash
cd backend
# 先执行 schema.sql 创建数据库
mvn spring-boot:run
```

**启动前端**
```bash
cd frontend
npm run dev
```

### 测试流程
1. 访问 http://localhost:8082/admin/login 注册管理员
2. 创建社区、小区、医生账号
3. 登记居民信息
4. 添加体检/随访记录

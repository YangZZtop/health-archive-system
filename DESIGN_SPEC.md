# 社区居民健康档案管理系统 - 设计规范文档

> 版本：v1.0  
> 更新日期：2026-01-20  
> 设计策略：PC端 Shadcn 简约风 + H5端毛玻璃质感风

---

## 1. 设计概述

### 1.1 设计理念

| 端 | 风格 | 理念 |
|---|------|------|
| 区域管理端 (PC) | Shadcn 简约风 | 专业、高效、功能优先 |
| 社区医生端 (PC) | Shadcn 简约风 | 专业、高效、功能优先 |
| 居民端 (H5) | 毛玻璃质感风 | 明亮、清新、友好易用 |

### 1.2 设计原则

- 信息层次清晰，重要信息突出
- 操作路径简短，减少用户认知负担
- 视觉反馈及时，状态变化明确
- 适配不同设备，保证一致体验

---

## 2. PC端设计规范（Shadcn 风格）

适用于：区域管理端、社区医生端

### 2.1 配色方案

```css
:root {
  /* 亮色主题 */
  --background: #ffffff;
  --foreground: #0f172a;
  --card: #ffffff;
  --card-foreground: #0f172a;
  
  /* 主色 - 医疗蓝 */
  --primary: #2563eb;
  --primary-foreground: #ffffff;
  --primary-hover: #1d4ed8;
  
  /* 次要色 */
  --secondary: #f1f5f9;
  --secondary-foreground: #475569;
  
  /* 弱化色 */
  --muted: #f8fafc;
  --muted-foreground: #64748b;
  
  /* 边框 */
  --border: #e2e8f0;
  --input: #e2e8f0;
  
  /* 状态色 */
  --success: #22c55e;
  --warning: #f59e0b;
  --destructive: #ef4444;
  --info: #3b82f6;
  
  /* 圆角 */
  --radius: 6px;
  --radius-lg: 8px;
}
```

### 2.2 布局规范

```
┌─────────────────────────────────────────────────────────────────┐
│  Header: 系统名称 | 搜索框 | 通知 | 用户头像 | 区域/社区名称    │
├──────────┬──────────────────────────────────────────────────────┤
│          │  面包屑导航                                          │
│ Sidebar  ├──────────────────────────────────────────────────────┤
│ 200px    │  页面标题                              [操作按钮组]   │
│          ├──────────────────────────────────────────────────────┤
│ 导航菜单  │                                                      │
│          │  筛选区域                                             │
│          │  ┌────────────────────────────────────────────────┐  │
│          │  │ 统计数字卡片组                                  │  │
│          │  └────────────────────────────────────────────────┘  │
│          │  ┌────────────────────────────────────────────────┐  │
│          │  │ 数据表格                                        │  │
│          │  │                                                 │  │
│          │  │                                                 │  │
│          │  └────────────────────────────────────────────────┘  │
│          │  分页组件                                             │
└──────────┴──────────────────────────────────────────────────────┘
```

**尺寸规范**
| 元素 | 尺寸 |
|------|------|
| 侧边栏宽度 | 200px |
| 顶部导航高度 | 56px |
| 页面内边距 | 24px |
| 卡片内边距 | 16px - 24px |
| 元素间距 | 16px |
| 紧凑间距 | 8px |

### 2.3 组件规范

#### 侧边栏导航
```css
.sidebar {
  width: 200px;
  background: var(--background);
  border-right: 1px solid var(--border);
  padding: 16px 12px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: var(--radius);
  color: var(--muted-foreground);
  transition: all 0.2s;
}

.nav-item:hover {
  background: var(--secondary);
  color: var(--foreground);
}

.nav-item.active {
  background: var(--primary);
  color: var(--primary-foreground);
}
```

#### 按钮
```css
/* 主要按钮 */
.btn-primary {
  background: var(--primary);
  color: var(--primary-foreground);
  padding: 8px 16px;
  border-radius: var(--radius);
  font-size: 14px;
  font-weight: 500;
}

.btn-primary:hover {
  background: var(--primary-hover);
}

/* 次要按钮 */
.btn-secondary {
  background: var(--secondary);
  color: var(--secondary-foreground);
  border: 1px solid var(--border);
}

/* 危险按钮 */
.btn-destructive {
  background: var(--destructive);
  color: white;
}

/* 幽灵按钮 */
.btn-ghost {
  background: transparent;
  color: var(--foreground);
}

.btn-ghost:hover {
  background: var(--secondary);
}
```

#### 表格
```css
.table {
  width: 100%;
  border-collapse: collapse;
}

.table th {
  background: var(--muted);
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  font-size: 14px;
  color: var(--foreground);
  border-bottom: 1px solid var(--border);
}

.table td {
  padding: 12px 16px;
  font-size: 14px;
  color: var(--foreground);
  border-bottom: 1px solid var(--border);
}

.table tr:hover {
  background: var(--muted);
}
```

#### 卡片
```css
.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 24px;
}

.card-header {
  margin-bottom: 16px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--foreground);
}

.card-description {
  font-size: 14px;
  color: var(--muted-foreground);
  margin-top: 4px;
}
```

#### 统计卡片
```css
.stat-card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--foreground);
}

.stat-label {
  font-size: 14px;
  color: var(--muted-foreground);
}
```

#### 表单输入
```css
.input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid var(--input);
  border-radius: var(--radius);
  font-size: 14px;
  background: var(--background);
  transition: border-color 0.2s;
}

.input:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.1);
}

.input::placeholder {
  color: var(--muted-foreground);
}

.label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--foreground);
  margin-bottom: 6px;
}

.label .required {
  color: var(--destructive);
}
```

#### 下拉选择
```css
.select {
  padding: 8px 32px 8px 12px;
  border: 1px solid var(--input);
  border-radius: var(--radius);
  font-size: 14px;
  background: var(--background) url('chevron-down.svg') no-repeat right 12px center;
  background-size: 16px;
  appearance: none;
}
```

#### 标签/徽章
```css
.badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 500;
}

.badge-primary {
  background: rgba(37, 99, 235, 0.1);
  color: var(--primary);
}

.badge-success {
  background: rgba(34, 197, 94, 0.1);
  color: var(--success);
}

.badge-warning {
  background: rgba(245, 158, 11, 0.1);
  color: var(--warning);
}

.badge-destructive {
  background: rgba(239, 68, 68, 0.1);
  color: var(--destructive);
}
```

### 2.4 字体规范

```css
/* 字体族 */
font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;

/* 字号 */
--text-xs: 12px;    /* 辅助文字、标签 */
--text-sm: 14px;    /* 正文、表格 */
--text-base: 16px;  /* 小标题 */
--text-lg: 18px;    /* 卡片标题 */
--text-xl: 20px;    /* 页面标题 */
--text-2xl: 24px;   /* 大标题 */

/* 字重 */
--font-normal: 400;
--font-medium: 500;
--font-semibold: 600;
--font-bold: 700;
```

### 2.5 图标规范

使用 MingCute 图标库（本地）或 Lucide Icons

| 场景 | 尺寸 | 说明 |
|------|------|------|
| 导航菜单 | 20px | 侧边栏图标 |
| 按钮内 | 16px | 按钮前置图标 |
| 表格操作 | 16px | 查看/编辑/删除 |
| 统计卡片 | 24px | 装饰图标 |

---

## 3. H5端设计规范（毛玻璃风格）

适用于：居民端移动页面

### 3.1 配色方案

```css
:root {
  /* 明亮背景 */
  --bg-primary: #ffffff;
  --bg-secondary: #f8fafc;
  --bg-tertiary: #f1f5f9;
  --bg-glass: rgba(255, 255, 255, 0.7);
  
  /* 主色调 - 医疗蓝 */
  --primary: #3b82f6;
  --primary-light: #60a5fa;
  --primary-dark: #2563eb;
  
  /* 辅助色 */
  --secondary: #64748b;
  --accent: #8b5cf6;
  
  /* 文字色 */
  --text-primary: #0f172a;
  --text-secondary: #475569;
  --text-muted: #94a3b8;
  
  /* 边框 */
  --border: rgba(0, 0, 0, 0.08);
  --border-light: rgba(255, 255, 255, 0.5);
  
  /* 状态色 */
  --success: #22c55e;
  --warning: #f59e0b;
  --error: #ef4444;
}
```

### 3.2 毛玻璃效果

```css
/* 标准毛玻璃卡片 */
.glass-card {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

/* 深度毛玻璃 */
.glass-card-deep {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(40px);
  -webkit-backdrop-filter: blur(40px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
}

/* 轻量毛玻璃 */
.glass-card-light {
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 12px;
}
```

### 3.3 页面布局

```
┌─────────────────────────────┐
│  状态栏 (系统)               │
├─────────────────────────────┤
│  导航栏: 返回 | 标题 | 操作   │  44px
├─────────────────────────────┤
│                             │
│  内容区域                    │
│  (可滚动)                    │
│                             │
│                             │
├─────────────────────────────┤
│  底部导航 (可选)             │  50px
└─────────────────────────────┘
```

**尺寸规范**
| 元素 | 尺寸 |
|------|------|
| 导航栏高度 | 44px |
| 底部导航高度 | 50px + 安全区 |
| 页面内边距 | 16px |
| 卡片内边距 | 16px |
| 卡片间距 | 12px |
| 圆角-大 | 16px |
| 圆角-中 | 12px |
| 圆角-小 | 8px |

### 3.4 组件规范

#### 导航栏
```css
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 44px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  z-index: 100;
}

.navbar-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}
```

#### 卡片列表
```css
.card-list {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.list-card {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.list-card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.list-card-desc {
  font-size: 14px;
  color: var(--text-secondary);
}

.list-card-meta {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 12px;
}
```

#### 按钮
```css
/* 主要按钮 */
.btn-primary {
  background: var(--primary);
  color: white;
  padding: 12px 24px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  text-align: center;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.3);
}

.btn-primary:active {
  transform: scale(0.98);
  opacity: 0.9;
}

/* 次要按钮 */
.btn-secondary {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(12px);
  color: var(--text-primary);
  border: 1px solid var(--border);
  padding: 12px 24px;
  border-radius: 12px;
}

/* 文字按钮 */
.btn-text {
  background: transparent;
  color: var(--primary);
  padding: 8px 16px;
  font-size: 14px;
}
```

#### 输入框
```css
.input {
  width: 100%;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(12px);
  border: 1px solid var(--border);
  border-radius: 12px;
  font-size: 16px;
  color: var(--text-primary);
  transition: all 0.2s;
}

.input:focus {
  background: rgba(255, 255, 255, 0.9);
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.input::placeholder {
  color: var(--text-muted);
}
```

#### 消息卡片
```css
.message-card {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.message-card.unread {
  border-left: 3px solid var(--primary);
}

.message-type {
  display: inline-block;
  padding: 2px 8px;
  background: rgba(59, 130, 246, 0.1);
  color: var(--primary);
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 8px;
}

.message-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.message-content {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.5;
}

.message-time {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 12px;
}
```

### 3.5 字体规范

```css
/* 字体族 */
font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', sans-serif;

/* 字号 */
--text-xs: 12px;    /* 辅助文字 */
--text-sm: 14px;    /* 次要文字 */
--text-base: 16px;  /* 正文 */
--text-lg: 17px;    /* 导航标题 */
--text-xl: 20px;    /* 页面标题 */
--text-2xl: 24px;   /* 大标题 */
```

---

## 4. 页面详细设计

### 4.1 PC端 - 区域管理端/社区医生端

#### 4.1.1 登录页

```
┌─────────────────────────────────────────────────────────────────┐
│                                                                 │
│                    ┌─────────────────────┐                      │
│                    │   🏥 系统 Logo       │                      │
│                    │                     │                      │
│                    │ 社区居民健康档案管理系统│                      │
│                    │                     │                      │
│                    │ ┌─────────────────┐ │                      │
│                    │ │ 手机号           │ │                      │
│                    │ └─────────────────┘ │                      │
│                    │ ┌─────────────────┐ │                      │
│                    │ │ 密码             │ │                      │
│                    │ └─────────────────┘ │                      │
│                    │                     │                      │
│                    │ [      登 录      ] │                      │
│                    │                     │                      │
│                    │ 还没有账号？立即注册  │  ← 仅区域管理端       │
│                    └─────────────────────┘                      │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

#### 4.1.2 首页（居民列表）

```
┌─────────────────────────────────────────────────────────────────────────┐
│ 🏥 健康档案系统    [🔍 搜索...]              🔔  👤 张医生  西桃园社区 ▼ │
├──────────┬──────────────────────────────────────────────────────────────┤
│          │ 首页 > 居民管理                                              │
│ 📊 首页   ├──────────────────────────────────────────────────────────────┤
│          │ 居民管理                                    [+ 添加] [导入]   │
│ 👥 居民   ├──────────────────────────────────────────────────────────────┤
│   管理   │ 筛选条件                                                      │
│          │ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐       │
│ 📈 图表   │ │姓名    │ │性别 ▼  │ │家庭编号│ │疾病 ▼  │ │人群 ▼  │       │
│   分析   │ └────────┘ └────────┘ └────────┘ └────────┘ └────────┘       │
│          │ ┌────────┐ ┌────────┐ ┌──────────────────┐                   │
│ 📧 消息   │ │社区 ▼  │ │小区 ▼  │ │出生日期范围      │  [搜索] [重置]   │
│   通知   │ └────────┘ └────────┘ └──────────────────┘                   │
│          ├──────────────────────────────────────────────────────────────┤
│ ─────── │ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐                 │
│ 👤 区域  │ │总人数 │ │高血压│ │糖尿病│ │ 儿童 │ │精神障碍│                │
│   账号  │ │ 200  │ │  80  │ │  30  │ │  40  │ │   2   │                │
│          │ └──────┘ └──────┘ └──────┘ └──────┘ └──────┘                 │
│ 🏥 社区  ├──────────────────────────────────────────────────────────────┤
│   管理  │ ┌────┬────────┬────┬────┬────┬────────┬────────┬──────┬─────┐│
│          │ │ ID │家庭编号│姓名│性别│年龄│身份证号│电话号码│社区  │操作 ││
│          │ ├────┼────────┼────┼────┼────┼────────┼────────┼──────┼─────┤│
│          │ │ 1  │ x001   │张三│ 女 │ 65 │ 1101** │ 177*** │西桃园│👁✏️🗑││
│          │ │ 2  │ x001   │李四│ 男 │ 30 │ 1101** │ 138*** │西桃园│👁✏️🗑││
│          │ │ 3  │ y001   │王五│ 男 │ 45 │ 1101** │ 139*** │西桃园│👁✏️🗑││
│          │ └────┴────────┴────┴────┴────┴────────┴────────┴──────┴─────┘│
│          │                              [10条/页 ▼]  < 1 2 3 ... 10 >   │
└──────────┴──────────────────────────────────────────────────────────────┘
```

#### 4.1.3 居民详情页

```
┌─────────────────────────────────────────────────────────────────────────┐
│ 🏥 健康档案系统    [🔍 搜索...]              🔔  👤 张医生  西桃园社区 ▼ │
├──────────┬──────────────────────────────────────────────────────────────┤
│          │ 首页 > 居民管理 > 居民详情                                    │
│ 侧边栏   ├──────────────────────────────────────────────────────────────┤
│          │ 居民详情                                        [返回列表]   │
│          ├─────────────────────────────┬────────────────────────────────┤
│          │ 基本信息                     │ 档案管理                       │
│          │ ┌─────────────────────────┐ │ ┌────────────────────────────┐ │
│          │ │ ID: 1                   │ │ │ [+ 添加成人健康档案]        │ │
│          │ │ 家庭编号: x001          │ │ │ [+ 添加儿童健康档案]        │ │
│          │ │ 姓名: 张三              │ │ └────────────────────────────┘ │
│          │ │ 性别: 女                │ │                                │
│          │ │ 年龄: 65岁              │ │ ── 体检档案 ──                 │
│          │ │ 电话: 177****7655       │ │ ┌────────────────────────────┐ │
│          │ │ 身份证: 1101********56  │ │ │ 📋 2025-12-05 成人体检      │ │
│          │ │ 所属社区: 西桃园社区     │ │ │    责任医生: 李晓梅         │ │
│          │ │ 家庭住址: 桃园小区20栋   │ │ │    [查看] [编辑] [打印]     │ │
│          │ │                         │ │ └────────────────────────────┘ │
│          │ │ 疾病类型: 高血压         │ │                                │
│          │ │ 所属人群: -             │ │ ── 添加随访记录 ──             │
│          │ │                         │ │ [高血压随访] [糖尿病随访]      │
│          │ │ [编辑基本信息]          │ │ [精神障碍随访] ← 条件显示      │
│          │ └─────────────────────────┘ │                                │
│          │                             │ ── 随访记录 ──                 │
│          │                             │ ┌────────────────────────────┐ │
│          │                             │ │ 📋 2025-12-10 高血压随访    │ │
│          │                             │ │    责任医生: 李晓梅         │ │
│          │                             │ │    [查看] [编辑] [打印]     │ │
│          │                             │ └────────────────────────────┘ │
└──────────┴─────────────────────────────┴────────────────────────────────┘
```

#### 4.1.4 表单弹窗（Modal）

```
┌─────────────────────────────────────────────────────────────────┐
│ 添加成人健康档案                                           [×] │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  基本信息                                                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │ 姓名: 张三   │  │ 年龄: 65    │  │ 家庭编号    │             │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
│  ┌─────────────┐  ┌─────────────────────────────┐              │
│  │ 体检日期 📅  │  │ 责任医生 *                  │              │
│  └─────────────┘  └─────────────────────────────┘              │
│                                                                 │
│  症状（多选）                                                   │
│  ☐ 无症状  ☐ 头晕  ☐ 头疼  ☐ 心悸  ☐ 恶心                     │
│  ☐ 呼吸困难  ☐ 多饮  ☐ 多尿  ☐ 体重下降  ☐ 其他               │
│  ┌─────────────────────────────────────────────┐               │
│  │ 其他症状描述                                 │               │
│  └─────────────────────────────────────────────┘               │
│                                                                 │
│  体格测量                                                       │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│  │身高(cm)* │  │体重(kg)* │  │收缩压*   │  │舒张压*   │       │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘       │
│  ┌──────────────────┐                                          │
│  │ 空腹血糖(mmol/L) │                                          │
│  └──────────────────┘                                          │
│                                                                 │
│  ... 更多字段 ...                                               │
│                                                                 │
│  医生指导                                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
├─────────────────────────────────────────────────────────────────┤
│                              [取消]  [保存]                     │
└─────────────────────────────────────────────────────────────────┘
```

### 4.2 H5端 - 居民端

#### 4.2.1 登录页

```
┌─────────────────────────────┐
│         状态栏              │
├─────────────────────────────┤
│                             │
│                             │
│         🏥                  │
│    社区健康档案             │
│                             │
│  ┌───────────────────────┐  │
│  │                       │  │  ← 毛玻璃卡片
│  │  请输入身份证号登录    │  │
│  │                       │  │
│  │  ┌─────────────────┐  │  │
│  │  │ 身份证号         │  │  │
│  │  └─────────────────┘  │  │
│  │                       │  │
│  │  [      登 录      ]  │  │
│  │                       │  │
│  │  如未登记，请联系     │  │
│  │  社区医生             │  │
│  │                       │  │
│  └───────────────────────┘  │
│                             │
│                             │
└─────────────────────────────┘
```

#### 4.2.2 首页

```
┌─────────────────────────────┐
│         状态栏              │
├─────────────────────────────┤
│  我的健康档案        🔔 3   │  ← 导航栏（毛玻璃）
├─────────────────────────────┤
│                             │
│  ┌───────────────────────┐  │
│  │  👤 张三              │  │  ← 个人信息卡片
│  │  女 · 65岁            │  │
│  │  西桃园社区 桃园小区   │  │
│  │                       │  │
│  │  疾病标签             │  │
│  │  [高血压]             │  │
│  └───────────────────────┘  │
│                             │
│  ┌───────────────────────┐  │
│  │  快捷入口              │  │
│  │  ┌─────┐ ┌─────┐      │  │
│  │  │ 📋  │ │ 📝  │      │  │
│  │  │体检 │ │随访 │      │  │
│  │  │档案 │ │记录 │      │  │
│  │  └─────┘ └─────┘      │  │
│  │  ┌─────┐ ┌─────┐      │  │
│  │  │ 📥  │ │ 📧  │      │  │
│  │  │档案 │ │消息 │      │  │
│  │  │下载 │ │中心 │      │  │
│  │  └─────┘ └─────┘      │  │
│  └───────────────────────┘  │
│                             │
│  ┌───────────────────────┐  │
│  │  最新通知              │  │
│  │  ─────────────────────│  │
│  │  📢 体检通知           │  │
│  │  2026年度体检将于...   │  │
│  │  01-15 09:30          │  │
│  └───────────────────────┘  │
│                             │
└─────────────────────────────┘
```

#### 4.2.3 体检档案列表

```
┌─────────────────────────────┐
│         状态栏              │
├─────────────────────────────┤
│  ←  体检档案                │
├─────────────────────────────┤
│                             │
│  ┌───────────────────────┐  │
│  │  📋 2025年度体检       │  │
│  │  ─────────────────────│  │
│  │  体检日期: 2025-12-05  │  │
│  │  责任医生: 李晓梅      │  │
│  │                       │  │
│  │  血压: 137/80 mmHg    │  │
│  │  血糖: 5.2 mmol/L     │  │
│  │                       │  │
│  │  [查看详情 →]         │  │
│  └───────────────────────┘  │
│                             │
│  ┌───────────────────────┐  │
│  │  📋 2024年度体检       │  │
│  │  ─────────────────────│  │
│  │  体检日期: 2024-11-20  │  │
│  │  责任医生: 王建国      │  │
│  │                       │  │
│  │  血压: 142/85 mmHg    │  │
│  │  血糖: 5.5 mmol/L     │  │
│  │                       │  │
│  │  [查看详情 →]         │  │
│  └───────────────────────┘  │
│                             │
└─────────────────────────────┘
```

#### 4.2.4 消息中心

```
┌─────────────────────────────┐
│         状态栏              │
├─────────────────────────────┤
│  ←  消息中心                │
├─────────────────────────────┤
│                             │
│  ┌───────────────────────┐  │
│  │▎ [体检通知]            │  │  ← 未读消息左侧蓝条
│  │  2026年度体检安排       │  │
│  │  ─────────────────────│  │
│  │  各位居民，2026年度    │  │
│  │  免费体检将于1月20日   │  │
│  │  开始...               │  │
│  │                       │  │
│  │  01-15 09:30          │  │
│  └───────────────────────┘  │
│                             │
│  ┌───────────────────────┐  │
│  │  [健康提醒]            │  │  ← 已读消息
│  │  高血压患者注意事项     │  │
│  │  ─────────────────────│  │
│  │  冬季气温变化大，高血  │  │
│  │  压患者需注意...       │  │
│  │                       │  │
│  │  01-10 14:20          │  │
│  └───────────────────────┘  │
│                             │
│  ┌───────────────────────┐  │
│  │  [健康知识]            │  │
│  │  冬季养生小贴士        │  │
│  │  ─────────────────────│  │
│  │  冬季是心脑血管疾病    │  │
│  │  高发季节...           │  │
│  │                       │  │
│  │  01-05 10:00          │  │
│  └───────────────────────┘  │
│                             │
└─────────────────────────────┘
```

---

## 5. 交互规范

### 5.1 PC端交互

| 交互场景 | 反馈方式 |
|----------|----------|
| 按钮悬停 | 背景色变深/变浅 |
| 按钮点击 | 轻微下沉效果 |
| 表格行悬停 | 背景高亮 |
| 加载中 | Spinner + "加载中..." |
| 操作成功 | Toast 提示（绿色，3秒消失） |
| 操作失败 | Toast 提示（红色，需手动关闭） |
| 删除确认 | Modal 二次确认 |
| 表单验证 | 输入框下方红色错误提示 |

### 5.2 H5端交互

| 交互场景 | 反馈方式 |
|----------|----------|
| 按钮点击 | scale(0.98) + opacity 变化 |
| 卡片点击 | 轻微缩放 + 阴影加深 |
| 下拉刷新 | 顶部 loading 动画 |
| 加载更多 | 底部 loading + "加载中..." |
| 操作成功 | 轻量 Toast（底部居中） |
| 页面切换 | 左右滑动过渡 |

### 5.3 动效规范

```css
/* PC端 - 简洁过渡 */
.transition-default {
  transition: all 0.2s ease;
}

/* H5端 - 柔和过渡 */
.transition-smooth {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 弹窗进入 */
.modal-enter {
  animation: fadeIn 0.2s ease, slideUp 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { transform: translateY(20px); }
  to { transform: translateY(0); }
}
```

---

## 6. 图标使用

### 6.1 推荐图标

使用 MingCute 图标库（本地 `MingCute-main/svg/`）

| 场景 | 图标名称 | 路径 |
|------|----------|------|
| 首页 | home_4_line | system/ |
| 用户/居民 | user_3_line | user/ |
| 添加 | add_line | system/ |
| 编辑 | edit_line | editor/ |
| 删除 | delete_2_line | system/ |
| 查看 | eye_line | system/ |
| 搜索 | search_line | system/ |
| 筛选 | filter_line | business/ |
| 通知 | notification_line | contact/ |
| 图表 | chart_pie_line | business/ |
| 设置 | settings_3_line | system/ |
| 返回 | arrow_left_line | arrow/ |
| 日历 | calendar_line | business/ |
| 打印 | print_line | device/ |
| 下载 | download_2_line | system/ |

---

## 7. 响应式适配

### 7.1 PC端断点

| 断点 | 宽度 | 说明 |
|------|------|------|
| sm | ≥640px | 小屏笔记本 |
| md | ≥768px | 平板横屏 |
| lg | ≥1024px | 标准笔记本 |
| xl | ≥1280px | 大屏显示器 |
| 2xl | ≥1536px | 超大屏 |

### 7.2 H5端适配

- 设计稿宽度：375px（iPhone 标准）
- 使用 rem 或 vw 单位
- 安全区域适配（底部 Home 指示器）

---

## 8. 设计检查清单

### PC端
- [ ] 侧边栏导航层次清晰
- [ ] 表格列宽合理，内容不溢出
- [ ] 表单标签与输入框对齐
- [ ] 按钮状态完整（默认/悬停/禁用）
- [ ] 弹窗居中，遮罩层半透明
- [ ] 分页组件位置正确

### H5端
- [ ] 毛玻璃效果正确应用
- [ ] 卡片圆角统一（16px）
- [ ] 点击区域足够大（≥44px）
- [ ] 文字大小适合移动端阅读
- [ ] 安全区域正确处理
- [ ] 页面滚动流畅

---

> 文档状态：已完成  
> 确认后输入 `/开发` 进入开发阶段

-- 社区居民健康档案管理系统 - 数据库初始化脚本
-- 数据库: health_archive

CREATE DATABASE IF NOT EXISTS health_archive DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE health_archive;

-- 1. 区域表
CREATE TABLE IF NOT EXISTS region (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '区域名称',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '区域表';

-- 2. 区域管理员表
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    region_id BIGINT NOT NULL COMMENT '所属区域ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号（登录账号）',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态：active/disabled',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (region_id) REFERENCES region(id)
) COMMENT '区域管理员表';

-- 3. 社区表
CREATE TABLE IF NOT EXISTS community (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    region_id BIGINT NOT NULL COMMENT '所属区域ID',
    name VARCHAR(100) NOT NULL COMMENT '社区名称',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (region_id) REFERENCES region(id)
) COMMENT '社区表';

-- 4. 小区表
CREATE TABLE IF NOT EXISTS district (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    community_id BIGINT NOT NULL COMMENT '所属社区ID',
    name VARCHAR(100) NOT NULL COMMENT '小区名称',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (community_id) REFERENCES community(id)
) COMMENT '小区表';

-- 5. 医生表
CREATE TABLE IF NOT EXISTS doctor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    community_id BIGINT NOT NULL COMMENT '所属社区ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号（登录账号）',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    district_ids VARCHAR(500) COMMENT '管辖小区ID列表，逗号分隔',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (community_id) REFERENCES community(id)
) COMMENT '医生表';

-- 6. 家庭表
CREATE TABLE IF NOT EXISTS family (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_code VARCHAR(20) NOT NULL UNIQUE COMMENT '家庭编号',
    district_id BIGINT NOT NULL COMMENT '所属小区ID',
    address VARCHAR(200) COMMENT '详细地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (district_id) REFERENCES district(id)
) COMMENT '家庭表';

-- 7. 居民表
CREATE TABLE IF NOT EXISTS resident (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id BIGINT NOT NULL COMMENT '所属家庭ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender CHAR(1) NOT NULL COMMENT '性别：M/F',
    birth_date DATE NOT NULL COMMENT '出生日期',
    id_card VARCHAR(18) NOT NULL UNIQUE COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    is_householder TINYINT DEFAULT 0 COMMENT '是否户主：0否 1是',
    disease_tags VARCHAR(100) COMMENT '疾病标签：hypertension,diabetes',
    population_tag VARCHAR(20) COMMENT '人群标签：child,mental_disorder',
    register_doctor VARCHAR(50) COMMENT '登记医生',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (family_id) REFERENCES family(id)
) COMMENT '居民表';

-- 8. 体检档案表
CREATE TABLE IF NOT EXISTS checkup_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    resident_id BIGINT NOT NULL COMMENT '居民ID',
    type VARCHAR(20) NOT NULL COMMENT '类型：adult/child',
    checkup_date DATE NOT NULL COMMENT '体检日期',
    doctor_name VARCHAR(50) NOT NULL COMMENT '责任医生',
    data JSON COMMENT '体检数据（JSON格式）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (resident_id) REFERENCES resident(id)
) COMMENT '体检档案表';

-- 9. 随访记录表
CREATE TABLE IF NOT EXISTS followup_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    resident_id BIGINT NOT NULL COMMENT '居民ID',
    type VARCHAR(20) NOT NULL COMMENT '类型：hypertension/diabetes/mental_disorder',
    followup_date DATE NOT NULL COMMENT '随访日期',
    doctor_name VARCHAR(50) NOT NULL COMMENT '责任医生',
    doctor_signature VARCHAR(50) COMMENT '医生签字',
    next_followup_date DATE COMMENT '下次随访日期',
    data JSON COMMENT '随访数据（JSON格式）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (resident_id) REFERENCES resident(id)
) COMMENT '随访记录表';

-- 10. 通知消息表
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_type VARCHAR(20) NOT NULL COMMENT '发送者类型：admin/doctor',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    target_type VARCHAR(20) NOT NULL COMMENT '目标类型：all/community/population',
    target_value VARCHAR(100) COMMENT '目标值',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    notify_type VARCHAR(50) COMMENT '通知类型',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '通知消息表';

-- 11. 通知已读记录表
CREATE TABLE IF NOT EXISTS notification_read (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    notification_id BIGINT NOT NULL,
    resident_id BIGINT NOT NULL,
    read_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (notification_id) REFERENCES notification(id),
    FOREIGN KEY (resident_id) REFERENCES resident(id)
) COMMENT '通知已读记录表';

-- 索引
CREATE INDEX idx_resident_family ON resident(family_id);
CREATE INDEX idx_resident_id_card ON resident(id_card);
CREATE INDEX idx_checkup_resident ON checkup_record(resident_id);
CREATE INDEX idx_followup_resident ON followup_record(resident_id);
CREATE INDEX idx_family_district ON family(district_id);
CREATE INDEX idx_district_community ON district(community_id);
CREATE INDEX idx_community_region ON community(region_id);

-- ========== 初始化测试数据 ==========

-- 1. 创建测试区域
INSERT INTO region (id, name) VALUES (1, '测试区域');

-- 2. 创建测试管理员（密码: admin123，BCrypt加密）
INSERT INTO admin (id, region_id, name, phone, password) VALUES 
(1, 1, '系统管理员', '13800000000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH');

-- 3. 创建测试社区
INSERT INTO community (id, region_id, name) VALUES 
(1, 1, '阳光社区'),
(2, 1, '和谐社区');

-- 4. 创建测试小区
INSERT INTO district (id, community_id, name) VALUES 
(1, 1, '阳光花园'),
(2, 1, '翠苑小区'),
(3, 2, '和谐家园');

-- 5. 创建测试医生（密码: doctor123，BCrypt加密）
INSERT INTO doctor (id, community_id, name, phone, password, district_ids) VALUES 
(1, 1, '张医生', '13900000001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKt6Z5EH', '1,2');

-- 6. 创建测试家庭
INSERT INTO family (id, family_code, district_id, address) VALUES 
(1, 'F202401001', 1, '阳光花园1栋101室');

-- 7. 创建测试居民（身份证号用于H5登录）
INSERT INTO resident (id, family_id, name, gender, birth_date, id_card, phone, is_householder, register_doctor) VALUES 
(1, 1, '王大明', 'M', '1980-05-15', '330102198005150011', '13800001111', 1, '张医生'),
(2, 1, '李小红', 'F', '1982-08-20', '330102198208200022', '13800002222', 0, '张医生');

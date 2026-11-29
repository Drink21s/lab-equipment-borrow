-- =============================================================
-- 实验室设备借用管理系统 数据库初始化脚本
-- 数据库：lab_borrow  字符集：utf8mb4
-- 说明：启动时由 Spring 自动执行，可一键重建（对应验收标准）
-- =============================================================

CREATE DATABASE IF NOT EXISTS lab_borrow DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lab_borrow;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS borrow_apply_item;
DROP TABLE IF EXISTS borrow_apply;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS equipment_category;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- -------------------------------------------------------------
-- 1. 用户表
-- -------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号（学号或工号）',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    role        VARCHAR(20)  NOT NULL COMMENT '角色：STUDENT/ADMIN/SUPER_ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用 0 禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- -------------------------------------------------------------
-- 2. 设备分类表
-- -------------------------------------------------------------
CREATE TABLE equipment_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类 ID',
    name        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    remark      VARCHAR(200) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '设备分类表';

-- -------------------------------------------------------------
-- 3. 设备表
-- -------------------------------------------------------------
CREATE TABLE equipment (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '设备 ID',
    code         VARCHAR(50)   NOT NULL COMMENT '设备编号',
    name         VARCHAR(100)  NOT NULL COMMENT '设备名称',
    category_id  BIGINT        NOT NULL COMMENT '分类 ID',
    model        VARCHAR(100)  DEFAULT NULL COMMENT '规格型号',
    location     VARCHAR(100)  DEFAULT NULL COMMENT '存放位置',
    status       TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0 在库 1 借出 2 维修 3 报废',
    remark       VARCHAR(200)  DEFAULT NULL COMMENT '备注',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_category (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '设备表';

-- -------------------------------------------------------------
-- 4. 借用申请表
-- -------------------------------------------------------------
CREATE TABLE borrow_apply (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '申请 ID',
    apply_no     VARCHAR(32)  NOT NULL COMMENT '申请单号：BX+日期+4 位序号',
    user_id      BIGINT       NOT NULL COMMENT '申请人（学生）ID',
    reason       VARCHAR(200) NOT NULL COMMENT '借用事由',
    start_date   DATE         NOT NULL COMMENT '借用开始日期',
    end_date     DATE         NOT NULL COMMENT '约定归还日期',
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0 待审批 1 已通过 2 已驳回 3 借用中 4 已归还',
    audit_user   BIGINT       DEFAULT NULL COMMENT '审批人（管理员）ID',
    audit_time   DATETIME     DEFAULT NULL COMMENT '审批时间',
    audit_remark VARCHAR(200) DEFAULT NULL COMMENT '审批意见（驳回时必填）',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_apply_no (apply_no),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '借用申请表';

-- -------------------------------------------------------------
-- 5. 借用明细表（拆解申请与设备的 m:n）
-- -------------------------------------------------------------
CREATE TABLE borrow_apply_item (
    id            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '明细 ID',
    apply_id      BIGINT   NOT NULL COMMENT '申请 ID',
    equipment_id  BIGINT   NOT NULL COMMENT '设备 ID',
    return_time   DATETIME DEFAULT NULL COMMENT '实际归还时间',
    PRIMARY KEY (id),
    KEY idx_apply (apply_id),
    KEY idx_equipment (equipment_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '借用明细表';

-- -------------------------------------------------------------
-- 6. 公告表
-- -------------------------------------------------------------
CREATE TABLE notice (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告 ID',
    title       VARCHAR(100) NOT NULL COMMENT '标题',
    content     TEXT         NOT NULL COMMENT '内容',
    publisher   VARCHAR(50)  DEFAULT NULL COMMENT '发布人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '公告表';

-- -------------------------------------------------------------
-- 7. 操作日志表
-- -------------------------------------------------------------
CREATE TABLE sys_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志 ID',
    user_id     BIGINT       DEFAULT NULL COMMENT '操作用户 ID',
    username    VARCHAR(50)  DEFAULT NULL COMMENT '操作账号',
    module      VARCHAR(50)  DEFAULT NULL COMMENT '操作模块',
    action      VARCHAR(100) DEFAULT NULL COMMENT '操作动作',
    detail      VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

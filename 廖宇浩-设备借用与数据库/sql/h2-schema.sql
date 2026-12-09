-- =============================================================
-- H2 演示环境建表脚本（MySQL 兼容模式）
-- 与 sql/schema.sql 结构一致，仅去掉 MySQL 专有语法，便于免安装启动
-- =============================================================
DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS borrow_apply_item;
DROP TABLE IF EXISTS borrow_apply;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS equipment_category;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(100) NOT NULL,
    real_name   VARCHAR(50),
    phone       VARCHAR(20),
    email       VARCHAR(100),
    role        VARCHAR(20)  NOT NULL,
    status      TINYINT      NOT NULL DEFAULT 1,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT uk_username UNIQUE (username)
);

CREATE TABLE equipment_category (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL,
    sort        INT         NOT NULL DEFAULT 0,
    remark      VARCHAR(200),
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_category_name UNIQUE (name)
);

CREATE TABLE equipment (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    category_id BIGINT       NOT NULL,
    model       VARCHAR(100),
    location    VARCHAR(100),
    status      TINYINT      NOT NULL DEFAULT 0,
    remark      VARCHAR(200),
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT uk_equipment_code UNIQUE (code)
);
CREATE INDEX idx_equipment_category ON equipment(category_id);

CREATE TABLE borrow_apply (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    apply_no     VARCHAR(32)  NOT NULL,
    user_id      BIGINT       NOT NULL,
    reason       VARCHAR(200) NOT NULL,
    start_date   DATE         NOT NULL,
    end_date     DATE         NOT NULL,
    status       TINYINT      NOT NULL DEFAULT 0,
    audit_user   BIGINT,
    audit_time   DATETIME,
    audit_remark VARCHAR(200),
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT uk_apply_no UNIQUE (apply_no)
);
CREATE INDEX idx_apply_user ON borrow_apply(user_id);
CREATE INDEX idx_apply_status ON borrow_apply(status);

CREATE TABLE borrow_apply_item (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    apply_id     BIGINT   NOT NULL,
    equipment_id BIGINT   NOT NULL,
    return_time  DATETIME,
    PRIMARY KEY (id)
);
CREATE INDEX idx_item_apply ON borrow_apply_item(apply_id);
CREATE INDEX idx_item_equipment ON borrow_apply_item(equipment_id);

CREATE TABLE notice (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    content     TEXT         NOT NULL,
    publisher   VARCHAR(50),
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE TABLE sys_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT,
    username    VARCHAR(50),
    module      VARCHAR(50),
    action      VARCHAR(100),
    detail      VARCHAR(500),
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

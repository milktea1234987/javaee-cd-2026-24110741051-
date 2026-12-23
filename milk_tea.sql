-- ============================================================
--  茶隐 CHAYIN · 奶茶店会员点单系统  数据库脚本
--  环境：MySQL 5.7 / 8.0，字符集 utf8mb4
--  执行：mysql -uroot -p < milk_tea.sql   或 在 MySQL 命令行客户端 / 图形化工具中直接运行
-- ============================================================

CREATE DATABASE IF NOT EXISTS milk_tea DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE milk_tea;

DROP TABLE IF EXISTS t_points_record;
DROP TABLE IF EXISTS t_order_item;
DROP TABLE IF EXISTS t_order;
DROP TABLE IF EXISTS t_product;
DROP TABLE IF EXISTS t_user;

-- ------------------------------------------------------------
-- 1. 用户表（会员 / 管理员）
-- ------------------------------------------------------------
CREATE TABLE t_user (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（课程设计为明文，生产应加密）',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    points      INT          NOT NULL DEFAULT 0 COMMENT '可用积分',
    `role`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-会员 1-管理员',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1-正常 0-禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户表';

-- ------------------------------------------------------------
-- 2. 饮品表（category 固定三类：鲜奶茶 / 果茶 / 纯茶）
-- ------------------------------------------------------------
CREATE TABLE t_product (
    id          INT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(80)   NOT NULL COMMENT '饮品名称',
    category    VARCHAR(20)   NOT NULL COMMENT '分类：鲜奶茶/果茶/纯茶',
    price       DECIMAL(8, 2) NOT NULL DEFAULT 0.00 COMMENT '售价（元）',
    description VARCHAR(255)  DEFAULT NULL COMMENT '卖点描述',
    image       VARCHAR(255)  DEFAULT NULL COMMENT '封面图URL，留空则使用文字封面',
    status      TINYINT       NOT NULL DEFAULT 1 COMMENT '1-上架 0-下架',
    sales       INT           NOT NULL DEFAULT 0 COMMENT '累计销量',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_category (category)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '饮品表';

-- ------------------------------------------------------------
-- 3. 订单表
--    状态：0-待接单 1-制作中 2-已完成 3-已取消
--    pay_type：CASH-余额/到店支付  POINTS-积分兑换
-- ------------------------------------------------------------
CREATE TABLE t_order (
    id           INT UNSIGNED   NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no     VARCHAR(32)    NOT NULL COMMENT '订单号',
    user_id      INT UNSIGNED   NOT NULL COMMENT '下单会员',
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    pay_type     VARCHAR(10)    NOT NULL DEFAULT 'CASH' COMMENT 'CASH-正常下单 POINTS-积分兑换',
    points_earn  INT            NOT NULL DEFAULT 0 COMMENT '本单赠送积分',
    points_cost  INT            NOT NULL DEFAULT 0 COMMENT '本单消耗积分',
    status       TINYINT        NOT NULL DEFAULT 0 COMMENT '0-待接单 1-制作中 2-已完成 3-已取消',
    remark       VARCHAR(200)   DEFAULT NULL COMMENT '备注（少冰/去糖等）',
    create_time  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '订单表';

-- ------------------------------------------------------------
-- 4. 订单明细表（下单时快照饮品名称与价格）
-- ------------------------------------------------------------
CREATE TABLE t_order_item (
    id           INT UNSIGNED   NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id     INT UNSIGNED   NOT NULL COMMENT '所属订单',
    product_id   INT UNSIGNED   NOT NULL COMMENT '饮品ID',
    product_name VARCHAR(80)    NOT NULL COMMENT '饮品名称快照',
    price        DECIMAL(8, 2)  NOT NULL DEFAULT 0.00 COMMENT '成交单价',
    qty          INT            NOT NULL DEFAULT 1 COMMENT '数量',
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '订单明细表';

-- ------------------------------------------------------------
-- 5. 积分流水表（points 为负数表示扣减）
--    type：ORDER-下单赠送  EXCHANGE-积分兑换  ADJUST-管理员调整
-- ------------------------------------------------------------
CREATE TABLE t_points_record (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     INT UNSIGNED NOT NULL COMMENT '会员ID',
    points      INT          NOT NULL COMMENT '积分变动（正加负减）',
    type        VARCHAR(20)  NOT NULL COMMENT 'ORDER/EXCHANGE/ADJUST',
    remark      VARCHAR(200) DEFAULT NULL COMMENT '变动说明',
    order_id    INT UNSIGNED DEFAULT NULL COMMENT '关联订单',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '积分流水表';

-- ============================================================
--  初始化数据
-- ============================================================

-- 管理员 admin / admin123 ；测试会员 test / 123456（预置 500 积分）
INSERT INTO t_user (username, password, phone, points, `role`, status)
VALUES ('admin', 'admin123', '13800000000', 0, 1, 1),
       ('test', '123456', '13900000001', 500, 0, 1);

INSERT INTO t_product (name, category, price, description, status, sales)
VALUES ('伯牙绝弦', '鲜奶茶', 18.00, '茉莉雪芽打底，鲜奶轻抚，回甘清冽', 1, 268),
       ('桂馥兰香', '鲜奶茶', 20.00, '桂花乌龙配醇厚鲜奶，一口秋意', 1, 197),
       ('云间茉莉', '鲜奶茶', 19.00, '双份茉莉冷萃，奶香与花香交织', 1, 143),
       ('白雾红尘', '鲜奶茶', 22.00, '滇红原叶与鲜奶，浓醇不腻', 1, 121),
       ('青提茉莉', '果茶', 21.00, '阳光青提捣果，茉莉茶汤清透', 1, 186),
       ('满杯杨枝', '果茶', 23.00, '芒果与西柚果粒，酸甜明亮', 1, 152),
       ('桃桃乌龙', '果茶', 20.00, '蜜桃果肉配炭焙乌龙，果香绵长', 1, 208),
       ('柠檬雪芽', '果茶', 16.00, '手打青柠，雪芽清冽解腻', 1, 233),
       ('雪顶龙井', '纯茶', 14.00, '明前龙井冷萃，豆香清雅', 1, 96),
       ('茉莉初雪', '纯茶', 13.00, '七窨茉莉，冷萃后清甜如初雪', 1, 175),
       ('陈皮白茶', '纯茶', 15.00, '老白茶佐陈皮，温润回甘', 1, 88),
       ('东方美人', '纯茶', 17.00, '小绿叶蝉着涎，蜜香果韵', 1, 64);

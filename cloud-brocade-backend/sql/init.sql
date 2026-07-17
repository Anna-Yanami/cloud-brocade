-- 云锦文化宣传平台数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS cloud_brocade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cloud_brocade;

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: user/admin',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 云锦图鉴表
DROP TABLE IF EXISTS brocade;
CREATE TABLE brocade (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '云锦ID',
    name VARCHAR(100) NOT NULL COMMENT '云锦名称',
    category VARCHAR(50) COMMENT '分类: 龙袍/妆花/匹料等',
    description TEXT COMMENT '描述',
    image_url VARCHAR(255) COMMENT '图片URL',
    cultural_meaning TEXT COMMENT '文化寓意',
    tags VARCHAR(255) COMMENT '标签, 逗号分隔',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='云锦图鉴表';

-- 商品表
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category VARCHAR(50) COMMENT '分类',
    description TEXT COMMENT '商品描述',
    image_url VARCHAR(255) COMMENT '图片URL',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    stock INT DEFAULT 0 COMMENT '库存',
    specs VARCHAR(255) COMMENT '规格',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 文章表
DROP TABLE IF EXISTS article;
CREATE TABLE article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文章ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    summary VARCHAR(500) COMMENT '摘要',
    content TEXT COMMENT '内容',
    cover_image VARCHAR(255) COMMENT '封面图',
    category VARCHAR(50) COMMENT '分类',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-草稿, 1-发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 订单表
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending-待支付, paid-已支付, shipped-已发货, completed-已完成, cancelled-已取消',
    receiver_name VARCHAR(50) COMMENT '收货人',
    receiver_phone VARCHAR(20) COMMENT '联系电话',
    receiver_address VARCHAR(255) COMMENT '收货地址',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单详情表
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '详情ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) COMMENT '商品名称',
    product_image VARCHAR(255) COMMENT '商品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '数量',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';

-- 插入管理员用户 (密码: admin123)
INSERT INTO sys_user (username, password, nickname, role) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'admin', 'admin');

-- 插入示例云锦数据
INSERT INTO brocade (name, category, description, image_url, cultural_meaning, tags) VALUES
('龙袍云锦', '龙袍', '清代皇帝专用龙袍，采用金线、银线及五彩丝线编织而成', '/images/brocade/dragon_robe.jpg', '龙袍象征着至高无上的皇权，是皇帝身份的代表', '龙袍,皇室,手工'),
('妆花缎', '妆花', '南京云锦的代表作，采用挖花盘织技术', '/images/brocade/zhuanghua.jpg', '妆花象征着吉祥如意，色彩艳丽', '妆花,传统,精美'),
('库缎', '匹料', '南京云锦传统品种，质地紧密', '/images/brocade/kudian.jpg', '库缎象征着富贵吉祥', '库缎,传统,匹料');

-- 插入示例商品数据
INSERT INTO product (name, category, description, image_url, price, stock, specs) VALUES
('云锦丝巾', '配饰', '手工云锦丝巾，100%桑蚕丝', '/images/product/scarf.jpg', 299.00, 100, '红色/蓝色'),
('云锦钱包', '配饰', '传统纹样云锦钱包', '/images/product/wallet.jpg', 159.00, 50, '标准尺寸'),
('云锦领带', '配饰', '男士云锦领带，商务首选', '/images/product/tie.jpg', 199.00, 80, '蓝色/灰色');

-- 插入示例文章数据
INSERT INTO article (title, summary, content, cover_image, category, view_count) VALUES
('南京云锦的历史渊源', '南京云锦历史悠久，是中国丝织工艺的瑰宝', '南京云锦历史悠久，起源于东晋时期...', '/images/article/history.jpg', '历史文化', 1250),
('云锦的制作工艺', '揭秘云锦复杂的制作过程', '云锦制作过程复杂，需要经过设计、挑花、造机...', '/images/article/craft.jpg', '工艺介绍', 980),
('云锦的纹样寓意', '解读云锦常见纹样的文化含义', '云锦纹样丰富，每种都有独特的寓意...', '/images/article/pattern.jpg', '文化解读', 856);
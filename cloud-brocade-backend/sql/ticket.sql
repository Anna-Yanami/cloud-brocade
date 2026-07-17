-- 门票购票系统数据表

-- 票种配置表
CREATE TABLE IF NOT EXISTS `ticket_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '票种名称',
  `price` decimal(10,2) NOT NULL COMMENT '价格',
  `description` varchar(255) DEFAULT NULL COMMENT '票种说明',
  `daily_limit` int DEFAULT 0 COMMENT '每日限额，0表示不限',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票种配置表';

-- 场次配置表
CREATE TABLE IF NOT EXISTS `ticket_session` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '场次名称',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `quota` int NOT NULL DEFAULT 200 COMMENT '场次容量',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场次配置表';

-- 库存表（按场次管理，所有票种共享场次库存）
CREATE TABLE IF NOT EXISTS `ticket_stock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `visit_date` date NOT NULL COMMENT '参观日期',
  `session_id` bigint NOT NULL COMMENT '场次ID',
  `total_quota` int NOT NULL COMMENT '总库存',
  `used_quota` int DEFAULT 0 COMMENT '已用库存',
  `remain_quota` int NOT NULL COMMENT '剩余库存',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_session` (`visit_date`, `session_id`),
  KEY `idx_visit_date` (`visit_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票库存表';

-- 门票订单表
CREATE TABLE IF NOT EXISTS `ticket_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `visit_date` date NOT NULL COMMENT '参观日期',
  `session_id` bigint NOT NULL COMMENT '场次ID',
  `ticket_type_id` bigint NOT NULL COMMENT '票种ID',
  `quantity` int NOT NULL COMMENT '数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '总金额',
  `visitor_name` varchar(50) NOT NULL COMMENT '游客姓名',
  `visitor_phone` varchar(20) NOT NULL COMMENT '手机号',
  `visitor_id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `status` varchar(20) DEFAULT 'pending' COMMENT '状态：pending-待支付, paid-已支付, cancelled-已取消, refunded-已退款',
  `qr_code` varchar(100) DEFAULT NULL COMMENT '核销码',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `refund_time` datetime DEFAULT NULL COMMENT '退款时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_visit_date` (`visit_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票订单表';

-- 插入默认票种数据
INSERT INTO `ticket_type` (`name`, `price`, `description`, `daily_limit`, `sort_order`, `status`) VALUES
('成人票', 20.00, '适用于成人游客', 0, 1, 1),
('学生票', 10.00, '适用于学生，需携带学生证', 0, 2, 1),
('优惠票', 0.00, '适用于老人、军人、残疾人等，需携带相关证件', 0, 3, 1);

-- 插入默认场次数据
INSERT INTO `ticket_session` (`name`, `start_time`, `end_time`, `quota`, `sort_order`, `status`) VALUES
('上午场', '09:30:00', '12:00:00', 200, 1, 1),
('下午场', '13:00:00', '17:00:00', 200, 2, 1);

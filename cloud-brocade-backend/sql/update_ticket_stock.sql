-- 更新ticket_stock表结构，让所有票种共享场次库存
-- 执行此SQL前请备份数据

-- 1. 删除旧表
DROP TABLE IF EXISTS `ticket_stock`;

-- 2. 创建新表（移除ticket_type_id字段）
CREATE TABLE `ticket_stock` (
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

-- 3. 初始化今天起未来30天的库存（每个场次一条记录）
-- 注意：需要先确保ticket_session表有数据
INSERT INTO `ticket_stock` (`visit_date`, `session_id`, `total_quota`, `used_quota`, `remain_quota`)
SELECT
    DATE_ADD(CURDATE(), INTERVAL seq.day DAY) as visit_date,
    s.id as session_id,
    s.quota as total_quota,
    0 as used_quota,
    s.quota as remain_quota
FROM
    (SELECT 0 as day UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
     UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9
     UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14
     UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19
     UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24
     UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29) seq
CROSS JOIN
    ticket_session s
WHERE
    s.status = 1 AND s.deleted = 0;

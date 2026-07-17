-- 轮播图表
CREATE TABLE IF NOT EXISTS `banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `image_url` varchar(500) NOT NULL COMMENT '图片URL',
  `title` varchar(100) DEFAULT NULL COMMENT '标题',
  `link` varchar(500) DEFAULT NULL COMMENT '跳转链接',
  `sort_order` int DEFAULT '0' COMMENT '排序值，越小越靠前',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-显示 0-隐藏',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 插入默认轮播图数据
INSERT INTO `banner` (`image_url`, `title`, `sort_order`, `status`) VALUES
('https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/brocade/d0cc16484799452a802e27411ba02ced.jpg', '云锦文化', 0, 1),
('https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/brocade/5ead63b7361a44e2b4338348f9322494.jpg', '传统工艺', 1, 1),
('https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/brocade/3bfe3a7c6c394bed9d4f13fe865ef81e.jpg', '精美纹样', 2, 1);

-- 点赞表
CREATE TABLE `like_thumbs` (
  `id` int NOT NULL AUTO_INCREMENT,
  `type` int DEFAULT NULL COMMENT '点赞类型 1-文章 2-说说 3-留言 4-评论',
  `for_id` int DEFAULT NULL COMMENT '点赞的目标ID（文章ID、说说ID、留言ID、评论ID）',
  `user_id` int DEFAULT NULL COMMENT '点赞用户ID',
  `createdAt` datetime DEFAULT NULL,
  `updatedAt` datetime DEFAULT NULL,
  `ip` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT 'IP地址',
  PRIMARY KEY (`id`),
  KEY `idx_type_for_id` (`type`, `for_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='点赞表';

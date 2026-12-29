-- ============================================================
-- MiniWp 建库脚本（MySQL 5.7+ / 8.0）
-- 字符集 utf8mb4，引擎 InnoDB
-- ============================================================
CREATE DATABASE IF NOT EXISTS `mini_wp` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `mini_wp`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `wp_user`;
CREATE TABLE `wp_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '登录名',
  `password` varchar(100) NOT NULL COMMENT 'BCrypt 密码',
  `nickname` varchar(50) NOT NULL DEFAULT '' COMMENT '昵称',
  `email` varchar(100) NOT NULL DEFAULT '' COMMENT '邮箱',
  `avatar` varchar(255) NOT NULL DEFAULT '' COMMENT '头像地址',
  `role` varchar(20) NOT NULL DEFAULT 'AUTHOR' COMMENT '角色：ADMIN/EDITOR/AUTHOR',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1 启用 0 禁用',
  `last_login_at` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台用户';

-- ----------------------------
-- 分类表
-- ----------------------------
DROP TABLE IF EXISTS `wp_category`;
CREATE TABLE `wp_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '分类名',
  `slug` varchar(80) NOT NULL COMMENT '别名（URL 友好）',
  `description` varchar(255) NOT NULL DEFAULT '' COMMENT '描述',
  `parent_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '父级 ID，0 为顶级',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序值，小的在前',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_slug` (`slug`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类';

-- ----------------------------
-- 标签表
-- ----------------------------
DROP TABLE IF EXISTS `wp_tag`;
CREATE TABLE `wp_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '标签名',
  `slug` varchar(80) NOT NULL COMMENT '别名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签';

-- ----------------------------
-- 文章表
-- ----------------------------
DROP TABLE IF EXISTS `wp_post`;
CREATE TABLE `wp_post` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '标题',
  `slug` varchar(200) NOT NULL COMMENT '永久链接别名',
  `summary` varchar(500) NOT NULL DEFAULT '' COMMENT '摘要',
  `content` mediumtext COMMENT '正文（HTML）',
  `cover` varchar(255) NOT NULL DEFAULT '' COMMENT '封面图地址',
  `category_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '分类 ID',
  `author_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '作者 ID',
  `status` varchar(20) NOT NULL DEFAULT 'draft' COMMENT 'draft 草稿 / publish 已发布',
  `is_top` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `comment_count` int(11) NOT NULL DEFAULT 0 COMMENT '已通过评论数',
  `published_at` datetime DEFAULT NULL COMMENT '发布时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_slug` (`slug`),
  KEY `idx_category` (`category_id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_status_published` (`status`, `published_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章';

-- ----------------------------
-- 文章-标签关联表
-- ----------------------------
DROP TABLE IF EXISTS `wp_post_tag`;
CREATE TABLE `wp_post_tag` (
  `post_id` bigint(20) NOT NULL,
  `tag_id` bigint(20) NOT NULL,
  PRIMARY KEY (`post_id`, `tag_id`),
  KEY `idx_tag` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联';

-- ----------------------------
-- 评论表
-- ----------------------------
DROP TABLE IF EXISTS `wp_comment`;
CREATE TABLE `wp_comment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `post_id` bigint(20) NOT NULL COMMENT '文章 ID',
  `parent_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '父评论 ID，0 为根评论',
  `author` varchar(50) NOT NULL COMMENT '评论者昵称',
  `email` varchar(100) NOT NULL DEFAULT '' COMMENT '邮箱（不对外展示）',
  `content` varchar(1000) NOT NULL COMMENT '评论内容',
  `status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT 'pending 待审核 / approved 已通过 / rejected 已拒绝',
  `ip` varchar(64) NOT NULL DEFAULT '' COMMENT '来源 IP',
  `user_agent` varchar(255) NOT NULL DEFAULT '',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_status` (`post_id`, `status`),
  KEY `idx_status_created` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论';

-- ----------------------------
-- 媒体库表
-- ----------------------------
DROP TABLE IF EXISTS `wp_media`;
CREATE TABLE `wp_media` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `file_name` varchar(255) NOT NULL COMMENT '落盘文件名（含子目录）',
  `original_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `url` varchar(255) NOT NULL COMMENT '访问地址',
  `mime` varchar(100) NOT NULL DEFAULT '' COMMENT 'MIME 类型',
  `size` bigint(20) NOT NULL DEFAULT 0 COMMENT '字节数',
  `width` int(11) NOT NULL DEFAULT 0 COMMENT '图片宽',
  `height` int(11) NOT NULL DEFAULT 0 COMMENT '图片高',
  `uploaded_by` bigint(20) NOT NULL DEFAULT 0 COMMENT '上传人 ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='媒体库';

-- ----------------------------
-- 站点设置表（键值对）
-- ----------------------------
DROP TABLE IF EXISTS `wp_setting`;
CREATE TABLE `wp_setting` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `setting_key` varchar(100) NOT NULL COMMENT '配置键',
  `setting_value` text COMMENT '配置值',
  `description` varchar(255) NOT NULL DEFAULT '' COMMENT '说明',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点设置';

-- ----------------------------
-- 导航菜单表
-- ----------------------------
DROP TABLE IF EXISTS `wp_menu`;
CREATE TABLE `wp_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(50) NOT NULL COMMENT '菜单名称',
  `url` varchar(255) NOT NULL COMMENT '跳转地址',
  `target` varchar(20) NOT NULL DEFAULT '_self' COMMENT '_self / _blank',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序值',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1 显示 0 隐藏',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='前台导航菜单';

SET FOREIGN_KEY_CHECKS = 1;

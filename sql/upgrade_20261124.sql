-- ============================================================
-- LostFoundLBS 数据库升级脚本（2026-11-24 新增四项功能）
-- 适用：已经在运行的旧库 lostfound（表里还没有下列字段/表）
-- 注意：如果字段已存在，重复执行会报 "Duplicate column name"，
--       可先 SHOW COLUMNS 确认后再执行对应语句。
-- ============================================================

USE lostfound;

-- 1. 发布页地图选点：存相对底图的百分比坐标（0-100）
ALTER TABLE t_post
  ADD COLUMN map_x DECIMAL(6,2) DEFAULT NULL COMMENT '地图选点横坐标百分比' AFTER location_name,
  ADD COLUMN map_y DECIMAL(6,2) DEFAULT NULL COMMENT '地图选点纵坐标百分比' AFTER map_x;

-- 2. 消息通知关联帖子：点击消息可跳转到对应帖子详情
ALTER TABLE t_message
  ADD COLUMN post_id INT DEFAULT NULL COMMENT '关联帖子ID' AFTER content;

-- 3. 私信表：用户之间一对一私信（单表存双向消息）
CREATE TABLE IF NOT EXISTS t_chat (
  id          INT          NOT NULL AUTO_INCREMENT COMMENT '私信ID',
  from_id     INT          NOT NULL COMMENT '发送人用户ID',
  to_id       INT          NOT NULL COMMENT '接收人用户ID',
  post_id     INT          DEFAULT NULL COMMENT '发起私信的帖子ID（可空）',
  content     VARCHAR(500) NOT NULL COMMENT '私信内容',
  is_read     TINYINT      DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (id),
  KEY idx_from (from_id),
  KEY idx_to (to_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户私信表';

-- 4. 历史消息补 post_id（可选）：把认领类历史消息按 t_claim 关联回帖子
-- UPDATE t_message m
--   JOIN t_claim c ON m.content LIKE CONCAT('%', (SELECT p.title FROM t_post p WHERE p.id = c.post_id), '%')
--   SET m.post_id = c.post_id
--   WHERE m.post_id IS NULL AND m.type = 'claim';

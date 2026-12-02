-- ============================================================
-- 校园失物招领 LBS 平台 数据库脚本
-- 适用：MySQL 5.7 / 8.x
-- 导入方式：mysql -uroot -p < lostfound.sql
--          或 在 Navicat / IDEA Database 中直接执行本脚本
-- 字符集：utf8mb4（支持中文与 emoji）
-- ============================================================

CREATE DATABASE IF NOT EXISTS lostfound DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lostfound;

-- 先关闭外键检查，再按顺序重建全部表（避免外键引用导致 DROP 失败）
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
  id          INT          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username    VARCHAR(50)  NOT NULL COMMENT '登录用户名（唯一）',
  password    VARCHAR(64)  NOT NULL COMMENT '密码（MD5加密存储）',
  nickname    VARCHAR(50)  NOT NULL COMMENT '昵称',
  avatar      VARCHAR(255) DEFAULT '' COMMENT '头像图片路径（/pic/xxx.jpg）',
  phone       VARCHAR(20)  DEFAULT '' COMMENT '联系电话',
  role        TINYINT      DEFAULT 0 COMMENT '角色：0普通用户 1管理员',
  status      TINYINT      DEFAULT 1 COMMENT '状态：1正常 0禁用',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 物品分类表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_category;
CREATE TABLE t_category (
  id          INT         NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  name        VARCHAR(50) NOT NULL COMMENT '分类名称',
  sort        INT         DEFAULT 0 COMMENT '排序权重（越小越靠前）',
  create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB COMMENT='物品分类表';

-- ------------------------------------------------------------
-- 3. 失物招领帖子表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_post;
CREATE TABLE t_post (
  id            INT           NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  user_id       INT           NOT NULL COMMENT '发布人用户ID',
  type          TINYINT       NOT NULL COMMENT '类型：0寻物 1招领',
  title         VARCHAR(100)  NOT NULL COMMENT '标题',
  description   TEXT          COMMENT '物品详细描述',
  category_id   INT           DEFAULT NULL COMMENT '物品分类ID',
  image1        VARCHAR(255)  DEFAULT '' COMMENT '图片1路径',
  image2        VARCHAR(255)  DEFAULT '' COMMENT '图片2路径',
  image3        VARCHAR(255)  DEFAULT '' COMMENT '图片3路径',
  location_name VARCHAR(100)  DEFAULT '' COMMENT '地点文字描述',
  map_x         DECIMAL(6,2)  DEFAULT NULL COMMENT '地图选点横坐标（相对底图宽度百分比 0-100）',
  map_y         DECIMAL(6,2)  DEFAULT NULL COMMENT '地图选点纵坐标（相对底图高度百分比 0-100）',
  lng           DECIMAL(10,6) DEFAULT NULL COMMENT '经度（前端Geolocation获取）',
  lat           DECIMAL(10,6) DEFAULT NULL COMMENT '纬度（前端Geolocation获取）',
  contact       VARCHAR(100)  DEFAULT '' COMMENT '联系方式',
  anonymous     TINYINT       DEFAULT 0 COMMENT '是否匿名发布：0实名 1匿名',
  status        TINYINT       DEFAULT 0 COMMENT '状态：0待审核 1待认领(已发布) 2已归还 3已删除 4审核不通过',
  create_time   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  update_time   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_type_status (type, status),
  KEY idx_create_time (create_time),
  KEY idx_category (category_id),
  CONSTRAINT fk_post_user FOREIGN KEY (user_id) REFERENCES t_user (id)
) ENGINE=InnoDB COMMENT='失物招领帖子表';

-- ------------------------------------------------------------
-- 4. 认领申请表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_claim;
CREATE TABLE t_claim (
  id           INT          NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  post_id      INT          NOT NULL COMMENT '帖子ID',
  applicant_id INT          NOT NULL COMMENT '申请人用户ID',
  message      VARCHAR(500) DEFAULT '' COMMENT '认领说明（物品特征等）',
  contact      VARCHAR(100) DEFAULT '' COMMENT '申请人联系方式',
  status       TINYINT      DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已拒绝',
  create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (id),
  KEY idx_post (post_id),
  CONSTRAINT fk_claim_post FOREIGN KEY (post_id) REFERENCES t_post (id),
  CONSTRAINT fk_claim_user FOREIGN KEY (applicant_id) REFERENCES t_user (id)
) ENGINE=InnoDB COMMENT='认领申请表';

-- ------------------------------------------------------------
-- 5. 收藏表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_favorite;
CREATE TABLE t_favorite (
  id          INT      NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  user_id     INT      NOT NULL COMMENT '用户ID',
  post_id     INT      NOT NULL COMMENT '帖子ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_post (user_id, post_id),
  KEY idx_post (post_id)
) ENGINE=InnoDB COMMENT='收藏表';

-- ------------------------------------------------------------
-- 6. 留言表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_comment;
CREATE TABLE t_comment (
  id          INT          NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  post_id     INT          NOT NULL COMMENT '帖子ID',
  user_id     INT          NOT NULL COMMENT '留言用户ID',
  content     VARCHAR(500) NOT NULL COMMENT '留言内容',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
  PRIMARY KEY (id),
  KEY idx_post (post_id),
  CONSTRAINT fk_comment_post FOREIGN KEY (post_id) REFERENCES t_post (id),
  CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES t_user (id)
) ENGINE=InnoDB COMMENT='留言表';

-- ------------------------------------------------------------
-- 7. 公告表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_notice;
CREATE TABLE t_notice (
  id          INT          NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  title       VARCHAR(100) NOT NULL COMMENT '公告标题',
  content     TEXT         COMMENT '公告内容',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='公告表';

-- ------------------------------------------------------------
-- 8. 消息通知表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_message;
CREATE TABLE t_message (
  id          INT          NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  user_id     INT          NOT NULL COMMENT '接收用户ID',
  type        VARCHAR(20)  DEFAULT 'system' COMMENT '消息类型：claim/count/audit/system',
  title       VARCHAR(100) DEFAULT '' COMMENT '消息标题',
  content     VARCHAR(500) DEFAULT '' COMMENT '消息内容',
  post_id     INT          DEFAULT NULL COMMENT '关联帖子ID（点击消息可跳转到该帖子详情）',
  is_read     TINYINT      DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '消息时间',
  PRIMARY KEY (id),
  KEY idx_user (user_id, is_read)
) ENGINE=InnoDB COMMENT='消息通知表';

-- ------------------------------------------------------------
-- 10. 私信表（用户之间一对一私信，单表存双向消息）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_chat;
CREATE TABLE t_chat (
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
) ENGINE=InnoDB COMMENT='用户私信表';

-- ------------------------------------------------------------
-- 初始数据
-- ------------------------------------------------------------

-- 管理员账号：admin / admin123 （密码为MD5加密存储）
INSERT INTO t_user (username, password, nickname, role, status) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 1, 1);

-- 测试普通用户：test / 123456
INSERT INTO t_user (username, password, nickname, phone, role, status) VALUES
('test', 'e10adc3949ba59abbe56e057f20f883e', '测试用户', '13800000000', 0, 1);

-- 默认物品分类（简洁明了，覆盖校园失物招领高频场景）
INSERT INTO t_category (name, sort) VALUES
('电子数码', 1),
('证件卡片', 2),
('书本资料', 3),
('随身物品', 4),
('衣物鞋帽', 5),
('水杯雨伞', 6),
('其他', 7);

-- 默认公告
INSERT INTO t_notice (title, content) VALUES
('欢迎使用校园失物招领平台',
 '本平台帮助校内师生发布寻物启事与失物招领信息。\n\n使用方法：\n1. 注册并登录账号；\n2. 发布寻物或招领信息，系统会自动获取你的位置；\n3. 信息按距离就近展示，也可按关键词、分类筛选；\n4. 看到物品可提交认领申请，由发布人审核确认。\n\n请诚信发布信息，捡到物品请及时发布招领，帮助失主找回失物。');

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 游戏资讯与玩家社区平台 - 数据库结构
-- MySQL 8.0 / utf8mb4
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像地址',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    bio VARCHAR(200) DEFAULT '' COMMENT '个人简介',
    gender TINYINT NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER/ADMIN',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_status (status),
    KEY idx_user_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS game_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL COMMENT '分类名称',
    icon VARCHAR(80) DEFAULT '' COMMENT '图标标识',
    sort INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_game_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='游戏分类';

CREATE TABLE IF NOT EXISTS game_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL COMMENT '游戏名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    cover VARCHAR(255) DEFAULT '' COMMENT '封面',
    banner VARCHAR(255) DEFAULT '' COMMENT '横幅图',
    developer VARCHAR(80) DEFAULT '' COMMENT '开发商',
    publisher VARCHAR(80) DEFAULT '' COMMENT '发行商',
    platform VARCHAR(100) DEFAULT '' COMMENT '支持平台',
    release_date DATE DEFAULT NULL COMMENT '发售日期',
    description TEXT COMMENT '游戏简介',
    rating_avg DECIMAL(3,1) NOT NULL DEFAULT 0.0 COMMENT '平均评分',
    rating_count INT NOT NULL DEFAULT 0 COMMENT '评分人数',
    view_count INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    favorite_count INT NOT NULL DEFAULT 0 COMMENT '收藏量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_game_category (category_id),
    KEY idx_game_status (status),
    KEY idx_game_rating (rating_avg),
    CONSTRAINT fk_game_category FOREIGN KEY (category_id) REFERENCES game_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='游戏资料';

CREATE TABLE IF NOT EXISTS news_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    sort INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_news_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资讯分类';

CREATE TABLE IF NOT EXISTS news_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(120) NOT NULL,
    cover VARCHAR(255) DEFAULT '',
    summary VARCHAR(300) DEFAULT '',
    content LONGTEXT NOT NULL,
    category_id BIGINT NOT NULL,
    game_id BIGINT DEFAULT NULL,
    author_id BIGINT NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    favorite_count INT NOT NULL DEFAULT 0,
    comment_count INT NOT NULL DEFAULT 0,
    is_top TINYINT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1已发布 2已下架',
    publish_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_news_category (category_id),
    KEY idx_news_game (game_id),
    KEY idx_news_author (author_id),
    KEY idx_news_status_time (status, publish_time),
    CONSTRAINT fk_news_category FOREIGN KEY (category_id) REFERENCES news_category (id),
    CONSTRAINT fk_news_game FOREIGN KEY (game_id) REFERENCES game_info (id) ON DELETE SET NULL,
    CONSTRAINT fk_news_author FOREIGN KEY (author_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资讯';

CREATE TABLE IF NOT EXISTS post_section (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(200) DEFAULT '',
    icon VARCHAR(80) DEFAULT '',
    sort INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_section_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='社区版块';

CREATE TABLE IF NOT EXISTS guide_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    cover VARCHAR(255) DEFAULT '',
    summary VARCHAR(300) DEFAULT '',
    content LONGTEXT NOT NULL,
    game_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    favorite_count INT NOT NULL DEFAULT 0,
    comment_count INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1已发布 2已驳回 3已下架',
    audit_remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_guide_game (game_id),
    KEY idx_guide_author (author_id),
    KEY idx_guide_status (status),
    CONSTRAINT fk_guide_game FOREIGN KEY (game_id) REFERENCES game_info (id),
    CONSTRAINT fk_guide_author FOREIGN KEY (author_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='游戏攻略';

CREATE TABLE IF NOT EXISTS post_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    content LONGTEXT NOT NULL,
    game_id BIGINT DEFAULT NULL,
    section_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    favorite_count INT NOT NULL DEFAULT 0,
    comment_count INT NOT NULL DEFAULT 0,
    is_top TINYINT NOT NULL DEFAULT 0,
    is_essence TINYINT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1已发布 2已驳回 3已下架',
    audit_remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_post_section (section_id),
    KEY idx_post_game (game_id),
    KEY idx_post_author (author_id),
    KEY idx_post_status (status),
    CONSTRAINT fk_post_section FOREIGN KEY (section_id) REFERENCES post_section (id),
    CONSTRAINT fk_post_game FOREIGN KEY (game_id) REFERENCES game_info (id) ON DELETE SET NULL,
    CONSTRAINT fk_post_author FOREIGN KEY (author_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='社区帖子';

CREATE TABLE IF NOT EXISTS content_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    target_type VARCHAR(10) NOT NULL COMMENT 'NEWS/GUIDE/POST',
    target_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '0为一级评论，否则为根评论ID',
    reply_user_id BIGINT DEFAULT NULL,
    content VARCHAR(1000) NOT NULL,
    like_count INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0隐藏',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_comment_target (target_type, target_id),
    KEY idx_comment_user (user_id),
    KEY idx_comment_parent (parent_id),
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_comment_reply_user FOREIGN KEY (reply_user_id) REFERENCES sys_user (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评论';

CREATE TABLE IF NOT EXISTS user_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    target_type VARCHAR(10) NOT NULL,
    target_id BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_like (user_id, target_type, target_id),
    KEY idx_like_target (target_type, target_id),
    CONSTRAINT fk_like_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='点赞';

CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    target_type VARCHAR(10) NOT NULL,
    target_id BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_favorite (user_id, target_type, target_id),
    KEY idx_favorite_target (target_type, target_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收藏';

CREATE TABLE IF NOT EXISTS game_rating (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    game_id BIGINT NOT NULL,
    score TINYINT NOT NULL COMMENT '1-10分',
    content VARCHAR(500) DEFAULT '',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_rating (user_id, game_id),
    KEY idx_rating_game (game_id),
    CONSTRAINT fk_rating_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_game FOREIGN KEY (game_id) REFERENCES game_info (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='游戏评分';

CREATE TABLE IF NOT EXISTS audit_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    target_type VARCHAR(10) NOT NULL,
    target_id BIGINT NOT NULL,
    admin_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL COMMENT 'APPROVE/REJECT/OFFLINE/RESTORE',
    remark VARCHAR(255) DEFAULT '',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_audit_target (target_type, target_id),
    KEY idx_audit_admin (admin_id),
    CONSTRAINT fk_audit_admin FOREIGN KEY (admin_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核记录';

CREATE TABLE IF NOT EXISTS banner_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(60) NOT NULL,
    image VARCHAR(255) NOT NULL,
    link_type VARCHAR(20) DEFAULT 'NONE' COMMENT 'GAME/NEWS/NONE',
    link_id BIGINT DEFAULT NULL,
    sort INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='轮播图';

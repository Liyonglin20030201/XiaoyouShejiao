CREATE DATABASE IF NOT EXISTS xiaoyou_social DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE xiaoyou_social;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role TINYINT DEFAULT 1 COMMENT '角色:0-管理员,1-普通用户,2-认证校友,3-企业用户',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    is_verified TINYINT DEFAULT 0 COMMENT '是否认证校友:0-否,1-是',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS user_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(500) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别:0-未知,1-男,2-女',
    birthday DATE COMMENT '生日',
    graduate_year INT COMMENT '毕业年份',
    major VARCHAR(100) COMMENT '专业',
    department VARCHAR(100) COMMENT '院系',
    student_id VARCHAR(50) COMMENT '学号',
    current_city VARCHAR(100) COMMENT '当前城市',
    company VARCHAR(200) COMMENT '公司',
    position VARCHAR(100) COMMENT '职位',
    bio VARCHAR(500) COMMENT '个人简介',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资料表';

CREATE TABLE IF NOT EXISTS privacy_setting (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    show_real_name TINYINT DEFAULT 1 COMMENT '显示真实姓名:0-否,1-是',
    show_phone TINYINT DEFAULT 0 COMMENT '显示手机号:0-否,1-是',
    show_email TINYINT DEFAULT 0 COMMENT '显示邮箱:0-否,1-是',
    show_company TINYINT DEFAULT 1 COMMENT '显示公司:0-否,1-是',
    allow_location_search TINYINT DEFAULT 1 COMMENT '允许位置搜索:0-否,1-是',
    allow_private_message TINYINT DEFAULT 1 COMMENT '允许私信:0-否,1-是',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='隐私设置表';

CREATE TABLE IF NOT EXISTS alumni_verification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    student_id VARCHAR(50) NOT NULL COMMENT '学号',
    graduate_year INT NOT NULL COMMENT '毕业年份',
    major VARCHAR(100) COMMENT '专业',
    department VARCHAR(100) COMMENT '院系',
    certificate_image VARCHAR(500) COMMENT '证明材料图片',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待审核,1-通过,2-拒绝',
    reject_reason VARCHAR(255) COMMENT '拒绝原因',
    admin_id BIGINT COMMENT '审核管理员ID',
    verified_at DATETIME COMMENT '审核时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校友认证表';

CREATE TABLE IF NOT EXISTS post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    content TEXT COMMENT '内容',
    images VARCHAR(2000) COMMENT '图片URL,逗号分隔',
    location_name VARCHAR(100) COMMENT '位置名称',
    longitude DECIMAL(10, 7) COMMENT '经度',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    share_count INT DEFAULT 0 COMMENT '分享数',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶:0-否,1-是',
    status TINYINT DEFAULT 1 COMMENT '状态:0-隐藏,1-正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

CREATE TABLE IF NOT EXISTS post_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    post_id BIGINT NOT NULL COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '评论用户ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID',
    reply_to_id BIGINT DEFAULT 0 COMMENT '回复评论ID',
    content TEXT NOT NULL COMMENT '评论内容',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态:0-隐藏,1-正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子评论表';

CREATE TABLE IF NOT EXISTS post_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    post_id BIGINT NOT NULL COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_post_user (post_id, user_id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

CREATE TABLE IF NOT EXISTS user_location (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    longitude DECIMAL(10, 7) COMMENT '经度',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    district VARCHAR(50) COMMENT '区/县',
    address VARCHAR(200) COMMENT '详细地址',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户位置表';

CREATE TABLE IF NOT EXISTS private_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    from_user_id BIGINT NOT NULL COMMENT '发送用户ID',
    to_user_id BIGINT NOT NULL COMMENT '接收用户ID',
    content TEXT NOT NULL COMMENT '消息内容',
    msg_type TINYINT DEFAULT 1 COMMENT '消息类型:1-文本,2-图片,3-语音,4-视频',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读:0-未读,1-已读',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_from_user (from_user_id),
    INDEX idx_to_user (to_user_id),
    INDEX idx_conversation (from_user_id, to_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信表';

CREATE TABLE IF NOT EXISTS chat_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    target_user_id BIGINT NOT NULL COMMENT '目标用户ID',
    last_message VARCHAR(500) COMMENT '最后一条消息',
    last_message_time DATETIME COMMENT '最后消息时间',
    unread_count INT DEFAULT 0 COMMENT '未读消息数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_target (user_id, target_user_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';

CREATE TABLE IF NOT EXISTS activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '创建用户ID',
    title VARCHAR(200) NOT NULL COMMENT '活动标题',
    content TEXT COMMENT '活动内容',
    cover_image VARCHAR(500) COMMENT '封面图片',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    location_name VARCHAR(200) COMMENT '活动地点',
    longitude DECIMAL(10, 7) COMMENT '经度',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    max_participants INT DEFAULT 0 COMMENT '最大参与人数,0表示不限制',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    registration_deadline DATETIME COMMENT '报名截止时间',
    status TINYINT DEFAULT 0 COMMENT '状态:0-草稿,1-已发布,2-进行中,3-已结束,4-已取消',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

CREATE TABLE IF NOT EXISTS activity_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    remark VARCHAR(200) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态:0-已取消,1-已报名',
    registered_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

CREATE TABLE IF NOT EXISTS job_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '职位ID',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    position_name VARCHAR(100) NOT NULL COMMENT '职位名称',
    location VARCHAR(100) COMMENT '工作地点',
    salary_min INT COMMENT '最低薪资(月薪)',
    salary_max INT COMMENT '最高薪资(月薪)',
    salary_unit VARCHAR(20) DEFAULT 'K' COMMENT '薪资单位',
    experience_required VARCHAR(50) COMMENT '经验要求',
    education_required VARCHAR(50) COMMENT '学历要求',
    job_description TEXT COMMENT '职位描述',
    requirements TEXT COMMENT '任职要求',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态:0-下架,1-上架,2-已结束',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_company_name (company_name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘信息表';

CREATE TABLE IF NOT EXISTS enterprise_verification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    business_license VARCHAR(500) COMMENT '营业执照图片',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    company_description TEXT COMMENT '公司简介',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待审核,1-通过,2-拒绝',
    reject_reason VARCHAR(255) COMMENT '拒绝原因',
    admin_id BIGINT COMMENT '审核管理员ID',
    verified_at DATETIME COMMENT '审核时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业认证表';

CREATE TABLE IF NOT EXISTS donation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '捐赠ID',
    user_id BIGINT NOT NULL COMMENT '捐赠用户ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '捐赠金额',
    purpose VARCHAR(200) COMMENT '捐赠用途',
    message VARCHAR(500) COMMENT '捐赠留言',
    is_anonymous TINYINT DEFAULT 0 COMMENT '是否匿名:0-否,1-是',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待支付,1-已支付,2-已取消',
    pay_time DATETIME COMMENT '支付时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='捐赠记录表';

INSERT INTO sys_user (username, password, phone, email, role, status, is_verified) VALUES 
('admin', '$2a$10$.I8r.Kj9O0O0O0O0O0O0Oe2I5Lz7x9q1p3o5n7r9t1v3x5z7a9c', '13800138000', 'admin@xiaoyou.com', 0, 1, 1);

-- 酒店管理系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS hotel_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_management;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    nickname VARCHAR(50) COMMENT '昵称',
    role VARCHAR(20) DEFAULT 'STAFF' COMMENT '角色：ADMIN-管理员, STAFF-员工',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 房型表
CREATE TABLE IF NOT EXISTS room_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '房型ID',
    name VARCHAR(50) NOT NULL COMMENT '房型名称',
    description VARCHAR(500) COMMENT '房型描述',
    price DECIMAL(10,2) NOT NULL COMMENT '价格/天',
    bed_count INT DEFAULT 1 COMMENT '床位数',
    max_guests INT DEFAULT 2 COMMENT '最大入住人数',
    total_rooms INT DEFAULT 0 COMMENT '房间总数',
    available_rooms INT DEFAULT 0 COMMENT '可用房间数',
    facilities VARCHAR(500) COMMENT '设施描述',
    image_url VARCHAR(255) COMMENT '图片URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房型表';

-- 房间表
CREATE TABLE IF NOT EXISTS room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '房间ID',
    room_number VARCHAR(20) NOT NULL UNIQUE COMMENT '房间号',
    room_type_id BIGINT COMMENT '房型ID',
    room_type_name VARCHAR(50) COMMENT '房型名称',
    price DECIMAL(10,2) COMMENT '房间价格',
    floor VARCHAR(20) COMMENT '楼层',
    status VARCHAR(20) DEFAULT '空闲' COMMENT '状态：空闲/入住/维护',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_room_type (room_type_id),
    INDEX idx_status (status),
    FOREIGN KEY (room_type_id) REFERENCES room_type(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- 入住记录表
CREATE TABLE IF NOT EXISTS check_in (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    room_id BIGINT COMMENT '房间ID',
    room_number VARCHAR(20) COMMENT '房间号',
    room_type_id BIGINT COMMENT '房型ID',
    room_type_name VARCHAR(50) COMMENT '房型名称',
    guest_name VARCHAR(50) NOT NULL COMMENT '客人姓名',
    id_card VARCHAR(50) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    check_in_time DATETIME COMMENT '入住时间',
    expected_check_out_time DATETIME COMMENT '预计退房时间',
    check_out_time DATETIME COMMENT '实际退房时间',
    stay_days INT DEFAULT 1 COMMENT '入住天数',
    room_price DECIMAL(10,2) COMMENT '房间价格',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    deposit DECIMAL(10,2) COMMENT '押金',
    status VARCHAR(20) DEFAULT '入住中' COMMENT '状态：入住中/已退房/已取消',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_room_id (room_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_guest_name (guest_name),
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE SET NULL,
    FOREIGN KEY (room_type_id) REFERENCES room_type(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入住记录表';

-- 同住人表
CREATE TABLE IF NOT EXISTS guest (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '同住人ID',
    check_in_id BIGINT COMMENT '入住记录ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    id_card VARCHAR(50) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    is_primary TINYINT DEFAULT 0 COMMENT '是否主客人：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_check_in_id (check_in_id),
    INDEX idx_name (name),
    FOREIGN KEY (check_in_id) REFERENCES check_in(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='同住人表';

-- 消费订单表
CREATE TABLE IF NOT EXISTS consumption_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消费订单ID',
    check_in_id BIGINT COMMENT '入住记录ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    type VARCHAR(50) NOT NULL COMMENT '消费类型：餐饮/洗衣/迷你吧/电话/宽带/停车/其他',
    description VARCHAR(255) COMMENT '消费描述',
    amount DECIMAL(10,2) NOT NULL COMMENT '消费金额',
    status VARCHAR(20) DEFAULT '已创建' COMMENT '状态：已创建/已取消/已退款',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_check_in_id (check_in_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    FOREIGN KEY (check_in_id) REFERENCES check_in(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费订单表';

-- 插入初始数据
-- 注意：管理员账号会在系统启动时自动创建
-- 默认账号: admin / admin123

-- 插入示例房型数据
INSERT INTO room_type (name, description, price, bed_count, max_guests, total_rooms, available_rooms, facilities, status) VALUES 
('标准间', '标准双人间，配备独立卫生间、空调、电视、免费WiFi', 288.00, 2, 2, 10, 10, '独立卫生间、空调、液晶电视、免费WiFi、24小时热水', 1),
('大床房', '温馨大床房，舒适大床，适合情侣入住', 328.00, 1, 2, 8, 8, '2m大床、独立卫生间、空调、液晶电视、免费WiFi、24小时热水', 1),
('豪华套房', '豪华商务套房，独立客厅和卧室，适合商务人士', 588.00, 1, 2, 5, 5, '独立客厅、卧室、1.8m大床、独立卫生间、中央空调、液晶电视、免费WiFi、迷你吧', 1),
('家庭房', '家庭套房，适合家庭入住，多床配置', 488.00, 3, 4, 3, 3, '1.5m双床+1.2m单床、独立卫生间、空调、液晶电视、免费WiFi、24小时热水', 1);

-- 插入示例房间数据
INSERT INTO room (room_number, room_type_id, room_type_name, price, floor, status) VALUES 
('101', 1, '标准间', 288.00, '1楼', '空闲'),
('102', 1, '标准间', 288.00, '1楼', '空闲'),
('103', 1, '标准间', 288.00, '1楼', '空闲'),
('201', 2, '大床房', 328.00, '2楼', '空闲'),
('202', 2, '大床房', 328.00, '2楼', '空闲'),
('301', 3, '豪华套房', 588.00, '3楼', '空闲'),
('401', 4, '家庭房', 488.00, '4楼', '空闲');

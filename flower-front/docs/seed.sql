-- 鲜花商城演示数据（分类树 + 商品/SKU + 评价）
-- 商家：10 城南花店

-- ============ 分类：两级树 ============
INSERT INTO category (id, parent_id, name, sort, status, is_deleted, create_time, update_time) VALUES
(100, 0,   '玫瑰',     1, 1, 0, NOW(), NOW()),
(101, 100, '红玫瑰',   1, 1, 0, NOW(), NOW()),
(102, 100, '香槟玫瑰', 2, 1, 0, NOW(), NOW()),
(200, 0,   '百合',     2, 1, 0, NOW(), NOW()),
(201, 200, '白百合',   1, 1, 0, NOW(), NOW()),
(202, 200, '粉百合',   2, 1, 0, NOW(), NOW()),
(300, 0,   '康乃馨',   3, 1, 0, NOW(), NOW()),
(400, 0,   '郁金香',   4, 1, 0, NOW(), NOW()),
(500, 0,   '向日葵',   5, 1, 0, NOW(), NOW()),
(600, 0,   '花束礼盒', 6, 1, 0, NOW(), NOW());

-- ============ 演示顾客（密码与 huahua 相同：123456） ============
INSERT INTO `user` (id, username, password, nickname, phone, role, status, create_time, update_time) VALUES
(22, 'linxiaoman', (SELECT password FROM (SELECT password FROM `user` WHERE username='huahua') t), '林小满', '13800002222', 'CUSTOMER', 1, NOW(), NOW()),
(23, 'shenxinghui', (SELECT password FROM (SELECT password FROM `user` WHERE username='huahua') t), '沈星回', '13800003333', 'CUSTOMER', 1, NOW(), NOW());

-- ============ 商品 SPU ============
INSERT INTO product_spu (id, merchant_id, category_id, name, main_image, images, description, status, create_time, update_time) VALUES
(1001, 10, 101, '红玫瑰 11 支 · 挚爱花束',
 '/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg', '/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg',
 '云南直采 A 级红玫瑰，花头直径 6cm 以上，11 支寓意一心一意。配尤加利叶与牛皮纸包装，附赠手写卡片，同城 2 小时送达。', 1, NOW(), NOW()),
(1002, 10, 102, '香槟玫瑰礼盒 19 支 · 挚爱永存',
 '/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg', '/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg',
 '香槟色玫瑰 19 支，寓意长长久久。方形礼盒 + 缎带包装，花朵饱满无折痕，适合纪念日与求婚场景。', 1, NOW(), NOW()),
(1003, 10, 201, '白百合花束 6 支 · 清雅如初',
 '/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg', '/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg',
 '6 支白色百合含花苞，香气清雅，白色绵纸包裹。可做开业花礼、探望长辈，也可用于家中插花。', 1, NOW(), NOW()),
(1004, 10, 202, '粉百合花束 5 支 · 温柔心事',
 '/api/upload/f9f36324c0534b5290aac3c0a2372de4.jpg', '/api/upload/f9f36324c0534b5290aac3c0a2372de4.jpg',
 '多头粉色百合 5 支，一朵多苞，花量足。粉白渐变，适合送给朋友与恋人，也适合日常家居。', 1, NOW(), NOW()),
(1005, 10, 300, '混色康乃馨 20 支 · 感恩常在',
 '/api/upload/b0667faf1936482bad939c4e6f69a662.jpg', '/api/upload/b0667faf1936482bad939c4e6f69a662.jpg',
 '粉、黄、白三色混搭 20 支康乃馨，花期长达 7-10 天。教师节、母亲节热门款，牛皮纸包装。', 1, NOW(), NOW()),
(1006, 10, 400, '粉郁金香 10 支 · 春日来信',
 '/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg', '/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg',
 '进口粉色郁金香 10 支，花苞饱满，每日换水可保持挺立 5 天以上。白色纸包装，简约高级。', 1, NOW(), NOW()),
(1007, 10, 500, '向日葵 5 支 · 向阳而生',
 '/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg', '/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg',
 '5 支大朵向日葵配尤加利与满天星，元气满满。毕业季、升职祝贺、开业花礼都合适。', 1, NOW(), NOW()),
(1008, 10, 600, '粉色系混搭花盒 · 温柔一整天',
 '/api/upload/659af3171ff04255849a458dc0f610e0.jpg', '/api/upload/659af3171ff04255849a458dc0f610e0.jpg',
 '玫瑰、洋桔梗、绣球与洋甘菊搭配的粉色系花盒，圆形礼盒包装，拎去送人刚好。', 1, NOW(), NOW());

-- ============ 商品 SKU ============
INSERT INTO product_sku (spu_id, spec_name, price, stock, image, create_time, update_time) VALUES
(1001, '11 支 · 标准花束', 129.00, 60, '/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg', NOW(), NOW()),
(1001, '19 支 · 豪华花束', 199.00, 35, '/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg', NOW(), NOW()),
(1002, '19 支 · 礼盒装', 299.00, 40, '/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg', NOW(), NOW()),
(1002, '33 支 · 双层礼盒', 459.00, 12, '/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg', NOW(), NOW()),
(1003, '6 支 · 含花苞', 159.00, 50, '/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg', NOW(), NOW()),
(1003, '10 支 · 加量款', 239.00, 25, '/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg', NOW(), NOW()),
(1004, '5 支 · 多头百合', 169.00, 30, '/api/upload/f9f36324c0534b5290aac3c0a2372de4.jpg', NOW(), NOW()),
(1005, '20 支 · 混色', 99.00, 80, '/api/upload/b0667faf1936482bad939c4e6f69a662.jpg', NOW(), NOW()),
(1005, '30 支 · 混色加量', 139.00, 45, '/api/upload/b0667faf1936482bad939c4e6f69a662.jpg', NOW(), NOW()),
(1006, '10 支 · 粉色', 149.00, 40, '/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg', NOW(), NOW()),
(1006, '20 支 · 粉色', 219.00, 18, '/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg', NOW(), NOW()),
(1007, '5 支 · 标准', 119.00, 55, '/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg', NOW(), NOW()),
(1007, '8 支 · 加量', 169.00, 20, '/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg', NOW(), NOW()),
(1008, '圆形花盒 · 标准', 259.00, 25, '/api/upload/659af3171ff04255849a458dc0f610e0.jpg', NOW(), NOW()),
(1008, '圆形花盒 · 加大', 359.00, 10, '/api/upload/659af3171ff04255849a458dc0f610e0.jpg', NOW(), NOW());

-- ============ 评价（前台展示用，order_id/order_item_id 为演示占位值） ============
INSERT INTO review (order_id, order_item_id, user_id, merchant_id, spu_id, sku_id, rating, content, images, is_anonymous, reply, reply_time, create_time, update_time, is_deleted) VALUES
(9001, 900101, 20, 10, 1001, 11, 5, '玫瑰花头很大，颜色正，包装也很有质感，女朋友很喜欢！骑手两小时就送到了。', NULL, 0, NULL, NULL, '2026-11-20 18:30:00', NOW(), 0),
(9002, 900201, 22, 10, 1001, 12, 5, '19 支的那款，摆在家里特别好看，花很新鲜，叶子也精神。', NULL, 0, '谢谢喜欢，花期记得每天换水剪根哦～', '2026-11-22 10:00:00', '2026-11-21 21:10:00', NOW(), 0),
(9003, 900301, 23, 10, 1001, 11, 4, '整体不错，就是丝带颜色比图片深一点，花材状态很好。', NULL, 0, NULL, NULL, '2026-11-25 12:20:00', NOW(), 0),
(9004, 900401, 20, 10, 1003, 15, 5, '百合很香，花苞第二天就全开了，送给妈妈她特别开心。', NULL, 0, NULL, NULL, '2026-11-18 09:40:00', NOW(), 0),
(9005, 900501, 22, 10, 1003, 16, 4, '十支装很划算，花开得整齐，包装稍简单但性价比高。', NULL, 0, NULL, NULL, '2026-11-26 15:05:00', NOW(), 0),
(9006, 900601, 23, 10, 1004, 17, 5, '多层花瓣很精致，送朋友做生日花束刚刚好。', NULL, 1, NULL, NULL, '2026-11-28 19:15:00', NOW(), 0),
(9007, 900701, 20, 10, 1006, 20, 5, '郁金香粉得很温柔，插在透明瓶里超好看。', NULL, 0, NULL, NULL, '2026-11-29 11:30:00', NOW(), 0),
(9008, 900801, 22, 10, 1007, 22, 3, '向日葵挺大，但有两支花瓣有点压到，希望包装再稳一点。', NULL, 0, '抱歉影响体验，已为你登记补花，下次会加固包装。', '2026-11-30 10:20:00', '2026-11-30 08:50:00', NOW(), 0);


-- ============ 退款 / 售后申请表 ============
CREATE TABLE IF NOT EXISTS `after_sale` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `after_sale_no` varchar(32) NOT NULL COMMENT '售后单号',
  `order_id` bigint NOT NULL,
  `order_no` varchar(32) NOT NULL COMMENT '订单号快照',
  `user_id` bigint NOT NULL,
  `merchant_id` bigint NOT NULL,
  `type` varchar(20) NOT NULL COMMENT 'REFUND_ONLY 仅退款 / RETURN_REFUND 退货退款',
  `reason` varchar(50) NOT NULL COMMENT '申请原因',
  `description` varchar(500) DEFAULT NULL COMMENT '问题描述',
  `images` varchar(500) DEFAULT NULL COMMENT '凭证图，逗号分隔',
  `refund_amount` decimal(10,2) NOT NULL COMMENT '申请退款金额',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/CANCELLED/COMPLETED',
  `handle_remark` varchar(500) DEFAULT NULL COMMENT '处理备注',
  `handle_time` datetime DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_after_sale_no` (`after_sale_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款售后申请';


-- ============ 管理员后台操作日志表 ============
CREATE TABLE IF NOT EXISTS `admin_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `operator_id` bigint NOT NULL COMMENT '操作管理员 ID',
  `operator_name` varchar(64) NOT NULL COMMENT '登录账号快照',
  `operator_nickname` varchar(64) DEFAULT NULL COMMENT '管理员昵称快照',
  `module` varchar(32) NOT NULL COMMENT '业务模块',
  `action` varchar(64) NOT NULL COMMENT '操作动作',
  `request_method` varchar(8) NOT NULL,
  `request_uri` varchar(255) NOT NULL,
  `request_params` text COMMENT '脱敏后的请求参数 JSON',
  `result_status` tinyint NOT NULL DEFAULT '1' COMMENT '1成功 0失败',
  `result_message` varchar(500) DEFAULT NULL COMMENT '结果说明/错误信息',
  `ip` varchar(64) DEFAULT NULL COMMENT '客户端 IP',
  `duration_ms` bigint NOT NULL DEFAULT '0' COMMENT '耗时毫秒',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_operator` (`operator_id`),
  KEY `idx_module` (`module`),
  KEY `idx_result` (`result_status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理员后台操作日志';
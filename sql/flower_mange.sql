-- MySQL dump 10.13  Distrib 8.0.28, for Win64 (x86_64)
--
-- Host: localhost    Database: flower_mange
-- ------------------------------------------------------
-- Server version	8.0.28

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `flower_mange`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `flower_mange` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `flower_mange`;

--
-- Table structure for table `address`
--

DROP TABLE IF EXISTS `address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址 id',
  `user_id` bigint NOT NULL COMMENT '所属顾客',
  `receiver_name` varchar(30) NOT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) NOT NULL COMMENT '收货电话',
  `province` varchar(30) DEFAULT NULL COMMENT '省',
  `city` varchar(30) DEFAULT NULL COMMENT '市',
  `district` varchar(30) DEFAULT NULL COMMENT '区/县',
  `detail_address` varchar(150) NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT '0' COMMENT '是否默认 0否 1是',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收货地址簿';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `address`
--

LOCK TABLES `address` WRITE;
/*!40000 ALTER TABLE `address` DISABLE KEYS */;
INSERT INTO `address` VALUES (21,20,'花小满','13800001234','河南省','鹤壁市','淇滨区','兴鹤大街 88 号 花间集大厦 12 楼 1202',1,'2026-12-03 19:38:56','2026-12-03 20:28:18',0),(23,22,'越权测试','13800007777','河南省','鹤壁市','淇滨区','测试地址 9 号',1,'2026-12-03 20:30:07','2026-12-03 20:30:07',1);
/*!40000 ALTER TABLE `address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin_operation_log`
--

DROP TABLE IF EXISTS `admin_operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `operator_id` bigint NOT NULL COMMENT '操作管理员 ID',
  `operator_name` varchar(64) NOT NULL COMMENT '登录账号快照',
  `operator_nickname` varchar(64) DEFAULT NULL COMMENT '管理员昵称快照',
  `operator_avatar` varchar(500) DEFAULT NULL COMMENT '操作人头像快照',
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
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理员后台操作日志';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_operation_log`
--

LOCK TABLES `admin_operation_log` WRITE;
/*!40000 ALTER TABLE `admin_operation_log` DISABLE KEYS */;
INSERT INTO `admin_operation_log` VALUES (1,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','用户管理','调整用户状态','PUT','/api/admin/user/20/status','{\"status\":\"0\",\"id\":20}',1,'账号已禁用','0:0:0:0:0:0:0:1',13,'2026-12-03 21:23:40',0),(2,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','用户管理','调整用户状态','PUT','/api/admin/user/20/status','{\"status\":\"1\",\"id\":20}',1,'账号已启用','0:0:0:0:0:0:0:1',5,'2026-12-03 21:23:40',0),(3,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','用户管理','调整用户状态','PUT','/api/admin/user/1/status','{\"status\":\"0\",\"id\":1}',0,'用户不存在','0:0:0:0:0:0:0:1',2,'2026-12-03 21:23:40',0),(4,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','订单管理','导出订单','GET','/api/admin/order/export',NULL,1,'操作成功','0:0:0:0:0:0:0:1',569,'2026-12-03 21:23:41',0),(5,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','分类管理','新增分类','POST','/api/admin/category','{\"dto\":{\"parentId\":0,\"name\":\"操作日志验收分类\",\"sort\":0,\"status\":0}}',1,'分类创建成功','0:0:0:0:0:0:0:1',5,'2026-12-03 21:29:22',0),(6,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','分类管理','修改分类','PUT','/api/admin/category','{\"dto\":{\"id\":803,\"parentId\":0,\"name\":\"操作日志验收分类-改名\",\"sort\":1,\"status\":0}}',1,'分类修改成功','0:0:0:0:0:0:0:1',7,'2026-12-03 21:29:22',0),(7,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','分类管理','删除分类','DELETE','/api/admin/category/803','{\"id\":803}',1,'分类删除成功','0:0:0:0:0:0:0:1',11,'2026-12-03 21:29:22',0),(8,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','分类管理','新增分类','POST','/api/admin/category','{\"dto\":{\"parentId\":0,\"name\":\"头像日志验证\",\"sort\":0,\"status\":1}}',1,'分类创建成功','0:0:0:0:0:0:0:1',12,'2026-12-04 17:43:01',0),(9,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','分类管理','删除分类','DELETE','/api/admin/category/804','{\"id\":804}',1,'分类删除成功','0:0:0:0:0:0:0:1',12,'2026-12-04 17:43:17',0),(10,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','公告管理','新增公告','POST','/api/admin/notice','{\"dto\":{\"title\":\"国庆节鲜花配送与售后安排\",\"content\":\"10 月 1 日至 3 日配送正常，售后审核顺延至节后首个工作日。\",\"status\":1}}',1,'公告创建成功','0:0:0:0:0:0:0:1',4,'2026-12-09 21:12:57',0),(11,3,'admin','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','公告管理','删除公告','DELETE','/api/admin/notice/5','{\"id\":5}',1,'公告已删除','0:0:0:0:0:0:0:1',8,'2026-12-09 21:13:37',0);
/*!40000 ALTER TABLE `admin_operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `after_sale`
--

DROP TABLE IF EXISTS `after_sale`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `after_sale` (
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
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款售后申请';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `after_sale`
--

LOCK TABLES `after_sale` WRITE;
/*!40000 ALTER TABLE `after_sale` DISABLE KEYS */;
/*!40000 ALTER TABLE `after_sale` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `banner`
--

DROP TABLE IF EXISTS `banner`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `banner` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) DEFAULT NULL COMMENT '轮播标题（展示在图片上）',
  `image` varchar(255) NOT NULL COMMENT '轮播图片地址',
  `link` varchar(255) DEFAULT NULL COMMENT '跳转链接，可跳商品',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_sort` (`sort`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='首页轮播图';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banner`
--

LOCK TABLES `banner` WRITE;
/*!40000 ALTER TABLE `banner` DISABLE KEYS */;
INSERT INTO `banner` VALUES (3,'挚爱红玫瑰 · 情人节限定','/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg','1001',10,1,'2026-12-09 21:03:23','2026-12-09 21:06:24',0),(4,'香槟玫瑰礼盒 · 挚爱永存','/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg','1002',20,1,'2026-12-09 21:03:23','2026-12-09 21:03:23',0),(5,'向阳而生 · 向日葵花束','/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg','1007',30,1,'2026-12-09 21:03:23','2026-12-09 21:06:24',0);
/*!40000 ALTER TABLE `banner` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户id',
  `sku_id` bigint NOT NULL COMMENT 'sku id',
  `count` int NOT NULL DEFAULT '1' COMMENT '选购数量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_sku` (`user_id`,`sku_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='购物车';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

LOCK TABLES `cart` WRITE;
/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
INSERT INTO `cart` VALUES (3,20,11,1,'2026-12-03 19:37:43','2026-12-09 21:22:56',1),(4,20,26,2,'2026-12-03 19:37:55','2026-12-03 19:47:45',1);
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint DEFAULT '0' COMMENT '父分类ID，0代表一级分类',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序号，越大越靠前',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0禁用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB AUTO_INCREMENT=805 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鲜花分类表（平台统一分类）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (100,0,'玫瑰',1,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(101,100,'红玫瑰',1,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(102,100,'香槟玫瑰',2,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(200,0,'百合',2,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(201,200,'白百合',1,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(202,200,'粉百合',2,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(300,0,'康乃馨',3,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(400,0,'郁金香',4,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(500,0,'向日葵',5,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(600,0,'花束礼盒',6,1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(700,0,'洋桔梗',7,1,'2026-12-03 19:34:10','2026-12-03 19:34:10',0),(800,0,'绣球',8,1,'2026-12-03 19:34:10','2026-12-03 20:21:39',0),(801,0,'测试分类',99,1,'2026-12-03 20:11:33','2026-12-03 20:12:33',1),(802,801,'测试子类改',0,1,'2026-12-03 20:11:43','2026-12-03 20:12:26',1),(803,0,'操作日志验收分类-改名',1,0,'2026-12-03 21:29:22','2026-12-03 21:29:22',1),(804,0,'头像日志验证',0,1,'2026-12-04 17:43:01','2026-12-04 17:43:17',1);
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorite`
--

DROP TABLE IF EXISTS `favorite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户id',
  `target_type` varchar(16) NOT NULL DEFAULT 'SPU' COMMENT '收藏对象类型：SPU 商品 / SHOP 店铺',
  `target_id` bigint NOT NULL COMMENT '收藏对象 ID：SPU 时为商品 ID，SHOP 时为店铺（merchant）ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`,`target_type`,`target_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏（商品 / 店铺）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorite`
--

LOCK TABLES `favorite` WRITE;
/*!40000 ALTER TABLE `favorite` DISABLE KEYS */;
INSERT INTO `favorite` VALUES (3,20,'SPU',1001,'2026-12-09 21:06:19',0),(4,20,'SHOP',10,'2026-12-09 21:11:14',0);
/*!40000 ALTER TABLE `favorite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `merchant`
--

DROP TABLE IF EXISTS `merchant`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `user_id` bigint NOT NULL COMMENT '关联用户id（唯一，一个用户对应一个商家）',
  `shop_name` varchar(100) NOT NULL COMMENT '店铺名称',
  `shop_logo` varchar(500) DEFAULT NULL COMMENT '店铺Logo地址',
  `shop_desc` text COMMENT '店铺简介',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '店铺状态：0停用 1正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商家店铺信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `merchant`
--

LOCK TABLES `merchant` WRITE;
/*!40000 ALTER TABLE `merchant` DISABLE KEYS */;
INSERT INTO `merchant` VALUES (10,21,'城南花店','/api/upload/39d7bdb8fb3f4bb68d8872f69cc72cb2.png','城南老牌花店，主打玫瑰、百合与洋桔梗',1,'2026-12-03 19:09:33','2026-12-04 17:32:12',0),(11,24,'花间小铺',NULL,'小众花材 · 每周上新',1,'2026-12-03 19:33:58','2026-12-03 19:33:58',0);
/*!40000 ALTER TABLE `merchant` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notice`
--

DROP TABLE IF EXISTS `notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL COMMENT '公告标题',
  `content` text NOT NULL COMMENT '公告正文',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0下架 1发布',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公告资讯';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice`
--

LOCK TABLES `notice` WRITE;
/*!40000 ALTER TABLE `notice` DISABLE KEYS */;
INSERT INTO `notice` VALUES (2,'同城 2 小时达配送范围调整','自本周起，同城配送范围扩展至全城主城区，订单满 99 元免配送费；节日高峰期可能出现 30 分钟左右的延迟，敬请谅解。',1,'2026-12-09 21:03:23','2026-12-09 21:03:23',0),(3,'鲜花养护小贴士：怎样让玫瑰多开三天','1. 斜剪 45 度花枝 2cm；2. 每天换水并清洗花瓶；3. 避免阳光直射与空调出风口；4. 水中可加少许保鲜剂。',1,'2026-12-09 21:03:23','2026-12-09 21:03:23',0),(4,'关于售后退款时效的说明','商家同意售后申请后，退款将在 1-3 个工作日内原路退回；若超时未到账，可在订单详情发起售后催办。',1,'2026-12-09 21:03:23','2026-12-09 21:03:23',0),(5,'国庆节鲜花配送与售后安排','10 月 1 日至 3 日配送正常，售后审核顺延至节后首个工作日。',1,'2026-12-09 21:12:57','2026-12-09 21:13:37',1);
/*!40000 ALTER TABLE `notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order`
--

DROP TABLE IF EXISTS `order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) NOT NULL COMMENT '订单编号，唯一，业务号',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `receiver_name` varchar(50) NOT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) NOT NULL COMMENT '收货电话',
  `receiver_address` varchar(255) NOT NULL COMMENT '收货地址',
  `status` varchar(20) NOT NULL DEFAULT 'PAY_WAIT' COMMENT '订单状态：PAY_WAIT/PAID/SHIPPED/FINISHED/CANCEL',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `ship_time` datetime DEFAULT NULL COMMENT '发货时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order`
--

LOCK TABLES `order` WRITE;
/*!40000 ALTER TABLE `order` DISABLE KEYS */;
INSERT INTO `order` VALUES (6,'FL20261203193937937735',20,278.00,'花小满','13800001234','河南省鹤壁市淇滨区兴鹤大街 88 号 花间集大厦 12 楼 1202','FINISHED','2026-12-03 19:39:53','2026-12-03 19:41:21','2026-12-03 19:42:04',NULL,'2026-12-03 19:39:38','2026-12-03 19:42:04',0),(7,'FL20261203193937940831',20,258.00,'花小满','13800001234','河南省鹤壁市淇滨区兴鹤大街 88 号 花间集大厦 12 楼 1202','CANCEL',NULL,NULL,NULL,'2026-12-03 19:42:50','2026-12-03 19:39:38','2026-12-03 19:42:50',0),(8,'FL20261203194745216691',20,139.00,'花小满','13800001234','河南省鹤壁市淇滨区兴鹤大街 88 号 花间集大厦 12 楼 1202','FINISHED','2026-12-03 19:47:46','2026-12-03 19:49:10','2026-12-09 21:24:27',NULL,'2026-12-03 19:47:46','2026-12-09 21:24:27',0),(9,'FL20261209212256071171',20,129.00,'花小满','13800001234','河南省鹤壁市淇滨区兴鹤大街 88 号 花间集大厦 12 楼 1202','FINISHED','2026-12-09 21:22:59','2026-12-09 21:23:52','2026-12-09 21:24:31',NULL,'2026-12-09 21:22:56','2026-12-09 21:24:31',0);
/*!40000 ALTER TABLE `order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_item`
--

DROP TABLE IF EXISTS `order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL COMMENT '订单id',
  `order_no` varchar(32) NOT NULL COMMENT '订单号（冗余，方便查询）',
  `merchant_id` bigint NOT NULL COMMENT '商品所属商家ID',
  `spu_id` bigint NOT NULL COMMENT 'spu',
  `sku_id` bigint NOT NULL COMMENT 'sku',
  `sku_spec_name` varchar(100) NOT NULL COMMENT '规格名称【冗余】',
  `sku_price` decimal(10,2) NOT NULL COMMENT '下单时单价【冗余】',
  `count` int NOT NULL COMMENT '购买数量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单明细';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_item`
--

LOCK TABLES `order_item` WRITE;
/*!40000 ALTER TABLE `order_item` DISABLE KEYS */;
INSERT INTO `order_item` VALUES (6,6,'FL20261203193937937735',11,1009,26,'15 支 · 白紫',139.00,2,'2026-12-03 19:39:38',0),(7,7,'FL20261203193937940831',10,1001,11,'11 支 · 标准花束',129.00,2,'2026-12-03 19:39:38',0),(8,8,'FL20261203194745216691',11,1009,26,'15 支 · 白紫',139.00,1,'2026-12-03 19:47:46',0),(9,9,'FL20261209212256071171',10,1001,11,'11 支 · 标准花束',129.00,1,'2026-12-09 21:22:56',0);
/*!40000 ALTER TABLE `order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_sku`
--

DROP TABLE IF EXISTS `product_sku`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `spu_id` bigint NOT NULL COMMENT '关联SPU id',
  `spec_name` varchar(100) NOT NULL COMMENT '规格名称：例如11支/19支+包装',
  `price` decimal(10,2) NOT NULL COMMENT '售价',
  `stock` int NOT NULL DEFAULT '0' COMMENT '库存数量',
  `image` varchar(255) DEFAULT NULL COMMENT 'sku单独图片',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_spu_id` (`spu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品SKU表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_sku`
--

LOCK TABLES `product_sku` WRITE;
/*!40000 ALTER TABLE `product_sku` DISABLE KEYS */;
INSERT INTO `product_sku` VALUES (11,1001,'11 支 · 标准花束',129.00,59,'/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg','2026-12-03 19:18:25','2026-12-09 21:22:56',0),(12,1001,'19 支 · 豪华花束',199.00,35,'/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(13,1002,'19 支 · 礼盒装',299.00,40,'/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(14,1002,'33 支 · 双层礼盒',459.00,12,'/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(15,1003,'6 支 · 含花苞',159.00,50,'/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(16,1003,'10 支 · 加量款',239.00,25,'/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(17,1004,'5 支 · 多头百合',169.00,30,'/api/upload/f9f36324c0534b5290aac3c0a2372de4.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(18,1005,'20 支 · 混色',99.00,80,'/api/upload/b0667faf1936482bad939c4e6f69a662.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(19,1005,'30 支 · 混色加量',139.00,45,'/api/upload/b0667faf1936482bad939c4e6f69a662.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(20,1006,'10 支 · 粉色',149.00,40,'/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(21,1006,'20 支 · 粉色',219.00,18,'/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(22,1007,'5 支 · 标准',119.00,55,'/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(23,1007,'8 支 · 加量',169.00,20,'/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(24,1008,'圆形花盒 · 标准',259.00,25,'/api/upload/659af3171ff04255849a458dc0f610e0.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(25,1008,'圆形花盒 · 加大',359.00,10,'/api/upload/659af3171ff04255849a458dc0f610e0.jpg','2026-12-03 19:18:25','2026-12-03 19:18:25',0),(26,1009,'15 支 · 白紫',139.00,40,'/api/upload/aff2da149631450e9a02fb01654eed48.jpg','2026-12-03 19:34:10','2026-12-03 19:58:34',0),(27,1009,'25 支 · 白紫加量',199.00,18,'/api/upload/aff2da149631450e9a02fb01654eed48.jpg','2026-12-03 19:34:10','2026-12-03 19:58:34',0),(28,1010,'1 支 · 花球',99.00,30,'/api/upload/961635247e3b4301926588845c3284b9.jpg','2026-12-03 19:34:10','2026-12-03 19:34:10',0),(29,1010,'2 支 · 双花球',179.00,12,'/api/upload/961635247e3b4301926588845c3284b9.jpg','2026-12-03 19:34:10','2026-12-03 19:34:10',0),(30,1009,'33 支 · 豪华装',259.00,6,NULL,'2026-12-03 19:57:00','2026-12-03 19:58:34',1),(31,1011,'5 支 · 迷你装',59.00,10,NULL,'2026-12-03 19:57:16','2026-12-03 19:57:51',1),(32,1011,'10 支 · 标准装',99.00,5,NULL,'2026-12-03 19:57:16','2026-12-03 19:57:51',1);
/*!40000 ALTER TABLE `product_sku` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_spu`
--

DROP TABLE IF EXISTS `product_spu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_spu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL COMMENT '所属商家ID',
  `category_id` bigint NOT NULL COMMENT '所属分类id',
  `name` varchar(100) NOT NULL COMMENT '鲜花名称',
  `main_image` varchar(255) NOT NULL COMMENT '主图',
  `images` text COMMENT '详情图，逗号分隔',
  `description` text COMMENT '商品详情介绍',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '上下架：0下架 1上架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1012 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品SPU表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_spu`
--

LOCK TABLES `product_spu` WRITE;
/*!40000 ALTER TABLE `product_spu` DISABLE KEYS */;
INSERT INTO `product_spu` VALUES (1001,10,101,'红玫瑰 11 支 · 挚爱花束','/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg','/api/upload/253ac89adf9d42c78dbc30d108956ae6.jpg','云南直采 A 级红玫瑰，花头直径 6cm 以上，11 支寓意一心一意。配尤加利叶与牛皮纸包装，附赠手写卡片，同城 2 小时送达。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1002,10,102,'香槟玫瑰礼盒 19 支 · 挚爱永存','/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg','/api/upload/9bfb2396306b4ba6a3fd77084dc0b867.jpg','香槟色玫瑰 19 支，寓意长长久久。方形礼盒 + 缎带包装，花朵饱满无折痕，适合纪念日与求婚场景。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1003,10,201,'白百合花束 6 支 · 清雅如初','/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg','/api/upload/07fb62fce6e148838155d7684e2cbf79.jpg','6 支白色百合含花苞，香气清雅，白色绵纸包裹。可做开业花礼、探望长辈，也可用于家中插花。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1004,10,202,'粉百合花束 5 支 · 温柔心事','/api/upload/f9f36324c0534b5290aac3c0a2372de4.jpg','/api/upload/f9f36324c0534b5290aac3c0a2372de4.jpg','多头粉色百合 5 支，一朵多苞，花量足。粉白渐变，适合送给朋友与恋人，也适合日常家居。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1005,10,300,'混色康乃馨 20 支 · 感恩常在','/api/upload/b0667faf1936482bad939c4e6f69a662.jpg','/api/upload/b0667faf1936482bad939c4e6f69a662.jpg','粉、黄、白三色混搭 20 支康乃馨，花期长达 7-10 天。教师节、母亲节热门款，牛皮纸包装。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1006,10,400,'粉郁金香 10 支 · 春日来信','/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg','/api/upload/f00bd5f2be504482a8507015aa85a33a.jpg','进口粉色郁金香 10 支，花苞饱满，每日换水可保持挺立 5 天以上。白色纸包装，简约高级。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1007,10,500,'向日葵 5 支 · 向阳而生','/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg','/api/upload/aff068bbbe4d49319793e0a6c9d438f9.jpg','5 支大朵向日葵配尤加利与满天星，元气满满。毕业季、升职祝贺、开业花礼都合适。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1008,10,600,'粉色系混搭花盒 · 温柔一整天','/api/upload/659af3171ff04255849a458dc0f610e0.jpg','/api/upload/659af3171ff04255849a458dc0f610e0.jpg','玫瑰、洋桔梗、绣球与洋甘菊搭配的粉色系花盒，圆形礼盒包装，拎去送人刚好。',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(1009,11,700,'洋桔梗花束 15 支 · 白紫渐变','/api/upload/aff2da149631450e9a02fb01654eed48.jpg','/api/upload/aff2da149631450e9a02fb01654eed48.jpg','小众但高级的洋桔梗，白紫渐变花瓣层层叠叠，花语是「真诚不变的爱」。15 支起售，灰紫色包装纸。',1,'2026-12-03 19:34:10','2026-12-03 19:58:34',0),(1010,11,800,'蓝紫绣球 · 一整颗花球','/api/upload/961635247e3b4301926588845c3284b9.jpg','/api/upload/961635247e3b4301926588845c3284b9.jpg','一整颗蓝紫色绣球，花球饱满，适合搭配花束或单独插瓶。花期 5-7 天，注意保持水分。',1,'2026-12-03 19:34:10','2026-12-03 19:34:10',0),(1011,11,700,'测试花束 · 白洋桔梗mini','/api/upload/aff2da149631450e9a02fb01654eed48.jpg','','用于验证新增、上下架与删除的测试商品',1,'2026-12-03 19:57:15','2026-12-03 19:57:51',1);
/*!40000 ALTER TABLE `product_spu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `review`
--

DROP TABLE IF EXISTS `review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL COMMENT '订单 id',
  `order_item_id` bigint NOT NULL COMMENT '订单明细 id（一个明细只能评价一次）',
  `user_id` bigint NOT NULL,
  `merchant_id` bigint NOT NULL,
  `spu_id` bigint NOT NULL,
  `sku_id` bigint NOT NULL,
  `rating` tinyint NOT NULL COMMENT '评分 1-5',
  `content` varchar(500) DEFAULT NULL COMMENT '评价内容',
  `images` varchar(500) DEFAULT NULL COMMENT '晒图，逗号分隔',
  `is_anonymous` tinyint NOT NULL DEFAULT '0' COMMENT '0 实名 1 匿名',
  `reply` varchar(500) DEFAULT NULL COMMENT '商家回复',
  `reply_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_item` (`order_item_id`),
  KEY `idx_spu` (`spu_id`),
  KEY `idx_merchant` (`merchant_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品评价';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `review`
--

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT INTO `review` VALUES (2,9001,900101,20,10,1001,11,5,'玫瑰花头很大，颜色正，包装也很有质感，女朋友很喜欢！骑手两小时就送到了。',NULL,0,NULL,NULL,'2026-11-20 18:30:00','2026-12-03 19:18:25',0),(3,9002,900201,22,10,1001,12,5,'19 支的那款，摆在家里特别好看，花很新鲜，叶子也精神。',NULL,0,'谢谢喜欢，花期记得每天换水剪根哦～','2026-11-22 10:00:00','2026-11-21 21:10:00','2026-12-03 19:18:25',0),(4,9003,900301,23,10,1001,11,4,'整体不错，就是丝带颜色比图片深一点，花材状态很好。',NULL,0,NULL,NULL,'2026-11-25 12:20:00','2026-12-03 19:18:25',0),(5,9004,900401,20,10,1003,15,5,'百合很香，花苞第二天就全开了，送给妈妈她特别开心。',NULL,0,NULL,NULL,'2026-11-18 09:40:00','2026-12-03 19:18:25',0),(6,9005,900501,22,10,1003,16,4,'十支装很划算，花开得整齐，包装稍简单但性价比高。',NULL,0,NULL,NULL,'2026-11-26 15:05:00','2026-12-03 19:18:25',0),(7,9006,900601,23,10,1004,17,5,'多层花瓣很精致，送朋友做生日花束刚刚好。',NULL,1,NULL,NULL,'2026-11-28 19:15:00','2026-12-03 19:18:25',0),(8,9007,900701,20,10,1006,20,5,'郁金香粉得很温柔，插在透明瓶里超好看。',NULL,0,'感谢您的认可，我们会继续用心包好每一束花～','2026-12-03 20:04:22','2026-11-29 11:30:00','2026-12-03 20:04:22',0),(9,9008,900801,22,10,1007,22,3,'向日葵挺大，但有两支花瓣有点压到，希望包装再稳一点。',NULL,0,'抱歉影响体验，已为你登记补花，下次会加固包装。','2026-11-30 10:20:00','2026-11-30 08:50:00','2026-12-03 19:18:25',0);
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号，唯一',
  `password` varchar(100) NOT NULL COMMENT 'BCrypt加密后的密码',
  `token_version` int NOT NULL DEFAULT '0' COMMENT '登录令牌版本，改密后自增使旧token失效',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像地址',
  `role` varchar(20) NOT NULL DEFAULT 'CUSTOMER' COMMENT '角色：CUSTOMER顾客 / MERCHANT商家 / ADMIN管理员',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：0禁用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '0未删除 1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表（顾客、商家账号、管理员）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (3,'admin','$2a$10$EiR20DkXgXe8NVdoGgR9ue8wIOJjFgxeH6Nc8p86yCDESKmI3Tc2e',0,'13800009999','平台管理员','/api/upload/d36d63d8f9cd4478962484ad6bb4607e.png','ADMIN',1,'2026-12-02 23:10:26','2026-12-04 17:37:15',0),(20,'huahua','$2a$10$XjVQ2/kfmzIaC5ZI7s7RB.WPGyQgfQrOMgWhmXRJYgYRscAR9JPw.',12,'13800001234','花小满','/api/upload/2137534c9c3844c6ba49d7561028201d.png','CUSTOMER',1,'2026-12-03 19:08:42','2026-12-04 18:09:13',0),(21,'huadian','$2a$10$K2ppSXMkH8jSOauY4thom.wjOrdcFQUvfQUFINvRsO0gjdkLFPM3K',0,'13900005678','城南花店','/api/upload/60b14cd8d479475a9bb73b551e975bbf.png','MERCHANT',1,'2026-12-03 19:09:33','2026-12-04 17:32:03',0),(22,'linxiaoman','$2a$10$zEfq.zJrnP/wdF8NcqOgpOjz1xQGoXGnyl6oNhqPS8mwpiJiudhwW',0,'13800002222','林小满',NULL,'CUSTOMER',1,'2026-12-03 19:18:25','2026-12-03 20:15:22',0),(23,'shenxinghui','$2a$10$zEfq.zJrnP/wdF8NcqOgpOjz1xQGoXGnyl6oNhqPS8mwpiJiudhwW',0,'13800003333','沈星回',NULL,'CUSTOMER',1,'2026-12-03 19:18:25','2026-12-03 19:18:25',0),(24,'huajian','$2a$10$u98h1RMeopMYjRFKvboFU.xqHs6kpoYGs.1.nCFNKDu6WB3CinKPW',0,'13900006666','花间小铺',NULL,'MERCHANT',1,'2026-12-03 19:33:58','2026-12-03 19:33:58',0);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-09 21:33:17

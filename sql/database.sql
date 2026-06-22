-- MySQL dump 10.13  Distrib 8.0.34, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: db_hospital
-- ------------------------------------------------------
-- Server version	8.0.34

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

CREATE DATABASE IF NOT EXISTS DB_Hospital;
USE DB_Hospital;
--
-- Table structure for table `admin_user`
--

DROP TABLE IF EXISTS `admin_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_user` (
  `a_id` int NOT NULL COMMENT '主键，管理员id（账号）',
  `a_password` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
  `a_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '姓名',
  `a_gender` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
  `a_card` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '证件号码',
  `a_phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `a_email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  PRIMARY KEY (`a_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_user`
--

LOCK TABLES `admin_user` WRITE;
/*!40000 ALTER TABLE `admin_user` DISABLE KEYS */;
INSERT INTO `admin_user` VALUES (232088,'123456','admin','男','00000000000000','11111111111','123@qq.com');
/*!40000 ALTER TABLE `admin_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `announcement`
--

DROP TABLE IF EXISTS `announcement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `announcement` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(255) NOT NULL COMMENT '公告标题',
  `content` text COMMENT '公告内容',
  `publisher_id` int DEFAULT NULL COMMENT '发布者ID',
  `publisher_name` varchar(100) DEFAULT NULL COMMENT '发布者姓名',
  `target_type` varchar(20) DEFAULT 'all' COMMENT '接收对象类型：all-全部，doctor-医生，patient-病人',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `status` int DEFAULT '1' COMMENT '状态：1-正常，0-删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `announcement`
--

LOCK TABLES `announcement` WRITE;
/*!40000 ALTER TABLE `announcement` DISABLE KEYS */;
INSERT INTO `announcement` VALUES (10,'系统维护通知','系统将于本周六凌晨2:00-4:00进行维护，期间系统将无法访问，请提前做好准备。',1,'系统管理员','all','2025-12-25 10:00:00',0),(13,'测试','用例',1,'系统管理员','all','2025-12-28 16:45:00',0),(14,'医疗设备更新','本周将更新部分医疗设备，可能会影响部分科室就诊。',1,'系统管理员','all','2025-12-19 11:15:00',1),(15,'111111111','22222222222',232088,'admin','all','2025-12-27 09:51:38',1);
/*!40000 ALTER TABLE `announcement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `arrange`
--

DROP TABLE IF EXISTS `arrange`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `arrange` (
  `ar_id` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ar_time` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_id` int DEFAULT NULL,
  `total_slots` int DEFAULT '20' COMMENT '总号源数量',
  `remaining_slots` int DEFAULT '20' COMMENT '剩余号源数量',
  PRIMARY KEY (`ar_id`) USING BTREE,
  KEY `arTOd` (`d_id`) USING BTREE,
  CONSTRAINT `arTOd` FOREIGN KEY (`d_id`) REFERENCES `doctor_user` (`d_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `arrange`
--

LOCK TABLES `arrange` WRITE;
/*!40000 ALTER TABLE `arrange` DISABLE KEYS */;
INSERT INTO `arrange` VALUES
('10002025-01-02','2025-01-02',1000,20,20),
('10002025-12-18','2025-12-18',1000,20,20),
('10002025-12-19','2025-12-19',1000,20,20),
('10002025-12-20','2025-12-20',1000,20,20),
('10002025-12-21','2025-12-21',1000,20,19),
('10002025-12-22','2025-12-22',1000,20,20),
('10002025-12-25','2025-12-25',1000,20,19),
('10002025-12-27','2025-12-27',1000,20,18),
('10002025-12-31','2025-12-31',1000,20,20),
('10012025-12-19','2025-12-19',1001,20,20),
('10012025-12-20','2025-12-20',1001,20,20),
('10012025-12-21','2025-12-21',1001,20,19),
('10012025-12-22','2025-12-22',1001,20,20),
('10012025-12-25','2025-12-25',1001,20,19),
('10012025-12-27','2025-12-27',1001,20,18),
('10022025-12-18','2025-12-18',1002,20,20),
('10022025-12-19','2025-12-19',1002,20,20),
('10022025-12-20','2025-12-20',1002,20,20),
('10022025-12-21','2025-12-21',1002,20,20),
('10022025-12-22','2025-12-22',1002,20,20),
('10022025-12-25','2025-12-25',1002,20,19),
('10022025-12-27','2025-12-27',1002,20,19),
('10032025-12-19','2025-12-19',1003,20,20),
('10032025-12-20','2025-12-20',1003,20,20),
('10042025-12-19','2025-12-19',1004,20,20),
('10042025-12-20','2025-12-20',1004,20,20),
('10042025-12-21','2025-12-21',1004,20,20),
('10042025-12-23','2025-12-23',1004,20,20),
('10062025-12-20','2025-12-20',1006,20,20),
('10072025-12-19','2025-12-19',1007,20,20),
('10072025-12-20','2025-12-20',1007,20,20),
('10072025-12-23','2025-12-23',1007,20,20),
('10082025-12-19','2025-12-19',1008,20,20),
('10082025-12-20','2025-12-20',1008,20,20),
('10092025-12-19','2025-12-19',1009,20,20),
('10092025-12-20','2025-12-20',1009,20,20),
('11112025-12-27','2025-12-27',1111,20,20),
('11122025-12-27','2025-12-27',1112,20,18),
('2320882025-12-21','2025-12-21',232088,20,20),
('2320882025-12-25','2025-12-25',232088,20,19),
('2320882025-12-27','2025-12-27',232088,20,20),
('30002025-12-27','2025-12-27',3000,20,20),
('2321892026-06-23','2026-06-23',232189,20,20),
('2321892026-06-24','2026-06-24',232189,20,20),
('2321892026-06-25','2026-06-25',232189,20,20),
('2321892026-06-26','2026-06-26',232189,20,20),
('2321892026-06-27','2026-06-27',232189,20,20),
('2321902026-06-23','2026-06-23',232190,20,20),
('2321902026-06-24','2026-06-24',232190,20,20),
('2321902026-06-25','2026-06-25',232190,20,20),
('2321902026-06-26','2026-06-26',232190,20,20),
('2321902026-06-27','2026-06-27',232190,20,20),
('2321912026-06-23','2026-06-23',232191,20,20),
('2321912026-06-24','2026-06-24',232191,20,20),
('2321912026-06-25','2026-06-25',232191,20,20),
('2321912026-06-26','2026-06-26',232191,20,20),
('2321912026-06-27','2026-06-27',232191,20,20),
('2321922026-06-23','2026-06-23',232192,20,20),
('2321922026-06-24','2026-06-24',232192,20,20),
('2321922026-06-25','2026-06-25',232192,20,20),
('2321922026-06-26','2026-06-26',232192,20,20),
('2321922026-06-27','2026-06-27',232192,20,20),
('2321932026-06-23','2026-06-23',232193,20,20),
('2321932026-06-24','2026-06-24',232193,20,20),
('2321932026-06-25','2026-06-25',232193,20,20),
('2321932026-06-26','2026-06-26',232193,20,20),
('2321932026-06-27','2026-06-27',232193,20,20),
('2321942026-06-23','2026-06-23',232194,20,20),
('2321942026-06-24','2026-06-24',232194,20,20),
('2321942026-06-25','2026-06-25',232194,20,20),
('2321942026-06-26','2026-06-26',232194,20,20),
('2321942026-06-27','2026-06-27',232194,20,20),
('2321952026-06-23','2026-06-23',232195,20,20),
('2321952026-06-24','2026-06-24',232195,20,20),
('2321952026-06-25','2026-06-25',232195,20,20),
('2321952026-06-26','2026-06-26',232195,20,20),
('2321952026-06-27','2026-06-27',232195,20,20),
('2321962026-06-23','2026-06-23',232196,20,20),
('2321962026-06-24','2026-06-24',232196,20,20),
('2321962026-06-25','2026-06-25',232196,20,20),
('2321962026-06-26','2026-06-26',232196,20,20),
('2321962026-06-27','2026-06-27',232196,20,20),
('2321972026-06-23','2026-06-23',232197,20,20),
('2321972026-06-24','2026-06-24',232197,20,20),
('2321972026-06-25','2026-06-25',232197,20,20),
('2321972026-06-26','2026-06-26',232197,20,20),
('2321972026-06-27','2026-06-27',232197,20,20),
('2321982026-06-23','2026-06-23',232198,20,20),
('2321982026-06-24','2026-06-24',232198,20,20),
('2321982026-06-25','2026-06-25',232198,20,20),
('2321982026-06-26','2026-06-26',232198,20,20),
('2321982026-06-27','2026-06-27',232198,20,20),
('2321992026-06-23','2026-06-23',232199,20,20),
('2321992026-06-24','2026-06-24',232199,20,20),
('2321992026-06-25','2026-06-25',232199,20,20),
('2321992026-06-26','2026-06-26',232199,20,20),
('2321992026-06-27','2026-06-27',232199,20,20),
('2322002026-06-23','2026-06-23',232200,20,20),
('2322002026-06-24','2026-06-24',232200,20,20),
('2322002026-06-25','2026-06-25',232200,20,20),
('2322002026-06-26','2026-06-26',232200,20,20),
('2322002026-06-27','2026-06-27',232200,20,20),
('2322012026-06-23','2026-06-23',232201,20,20),
('2322012026-06-24','2026-06-24',232201,20,20),
('2322012026-06-25','2026-06-25',232201,20,20),
('2322012026-06-26','2026-06-26',232201,20,20),
('2322012026-06-27','2026-06-27',232201,20,20),
('2322022026-06-23','2026-06-23',232202,20,20),
('2322022026-06-24','2026-06-24',232202,20,20),
('2322022026-06-25','2026-06-25',232202,20,20),
('2322022026-06-26','2026-06-26',232202,20,20),
('2322022026-06-27','2026-06-27',232202,20,20),
('2322032026-06-23','2026-06-23',232203,20,20),
('2322032026-06-24','2026-06-24',232203,20,20),
('2322032026-06-25','2026-06-25',232203,20,20),
('2322032026-06-26','2026-06-26',232203,20,20),
('2322032026-06-27','2026-06-27',232203,20,20),
('2322042026-06-23','2026-06-23',232204,20,20),
('2322042026-06-24','2026-06-24',232204,20,20),
('2322042026-06-25','2026-06-25',232204,20,20),
('2322042026-06-26','2026-06-26',232204,20,20),
('2322042026-06-27','2026-06-27',232204,20,20),
('2322052026-06-23','2026-06-23',232205,20,20),
('2322052026-06-24','2026-06-24',232205,20,20),
('2322052026-06-25','2026-06-25',232205,20,20),
('2322052026-06-26','2026-06-26',232205,20,20),
('2322052026-06-27','2026-06-27',232205,20,20),
('2322062026-06-23','2026-06-23',232206,20,20),
('2322062026-06-24','2026-06-24',232206,20,20),
('2322062026-06-25','2026-06-25',232206,20,20),
('2322062026-06-26','2026-06-26',232206,20,20),
('2322062026-06-27','2026-06-27',232206,20,20),
('2322072026-06-23','2026-06-23',232207,20,20),
('2322072026-06-24','2026-06-24',232207,20,20),
('2322072026-06-25','2026-06-25',232207,20,20),
('2322072026-06-26','2026-06-26',232207,20,20),
('2322072026-06-27','2026-06-27',232207,20,20),
('2322082026-06-23','2026-06-23',232208,20,20),
('2322082026-06-24','2026-06-24',232208,20,20),
('2322082026-06-25','2026-06-25',232208,20,20),
('2322082026-06-26','2026-06-26',232208,20,20),
('2322082026-06-27','2026-06-27',232208,20,20),
('test_100020251219','2025-12-19',1000,5,5);
/*!40000 ALTER TABLE `arrange` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bed`
--

DROP TABLE IF EXISTS `bed`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bed` (
  `b_id` int NOT NULL,
  `p_id` int DEFAULT NULL,
  `b_state` int DEFAULT NULL,
  `b_start` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_id` int DEFAULT NULL,
  `b_reason` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `version` int DEFAULT NULL,
  PRIMARY KEY (`b_id`) USING BTREE,
  KEY `bTOp` (`p_id`) USING BTREE,
  KEY `bTOd` (`d_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bed`
--

LOCK TABLES `bed` WRITE;
/*!40000 ALTER TABLE `bed` DISABLE KEYS */;
INSERT INTO `bed` VALUES (1,-1,0,NULL,-1,NULL,NULL),(2,-1,0,NULL,-1,NULL,NULL),(3,-1,0,NULL,-1,NULL,NULL),(5,-1,0,NULL,-1,NULL,NULL),(6,-1,0,NULL,-1,NULL,NULL),(13,-1,0,NULL,-1,NULL,NULL),(222,-1,0,NULL,-1,NULL,NULL);
/*!40000 ALTER TABLE `bed` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `checks`
--

DROP TABLE IF EXISTS `checks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `checks` (
  `ch_id` int NOT NULL AUTO_INCREMENT,
  `ch_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ch_price` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`ch_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `checks`
--

LOCK TABLES `checks` WRITE;
/*!40000 ALTER TABLE `checks` DISABLE KEYS */;
INSERT INTO `checks` VALUES (1,'B超11',201.00),(2,'CT',435.00),(3,'核磁共振',653.00),(4,'MRI',534.00),(5,'心电图',634.00),(6,'彩超',213.00),(7,'血常规',434.00),(9,'血糖',434.00),(10,'甲状腺',434.00),(12,'听力',10.00),(27,'肝功能',200.00),(28,'胃消化',500.00);
/*!40000 ALTER TABLE `checks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor_user`
--

DROP TABLE IF EXISTS `doctor_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor_user` (
  `d_id` int NOT NULL,
  `d_password` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_gender` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_card` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_post` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_introduction` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_section` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `d_state` int NOT NULL,
  `d_price` decimal(10,2) DEFAULT NULL,
  `d_people` int DEFAULT NULL,
  `d_star` decimal(10,2) DEFAULT NULL,
  `d_avg_star` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`d_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_user`
--

LOCK TABLES `doctor_user` WRITE;
/*!40000 ALTER TABLE `doctor_user` DISABLE KEYS */;
INSERT INTO `doctor_user` VALUES
                              (232189,'e10adc3949ba59abbe56e057f20f883e','孙医生','女','13511223344','330106198205124471','sun01@qq.com','主治医师','神经内科普通门诊','神经内科',1,25.00,0,0.00,NULL),
                              (232190,'e10adc3949ba59abbe56e057f20f883e','周医生','男','13622334455','330106198306235582','zhou02@163.com','副主任医师','消化内科专家门诊','消化内科',0,88.00,0,0.00,NULL),
                              (232191,'e10adc3949ba59abbe56e057f20f883e','吴医生','女','13733445566','330106198407346693','wu03@gmail.com','主任医师','内分泌科特需门诊','内分泌科',1,168.00,0,0.00,NULL),
                              (232192,'e10adc3949ba59abbe56e057f20f883e','郑医生','男','13844556677','330106198508457704','zheng04@qq.com','主治医师','呼吸科常规诊疗','呼吸与危重症医学科',1,36.00,0,0.00,NULL),
                              (232193,'e10adc3949ba59abbe56e057f20f883e','冯医生','女','13955667788','330106198609568815','feng05@163.com','副主任医师','心血管内科冠心病专科','心血管内科',0,66.00,0,0.00,NULL),
                              (232194,'e10adc3949ba59abbe56e057f20f883e','陈医生','男','15066778899','330106198710679926','chen06@gmail.com','主任医师','妇科肿瘤专科','妇科',1,128.00,0,0.00,NULL),
                              (232195,'e10adc3949ba59abbe56e057f20f883e','褚医生','女','15177889900','330106198811781037','chu07@qq.com','主治医师','儿科儿童常见病','儿科',1,22.00,0,0.00,NULL),
                              (232196,'e10adc3949ba59abbe56e057f20f883e','卫医生','男','15288990011','330106198912892148','wei08@163.com','副主任医师','手足外科创伤修复','手足外科',0,45.00,0,0.00,NULL),
                              (232197,'e10adc3949ba59abbe56e057f20f883e','蒋医生','女','15399001122','330106199013903259','jiang09@gmail.com','主任医师','神经内科疑难杂症','神经内科',1,200.00,0,0.00,NULL),
                              (232198,'e10adc3949ba59abbe56e057f20f883e','沈医生','男','15400112233','330106199114014360','shen10@qq.com','主治医师','消化内科胃肠疾病','消化内科',1,32.00,0,0.00,NULL),
                              (232199,'e10adc3949ba59abbe56e057f20f883e','韩医生','女','15511223344','330106199215125471','han11@163.com','副主任医师','内分泌糖尿病专科','内分泌科',0,78.00,0,0.00,NULL),
                              (232200,'e10adc3949ba59abbe56e057f20f883e','杨医生','男','15622334455','330106199316236582','yang12@gmail.com','主任医师','呼吸科重症诊疗','呼吸与危重症医学科',1,150.00,0,0.00,NULL),
                              (232201,'e10adc3949ba59abbe56e057f20f883e','朱医生','女','15733445566','330106199417347693','zhu13@qq.com','主治医师','心血管高血压门诊','心血管内科',1,28.00,0,0.00,NULL),
                              (232202,'e10adc3949ba59abbe56e057f20f883e','秦医生','男','15844556677','330106199518458704','qin14@163.com','副主任医师','妇科妇科炎症专科','妇科',0,58.00,0,0.00,NULL),
                              (232203,'e10adc3949ba59abbe56e057f20f883e','白医生','女','15955667788','330106199619569815','bai15@gmail.com','主任医师','儿科新生儿专科','儿科',1,98.00,0,0.00,NULL),
                              (232204,'e10adc3949ba59abbe56e057f20f883e','崔医生','男','13066778899','330106199720671926','cui16@qq.com','主治医师','手足外科骨折修复','手足外科',1,30.00,0,0.00,NULL),
                              (232205,'e10adc3949ba59abbe56e057f20f883e','陶医生','女','13177889900','330106199821782037','tao17@163.com','副主任医师','神经内科头痛专科','神经内科',0,62.00,0,0.00,NULL),
                              (232206,'e10adc3949ba59abbe56e057f20f883e','姜医生','男','13288990011','330106199922893148','jiang18@gmail.com','主任医师','消化内科肝胆专科','消化内科',1,188.00,0,0.00,NULL),
                              (232207,'e10adc3949ba59abbe56e057f20f883e','戚医生','女','13399001122','330106200023904259','qi19@qq.com','主治医师','内分泌甲状腺门诊','内分泌科',1,26.00,0,0.00,NULL),
                              (232208,'e10adc3949ba59abbe56e057f20f883e','谢医生','男','13400112233','330106200124015360','xie20@163.com','副主任医师','呼吸科哮喘专科','呼吸与危重症医学科',0,52.00,0,0.00,NULL);
/*!40000 ALTER TABLE `doctor_user` ENABLE KEYS */;
UNLOCK TABLES;


--
-- Table structure for table `drug`
--

DROP TABLE IF EXISTS `drug`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `drug` (
  `dr_id` int NOT NULL AUTO_INCREMENT,
  `dr_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dr_price` decimal(10,2) DEFAULT NULL,
  `dr_number` int DEFAULT NULL,
  `dr_publisher` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dr_unit` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`dr_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10001 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `drug`
--

LOCK TABLES `drug` WRITE;
/*!40000 ALTER TABLE `drug` DISABLE KEYS */;
INSERT INTO `drug` VALUES (1,'青霉素',23.00,199,'国家医药局','袋'),(2,'苯唑西林',11.00,10,'国家医药局','盒'),(3,'氨苄西林',30.00,499,'国家医药局','盒'),(4,'哌拉西林',2.00,6,'国家医药局','盒'),(5,'阿莫西林',13.00,20,'国家医药局','盒'),(6,'头孢唑林',3.00,32,'国家医药局','盒'),(7,'头孢氨苄',4.00,43,'国家医药局','盒'),(9,'阿米卡星',5.00,54,'国家医药局','袋'),(10,'庆大霉素',7.00,63,'国家医药局','袋'),(11,'红霉素',6.00,75,'国家医药局','袋'),(12,'阿奇霉素',54.00,52,'国家医药局','袋'),(13,'克林霉素',65.00,21,'国家医药局','袋'),(14,'复方磺胺甲噁唑',76.00,54,'国家医药局','袋'),(15,'诺氟沙星',65.00,33,'国家医药局','袋'),(16,'左氧氟沙星',76.00,43,'国家医药局','袋'),(102,'13132',13131.00,31,'13131313','袋'),(1111,'1111',1111.00,1000,'11111','袋'),(10000,'1313131',13131.00,31,'13131313','袋');
/*!40000 ALTER TABLE `drug` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `o_id` int NOT NULL AUTO_INCREMENT,
  `p_id` int DEFAULT NULL,
  `d_id` int DEFAULT NULL,
  `o_record` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `o_start` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `o_end` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `o_state` int DEFAULT NULL,
  `o_drug` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `o_check` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `o_total_price` decimal(10,2) DEFAULT NULL,
  `o_price_state` int DEFAULT NULL,
  `o_advice` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`o_id`) USING BTREE,
  KEY `oTOp` (`p_id`) USING BTREE,
  KEY `0TOd` (`d_id`) USING BTREE,
  CONSTRAINT `0TOd` FOREIGN KEY (`d_id`) REFERENCES `doctor_user` (`d_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `oTOp` FOREIGN KEY (`p_id`) REFERENCES `patient_user` (`p_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=211244 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (3846,2000,1001,NULL,'2025-12-27 14:30-15:30',NULL,0,NULL,NULL,NULL,0,NULL),(5680,2000,1000,'测试用例','2025-12-27 14:30-15:30','2025-12-27 14:46:48',1,'青霉素*23(元)*1 氨苄西林*30(元)*1  药物总价53元 ','CT*435(元) 核磁共振*653(元)  项目总价1088元 ',0.00,1,NULL),(9154,2000,1000,'测试用例2','2025-12-27 16:30-17:30','2025-12-27 15:00:23',1,'苯唑西林*11(元)*1  药物总价11元 ','CT*435(元)  项目总价435元 ',0.00,1,NULL);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient_user`
--

DROP TABLE IF EXISTS `patient_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patient_user` (
  `p_id` int NOT NULL,
  `p_password` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_gender` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_card` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_state` int DEFAULT NULL,
  `p_birthday` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `p_age` int DEFAULT NULL,
  PRIMARY KEY (`p_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient_user`
--

LOCK TABLES `patient_user` WRITE;
/*!40000 ALTER TABLE `patient_user` DISABLE KEYS */;
INSERT INTO `patient_user` VALUES
                               (232089,'e10adc3949ba59abbe56e057f20f883e','刘建国','男','13578945612','320105195803122417','liujg@qq.com',1,'1958-03-12',68),
                               (232090,'e10adc3949ba59abbe56e057f20f883e','陈美玲','女','13645127893','330206197507253146','chenml@163.com',1,'1975-07-25',51),
                               (232091,'e10adc3949ba59abbe56e057f20f883e','王浩宇','男','13712369845','340307199211081235','wanghy@gmail.com',1,'1992-11-08',34),
                               (232092,'e10adc3949ba59abbe56e057f20f883e','李欣怡','女','13896325471','350408201005164283','lixy@qq.com',1,'2010-05-16',16),
                               (232093,'e10adc3949ba59abbe56e057f20f883e','赵文博','男','13952147896','360509194609031752','zhaowb@163.com',0,'1946-09-03',80),
                               (232094,'e10adc3949ba59abbe56e057f20f883e','周雨桐','女','15023697415','370610198802143691','zhouyt@gmail.com',1,'1988-02-14',38),
                               (232095,'e10adc3949ba59abbe56e057f20f883e','吴俊峰','男','15178423695','410711200508211346','wujf@qq.com',1,'2005-08-21',21),
                               (232096,'e10adc3949ba59abbe56e057f20f883e','郑淑芬','女','15246987312','420812196904072438','zhengshf@163.com',0,'1969-04-07',57),
                               (232097,'e10adc3949ba59abbe56e057f20f883e','孙嘉豪','男','15397412685','430913199912301574','sunjh@gmail.com',1,'1999-12-30',27),
                               (232098,'e10adc3949ba59abbe56e057f20f883e','高若曦','女','15432698741','440114201806193625','gaorx@qq.com',1,'2018-06-19',8),
                               (232099,'e10adc3949ba59abbe56e057f20f883e','马志强','男','15589362471','450215197201151893','mazq@163.com',0,'1972-01-15',54),
                               (232100,'e10adc3949ba59abbe56e057f20f883e','朱思雅','女','15624789361','460316198510273412','zhusy@gmail.com',1,'1985-10-27',41),
                               (232101,'e10adc3949ba59abbe56e057f20f883e','胡天成','男','15793624871','510417195505091276','hutc@qq.com',1,'1955-05-09',71),
                               (232102,'e10adc3949ba59abbe56e057f20f883e','林晓燕','女','15847936215','520518199403143587','linxy@163.com',0,'1994-03-14',32),
                               (232103,'e10adc3949ba59abbe56e057f20f883e','何子轩','男','15936748291','530619201207261439','hezx@gmail.com',1,'2012-07-26',14),
                               (232104,'e10adc3949ba59abbe56e057f20f883e','测试患者A','男','13800138100',NULL,NULL,0,NULL,NULL),
                               (232105,'e10adc3949ba59abbe56e057f20f883e','测试患者B','女','13800138101',NULL,NULL,0,NULL,NULL),
                               (232106,'e10adc3949ba59abbe56e057f20f883e','江子恒','男','13174692358','610720196308111245','jiangzh@qq.com',1,'1963-08-11',63),
                               (232107,'e10adc3949ba59abbe56e057f20f883e','苏婉清','女','13269741358','620821198202173461','suwq@163.com',1,'1982-02-17',44),
                               (232108,'e10adc3949ba59abbe56e057f20f883e','方浩明','男','13341269758','630922199709041782','fanghm@gmail.com',1,'1997-09-04',29);
/*!40000 ALTER TABLE `patient_user` ENABLE KEYS */;
UNLOCK TABLES;

/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-29  9:52:48

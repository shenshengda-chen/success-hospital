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
INSERT INTO `arrange` VALUES ('10002025-01-02','2025-01-02',1000,20,20),('10002025-12-18','2025-12-18',1000,20,20),('10002025-12-19','2025-12-19',1000,20,20),('10002025-12-20','2025-12-20',1000,20,20),('10002025-12-21','2025-12-21',1000,20,19),('10002025-12-22','2025-12-22',1000,20,20),('10002025-12-25','2025-12-25',1000,20,19),('10002025-12-27','2025-12-27',1000,20,18),('10002025-12-31','2025-12-31',1000,20,20),('10012025-12-19','2025-12-19',1001,20,20),('10012025-12-20','2025-12-20',1001,20,20),('10012025-12-21','2025-12-21',1001,20,19),('10012025-12-22','2025-12-22',1001,20,20),('10012025-12-25','2025-12-25',1001,20,19),('10012025-12-27','2025-12-27',1001,20,18),('10022025-12-18','2025-12-18',1002,20,20),('10022025-12-19','2025-12-19',1002,20,20),('10022025-12-20','2025-12-20',1002,20,20),('10022025-12-21','2025-12-21',1002,20,20),('10022025-12-22','2025-12-22',1002,20,20),('10022025-12-25','2025-12-25',1002,20,19),('10022025-12-27','2025-12-27',1002,20,19),('10032025-12-19','2025-12-19',1003,20,20),('10032025-12-20','2025-12-20',1003,20,20),('10042025-12-19','2025-12-19',1004,20,20),('10042025-12-20','2025-12-20',1004,20,20),('10042025-12-21','2025-12-21',1004,20,20),('10042025-12-23','2025-12-23',1004,20,20),('10062025-12-20','2025-12-20',1006,20,20),('10072025-12-19','2025-12-19',1007,20,20),('10072025-12-20','2025-12-20',1007,20,20),('10072025-12-23','2025-12-23',1007,20,20),('10082025-12-19','2025-12-19',1008,20,20),('10082025-12-20','2025-12-20',1008,20,20),('10092025-12-19','2025-12-19',1009,20,20),('10092025-12-20','2025-12-20',1009,20,20),('11112025-12-27','2025-12-27',1111,20,20),('11122025-12-27','2025-12-27',1112,20,18),('2320882025-12-21','2025-12-21',232088,20,20),('2320882025-12-25','2025-12-25',232088,20,19),('2320882025-12-27','2025-12-27',232088,20,20),('30002025-12-27','2025-12-27',3000,20,20),('test_100020251219','2025-12-19',1000,5,5);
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
INSERT INTO `doctor_user` VALUES (1000,'f7beb1da2fb4007a4e67ac5ec8bed081','张义','男','18762543672','352225177380837645','zhangyi@qq.com','主任医师','神经内科主任医师...222222','神经内科',1,10.00,7,33.00,4.71),(1001,'e10adc3949ba59abbe56e057f20f883e','王医生','男','19872635542','348882988376153789','wang@qq.com','副主任医师','神经内科-副主任医师','神经内科',0,5.00,0,0.00,NULL),(1002,'e10adc3949ba59abbe56e057f20f883e','李医生','男','18627362563','352224827736281','li@gmail.com','主治医生','神经内科-主治医生','神经内科',1,20.00,0,0.00,NULL),(1003,'e10adc3949ba59abbe56e057f20f883e','赵医生','男','18792374621','348882733628236','zhao@163.com','主任医师','内分泌科-主任医师','内分泌科',1,10.00,0,0.00,NULL),(1004,'e10adc3949ba59abbe56e057f20f883e','马医生','男','18562382321','342223947192347','ma@qq.com','主治医生','呼吸科-主治医生','呼吸与危重症医学科',1,50.00,0,0.00,NULL),(1005,'e10adc3949ba59abbe56e057f20f883e','卞医生','男','18676665544','352229833391837463','bian@qq.com','主任医师','消化内科-主人医师','消化内科',1,100.00,0,0.00,NULL),(1006,'e10adc3949ba59abbe56e057f20f883e','廖医生','女','18766623523','352229378782331','liao@qq.com','副主任医师','心血管内科医生','心血管内科',1,10.00,0,0.00,NULL),(1007,'e10adc3949ba59abbe56e057f20f883e','乌医生','男','18723626312','382227392312132','wu@qq.com','主任医师','妇科-主任医师','妇科',0,10.00,0,0.00,NULL),(1008,'e10adc3949ba59abbe56e057f20f883e','田医生','女','19876763231','348887233210237','tian@qq.com','副主任医师','手足外科-副主任','手足外科',1,2.00,0,0.00,NULL),(1009,'e10adc3949ba59abbe56e057f20f883e','苗医生','女','18723776462','387772372313123','miao@163.com','主治医生','儿科-主治医生','儿科',1,30.00,0,0.00,NULL),(1111,'e10adc3949ba59abbe56e057f20f883e','梦奇','男','15930696508','130221200503021234','32128765179@qq.com','主任医师','最好的医生','消化内科',0,1000.00,0,0.00,NULL),(1112,'e10adc3949ba59abbe56e057f20f883e','王医生','男','13049393029','140549300203045068','11@qq.com','副主任医师','测试删除用例。','神经内科',1,1000.00,0,0.00,NULL),(3000,'e10adc3949ba59abbe56e057f20f883e','测试医生','男','13403294098','130643199804025031','3212875179@qq.com','主任医师','测试医生。','消化内科',0,100.00,0,0.00,NULL),(232088,'e10adc3949ba59abbe56e057f20f883e','黄医生','男','15345678904','130532200504075043','3212875179@qq.com','主任医师','最好的一声','神经内科',1,10000.00,0,0.00,NULL);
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
INSERT INTO `patient_user` VALUES (2000,'f7beb1da2fb4007a4e67ac5ec8bed081','徐义','男','15930596059','352227655454361762','xu@qq.com',1,'1960-01-04',65),(2001,'e10adc3949ba59abbe56e057f20f883e','曾先生','男','18766552374','356662733625364','zeng@qq.com',1,'2000-11-03',23),(2002,'e10adc3949ba59abbe56e057f20f883e','张女士','女','18677662374','387772633819283','zhang@163.com',1,'1997-11-05',26),(2003,'e10adc3949ba59abbe56e057f20f883e','杨先生','男','18766256323','353329877638231','yang@qq.com',1,'2023-11-26',0),(2004,'e10adc3949ba59abbe56e057f20f883e','马女士','女','18766235473','376662537482735','ma@qq.com',0,'2017-11-06',6),(2005,'e10adc3949ba59abbe56e057f20f883e','测试患者1','男','13800138000',NULL,NULL,0,NULL,NULL),(2006,'e10adc3949ba59abbe56e057f20f883e','测试患者2','女','13800138001',NULL,NULL,0,NULL,NULL),(2007,'e10adc3949ba59abbe56e057f20f883e','测试患者3','男','13800138002',NULL,NULL,NULL,NULL,NULL),(2024,'e10adc3949ba59abbe56e057f20f883e','测试患者3','男','13800138002',NULL,NULL,NULL,NULL,NULL),(2025,'e10adc3949ba59abbe56e057f20f883e','测试患者1','男','13800138000',NULL,NULL,NULL,NULL,NULL),(2026,'e10adc3949ba59abbe56e057f20f883e','测试患者2','女','13800138001',NULL,NULL,NULL,NULL,NULL),(2100,'f7beb1da2fb4007a4e67ac5ec8bed081','测试患者','男','13030490930','130534200304023043','q@qq.com',0,'2000-05-08',25),(232088,'e10adc3949ba59abbe56e057f20f883e','123','男','13530456098','240321200403021203','3212875170@qq.com',1,'1960-01-04',65);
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

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int(11) NOT NULL COMMENT '安装等级',
  `version` varchar(50) DEFAULT NULL COMMENT '版本号',
  `description` varchar(200) NOT NULL COMMENT '描述',
  `type` varchar(20) NOT NULL COMMENT '类型',
  `script` varchar(1000) NOT NULL COMMENT '脚本',
  `checksum` int(11) DEFAULT NULL COMMENT 'checksum',
  `installed_by` varchar(100) NOT NULL ,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int(11) NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`) USING BTREE,
  KEY `flyway_schema_history_s_idx` (`success`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;
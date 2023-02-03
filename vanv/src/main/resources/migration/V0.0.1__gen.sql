-- MySQL dump 10.19  Distrib 10.3.36-MariaDB, for debian-linux-gnu (x86_64)
--
-- Host: 192.168.0.31    Database: xulong
-- ------------------------------------------------------
-- Server version	5.7.22

--
-- Table structure for table `gen_table`
--

DROP TABLE IF EXISTS `gen_table`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `gen_table` (
  `table_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_name` varchar(200) DEFAULT '' COMMENT '表名称',
  `table_comment` varchar(500) DEFAULT '' COMMENT '表描述',
  `sub_table_name` varchar(64) DEFAULT NULL COMMENT '关联子表的表名',
  `sub_table_fk_name` varchar(64) DEFAULT NULL COMMENT '子表关联的外键名',
  `class_name` varchar(100) DEFAULT '' COMMENT '实体类名称',
  `tpl_category` varchar(200) DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
  `package_name` varchar(100) DEFAULT NULL COMMENT '生成包路径',
  `module_name` varchar(30) DEFAULT NULL COMMENT '生成模块名',
  `business_name` varchar(30) DEFAULT NULL COMMENT '生成业务名',
  `function_name` varchar(50) DEFAULT NULL COMMENT '生成功能名',
  `function_author` varchar(50) DEFAULT NULL COMMENT '生成功能作者',
  `gen_type` char(1) DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  `gen_path` varchar(200) DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  `options` varchar(1000) DEFAULT NULL COMMENT '其它生成选项',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`table_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='代码生成业务表';
/*!40101 SET character_set_client = @saved_cs_client */;

INSERT INTO gen_table (table_name,table_comment,sub_table_name,sub_table_fk_name,class_name,tpl_category,package_name,module_name,business_name,function_name,function_author,gen_type,gen_path,`options`,create_by,create_time,update_by,update_time,remark) VALUES
	 ('ept_goods','商品管理',NULL,NULL,'EptGoods','crud','com.vanvov.modules.goods.goods','goods','goods','商品','vanv','0','/','{"parentMenuId":"2006"}','dev','2021-09-30 09:59:24','super_xl','2022-12-23 16:47:22',NULL),
	 ('ept_goods_field','商品字段管理',NULL,NULL,'EptGoodsField','crud','com.vanvov.modules.goods.field','goods','field','商品字段','vanv','0','/','{"parentMenuId":"2006"}','dev','2021-09-30 09:59:25','dev','2021-10-09 09:59:35',NULL),
	 ('ept_price_tag','价签管理','','','EptPriceTag','crud','com.vanvov.modules.priceTag','priceTag','priceTag','价签','vanv','0','/','{"parentMenuId":"2061"}','dev','2021-09-30 09:59:25','super_xl','2022-12-23 09:29:01',NULL),
	 ('ept_station','基站管理',NULL,NULL,'EptStation','crud','com.vanvov.modules.station','station','station','基站','vanv','0','/','{}','dev','2021-09-30 09:59:25','super_xl','2022-12-29 17:57:01',NULL),
	 ('ept_send_queue','下发队列',NULL,NULL,'EptSendQueue','crud','com.vanvov.modules.sendqueue','sendqueue','sendqueue','下发队列','vanv','0','/','{}','dev','2021-10-12 13:58:26','super_xl','2022-12-22 16:35:50',NULL),
	 ('ept_goods_expand','商品扩展信息',NULL,NULL,'EptGoodsExpand','crud','com.vanvov.modules.goods.expand','goods','expand','商品扩展属性','vanv','0','/','{}','dev','2021-10-18 09:13:04','dev','2021-10-18 09:25:37',NULL),
	 ('ept_store','门店管理系统',NULL,NULL,'EptStore','crud','com.vanvov.modules.store','store','store','门店','vanv','0','/','{"parentMenuId":"2071"}','dev','2022-08-10 10:06:23','super_xl','2023-01-09 12:20:46',''),
	 ('ept_resolution','价签尺寸管理',NULL,NULL,'EptResolution','crud','com.vanvov.modules.resolution','resolution','resolution','尺寸','vanv','0','/','{"parentMenuId":"2061"}','dev','2022-09-23 16:03:34','dev','2022-10-14 15:23:15',''),
	 ('ept_template','模板管理',NULL,NULL,'EptTemplate','crud','com.vanvov.modules.template','template','template','模版','vanv','0','/','{}','dev','2022-08-30 11:59:51','dev','2022-08-30 11:59:51',NULL);

--
-- Table structure for table `gen_table_column`
--

DROP TABLE IF EXISTS `gen_table_column`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `gen_table_column` (
  `column_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_id` varchar(64) DEFAULT NULL COMMENT '归属表编号',
  `column_name` varchar(200) DEFAULT NULL COMMENT '列名称',
  `column_comment` varchar(500) DEFAULT NULL COMMENT '列描述',
  `column_type` varchar(100) DEFAULT NULL COMMENT '列类型',
  `java_type` varchar(500) DEFAULT NULL COMMENT 'JAVA类型',
  `java_field` varchar(200) DEFAULT NULL COMMENT 'JAVA字段名',
  `is_pk` char(1) DEFAULT NULL COMMENT '是否主键（1是）',
  `is_increment` char(1) DEFAULT NULL COMMENT '是否自增（1是）',
  `is_required` char(1) DEFAULT NULL COMMENT '是否必填（1是）',
  `is_insert` char(1) DEFAULT NULL COMMENT '是否为插入字段（1是）',
  `is_edit` char(1) DEFAULT NULL COMMENT '是否编辑字段（1是）',
  `is_list` char(1) DEFAULT NULL COMMENT '是否列表字段（1是）',
  `is_query` char(1) DEFAULT NULL COMMENT '是否查询字段（1是）',
  `query_type` varchar(200) DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
  `html_type` varchar(200) DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  `dict_type` varchar(200) DEFAULT '' COMMENT '字典类型',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`column_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=189 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='代码生成业务表字段';
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

-- Dump completed on 2023-01-31 11:56:32

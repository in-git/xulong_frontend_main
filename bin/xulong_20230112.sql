-- MySQL dump 10.13  Distrib 5.7.40, for Win64 (x86_64)
--
-- Host: localhost    Database: xulong_dev
-- ------------------------------------------------------
-- Server version	8.0.19

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `ept_goods`
--

DROP TABLE IF EXISTS `ept_goods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_goods`
(
    `goods_id`      bigint        DEFAULT NULL,
    `goods_name`    varchar(100)  DEFAULT NULL,
    `bar_code`      varchar(100)  DEFAULT NULL,
    `sales_unit`    varchar(2)    DEFAULT NULL,
    `retail_price`  decimal(6, 2) DEFAULT NULL,
    `member_price`  decimal(6, 2) DEFAULT NULL,
    `sale_price`    decimal(6, 2) DEFAULT NULL,
    `qrcode_url`    varchar(100)  DEFAULT NULL,
    `refresh_times` int           DEFAULT NULL,
    `goods_photo`   varchar(200)  DEFAULT NULL,
    `del_flag`      char(1)       DEFAULT NULL,
    `dept_id`       bigint        DEFAULT NULL,
    `create_by`     varchar(64)   DEFAULT NULL,
    `create_time`   datetime      DEFAULT NULL,
    `update_by`     varchar(64)   DEFAULT NULL,
    `update_time`   datetime      DEFAULT NULL,
    PRIMARY KEY (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_goods`
--

LOCK
TABLES `ept_goods` WRITE;
/*!40000 ALTER TABLE `ept_goods` DISABLE KEYS */;
/*!40000 ALTER TABLE `ept_goods` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_goods_expand`
--

DROP TABLE IF EXISTS `ept_goods_expand`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_goods_expand`
(
    `expand_id` bigint      DEFAULT NULL,
    `goods_id`  bigint      DEFAULT NULL,
    `field_id`  bigint      DEFAULT NULL,
    `value`     varchar(50) DEFAULT NULL,
    PRIMARY KEY (`expand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_goods_expand`
--

LOCK
TABLES `ept_goods_expand` WRITE;
/*!40000 ALTER TABLE `ept_goods_expand` DISABLE KEYS */;
/*!40000 ALTER TABLE `ept_goods_expand` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_goods_field`
--

DROP TABLE IF EXISTS `ept_goods_field`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_goods_field`
(
    `field_id`    bigint NOT NULL COMMENT 'Id',
    `field_code`  varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT NULL COMMENT '字段code',
    `field_name`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '字段名',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '使用状态（0正常 1停用）',
    `is_del`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT 'Y' COMMENT '可删除（N代表不可删 Y代表可删）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT NULL COMMENT '创建者',
    `create_time` datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT NULL COMMENT '更新者',
    `update_time` datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`field_id`) USING BTREE,
    UNIQUE KEY `AK_field_code` (`field_code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='商品字段管理';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_goods_field`
--

LOCK
TABLES `ept_goods_field` WRITE;
/*!40000 ALTER TABLE `ept_goods_field` DISABLE KEYS */;
INSERT INTO `ept_goods_field`
VALUES (1446663589279690753, 'barCode', '条形码', '0', 'N', 'dev', '2021-10-09 10:27:32', 'dev', '2021-10-09 11:42:56',
        '默认字段'),
       (1446682477056880642, 'goodsName', '商品名称', '0', 'N', 'dev', '2021-10-09 11:42:35', NULL, NULL, '默认字段'),
       (1446682826434015233, 'salesUnit', '计价单位', '0', 'N', 'dev', '2021-10-09 11:43:59', NULL, NULL, '默认字段'),
       (1446682932340191233, 'retailPrice', '零售价', '0', 'N', 'dev', '2021-10-09 11:44:24', NULL, NULL, '默认字段'),
       (1446683043334057985, 'memberPrice', '会员价', '0', 'N', 'dev', '2021-10-09 11:44:50', NULL, NULL, '默认字段'),
       (1446683228520968194, 'salePrice', '促销价', '0', 'N', 'dev', '2021-10-09 11:45:34', NULL, NULL, '默认字段'),
       (1446683319625445378, 'qrcodeUrl', '二维码URL', '0', 'N', 'dev', '2021-10-09 11:45:56', NULL, NULL, '默认字段');
/*!40000 ALTER TABLE `ept_goods_field` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_price_tag`
--

DROP TABLE IF EXISTS `ept_price_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_price_tag`
(
    `tag_id`           bigint       DEFAULT NULL,
    `tag_code`         varchar(20)  DEFAULT NULL,
    `goods_id`         bigint       DEFAULT NULL,
    `template_id`      bigint       DEFAULT NULL,
    `mac`              varchar(50)  DEFAULT NULL,
    `tag_resolution`   bigint       DEFAULT NULL,
    `tag_color`        varchar(15)  DEFAULT NULL,
    `tag_model`        varchar(20)  DEFAULT NULL,
    `station_id`       bigint       DEFAULT NULL,
    `rssi`             tinyint unsigned DEFAULT NULL,
    `binding_time`     datetime     DEFAULT NULL,
    `last_update_time` datetime     DEFAULT NULL,
    `last_online_time` datetime     DEFAULT NULL,
    `status`           char(1)      DEFAULT NULL,
    `img_src`          varchar(200) DEFAULT NULL,
    `refresh_times`    int          DEFAULT NULL,
    `centigrade`       float        DEFAULT NULL,
    `soc`              float        DEFAULT NULL,
    `dept_id`          bigint       DEFAULT NULL,
    `remark`           varchar(50)  DEFAULT NULL,
    `create_by`        varchar(64)  DEFAULT NULL,
    `create_time`      datetime     DEFAULT NULL,
    `update_by`        varchar(64)  DEFAULT NULL,
    `update_time`      datetime     DEFAULT NULL,
    PRIMARY KEY (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_price_tag`
--

LOCK
TABLES `ept_price_tag` WRITE;
/*!40000 ALTER TABLE `ept_price_tag` DISABLE KEYS */;
/*!40000 ALTER TABLE `ept_price_tag` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_resolution`
--

DROP TABLE IF EXISTS `ept_resolution`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_resolution`
(
    `resolution_id` bigint      DEFAULT NULL,
    `width`         smallint    DEFAULT NULL,
    `height`        smallint    DEFAULT NULL,
    `dpi`           smallint    DEFAULT NULL,
    `scale`         float       DEFAULT NULL,
    `description`   varchar(50) DEFAULT NULL,
    `to_rotate`     tinyint     DEFAULT NULL,
    `create_by`     varchar(64) DEFAULT NULL,
    `create_time`   datetime    DEFAULT NULL,
    `update_by`     varchar(64) DEFAULT NULL,
    `update_time`   datetime    DEFAULT NULL,
    PRIMARY KEY (`resolution_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_resolution`
--

LOCK
TABLES `ept_resolution` WRITE;
/*!40000 ALTER TABLE `ept_resolution` DISABLE KEYS */;
INSERT INTO `ept_resolution`
VALUES (1580814846643662850, 296, 128, 300, 1.5, '2.9寸', 1, 'dev', '2022-10-14 14:56:44', 'dev', '2022-12-05 12:38:47'),
       (1593127636118802434, 250, 122, 130, 1.5, '2.13寸', 1, 'dev', '2022-11-17 14:23:22', 'dev',
        '2022-11-18 08:53:33');
/*!40000 ALTER TABLE `ept_resolution` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_send_queue`
--

DROP TABLE IF EXISTS `ept_send_queue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_send_queue`
(
    `queue_id`       bigint        DEFAULT NULL,
    `tag_code`       varchar(20)   DEFAULT NULL,
    `tag_resolution` bigint        DEFAULT NULL,
    `goods_id`       bigint        DEFAULT NULL,
    `goods_name`     varchar(100)  DEFAULT NULL,
    `bar_code`       varchar(100)  DEFAULT NULL,
    `retail_price`   decimal(6, 2) DEFAULT NULL,
    `station_num`    varchar(15)   DEFAULT NULL,
    `send_time`      datetime      DEFAULT NULL,
    `retry_times`    tinyint       DEFAULT NULL,
    `done_time`      datetime      DEFAULT NULL,
    `status`         char(1)       DEFAULT NULL,
    `packet_sn`      int           DEFAULT NULL,
    `dept_id`        bigint        DEFAULT NULL,
    `create_by`      varchar(64)   DEFAULT NULL,
    `create_time`    datetime      DEFAULT NULL,
    `update_by`      varchar(64)   DEFAULT NULL,
    `update_time`    datetime      DEFAULT NULL,
    PRIMARY KEY (`queue_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_send_queue`
--

LOCK
TABLES `ept_send_queue` WRITE;
/*!40000 ALTER TABLE `ept_send_queue` DISABLE KEYS */;
/*!40000 ALTER TABLE `ept_send_queue` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_station`
--

DROP TABLE IF EXISTS `ept_station`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_station`
(
    `station_id`   bigint       DEFAULT NULL,
    `station_num`  varchar(15)  DEFAULT NULL,
    `station_name` varchar(80)  DEFAULT NULL,
    `station_ip`   varchar(128) DEFAULT NULL,
    `mac`          varchar(50)  DEFAULT NULL,
    `status`       char(1)      DEFAULT NULL,
    `range_tag`    smallint     DEFAULT NULL,
    `send_times`   int          DEFAULT NULL,
    `dept_id`      bigint       DEFAULT NULL,
    `create_by`    varchar(64)  DEFAULT NULL,
    `create_time`  datetime     DEFAULT NULL,
    `update_by`    varchar(64)  DEFAULT NULL,
    `update_time`  datetime     DEFAULT NULL,
    PRIMARY KEY (`station_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_station`
--

LOCK
TABLES `ept_station` WRITE;
/*!40000 ALTER TABLE `ept_station` DISABLE KEYS */;
/*!40000 ALTER TABLE `ept_station` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_store`
--

DROP TABLE IF EXISTS `ept_store`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_store`
(
    `id`              bigint       DEFAULT NULL,
    `parent_id`       bigint       DEFAULT NULL,
    `store_name`      varchar(100) DEFAULT NULL,
    `store_manager`   varchar(20)  DEFAULT NULL,
    `telephone`       varchar(11)  DEFAULT NULL,
    `equipment_count` int          DEFAULT NULL,
    `create_time`     datetime     DEFAULT NULL,
    `update_time`     datetime     DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_store`
--

LOCK
TABLES `ept_store` WRITE;
/*!40000 ALTER TABLE `ept_store` DISABLE KEYS */;
INSERT INTO `ept_store`
VALUES (1, 0, '广州总店', 'EPT@2022', '13012345678', 0, '2022-12-29 15:20:55', '2022-12-29 15:20:55'),
       (1608743793750626305, 1, '广州黄埔分店', '小白', '13012345679', 10, '2022-12-30 16:36:24', '2022-12-30 16:55:19');
/*!40000 ALTER TABLE `ept_store` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `ept_template`
--

DROP TABLE IF EXISTS `ept_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ept_template`
(
    `template_id`         bigint       DEFAULT NULL,
    `template_code`       char(1)      DEFAULT NULL,
    `auto_num`            int          DEFAULT NULL,
    `template_name`       varchar(20)  DEFAULT NULL,
    `template_resolution` bigint       DEFAULT NULL,
    `template_color`      varchar(5)   DEFAULT NULL,
    `template_status`     char(1)      DEFAULT NULL,
    `template_data`       longtext     DEFAULT NULL,
    `scale`               float        DEFAULT NULL,
    `img_src`             varchar(150) DEFAULT NULL,
    `dept_id`             bigint       DEFAULT NULL,
    `create_by`           varchar(64)  DEFAULT NULL,
    `create_time`         datetime     DEFAULT NULL,
    `update_by`           varchar(64)  DEFAULT NULL,
    `update_time`         datetime     DEFAULT NULL,
    PRIMARY KEY (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ept_template`
--

LOCK
TABLES `ept_template` WRITE;
/*!40000 ALTER TABLE `ept_template` DISABLE KEYS */;
/*!40000 ALTER TABLE `ept_template` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `flyway_schema_history`
(
    `installed_rank` int           NOT NULL,
    `version`        varchar(50)            DEFAULT NULL,
    `description`    varchar(200)  NOT NULL,
    `type`           varchar(20)   NOT NULL,
    `script`         varchar(1000) NOT NULL,
    `checksum`       int                    DEFAULT NULL,
    `installed_by`   varchar(100)  NOT NULL,
    `installed_on`   timestamp     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `execution_time` int           NOT NULL,
    `success`        tinyint(1) NOT NULL,
    PRIMARY KEY (`installed_rank`),
    KEY              `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK
TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history`
VALUES (1, '1', '<< Flyway Baseline >>', 'BASELINE', '<< Flyway Baseline >>', NULL, 'root', '2023-01-10 03:00:18', 0,
        1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `gen_table`
--

DROP TABLE IF EXISTS `gen_table`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `gen_table`
(
    `table_id`          bigint        DEFAULT NULL,
    `table_name`        varchar(200)  DEFAULT NULL,
    `table_comment`     varchar(500)  DEFAULT NULL,
    `sub_table_name`    varchar(64)   DEFAULT NULL,
    `sub_table_fk_name` varchar(64)   DEFAULT NULL,
    `class_name`        varchar(100)  DEFAULT NULL,
    `tpl_category`      varchar(200)  DEFAULT NULL,
    `package_name`      varchar(100)  DEFAULT NULL,
    `module_name`       varchar(30)   DEFAULT NULL,
    `business_name`     varchar(30)   DEFAULT NULL,
    `function_name`     varchar(50)   DEFAULT NULL,
    `function_author`   varchar(50)   DEFAULT NULL,
    `gen_type`          char(1)       DEFAULT NULL,
    `gen_path`          varchar(200)  DEFAULT NULL,
    `options`           varchar(1000) DEFAULT NULL,
    `create_by`         varchar(64)   DEFAULT NULL,
    `create_time`       datetime      DEFAULT NULL,
    `update_by`         varchar(64)   DEFAULT NULL,
    `update_time`       datetime      DEFAULT NULL,
    `remark`            varchar(500)  DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gen_table`
--

LOCK
TABLES `gen_table` WRITE;
/*!40000 ALTER TABLE `gen_table` DISABLE KEYS */;
INSERT INTO `gen_table`
VALUES (1, 'ept_goods', '商品管理', NULL, NULL, 'EptGoods', 'crud', 'com.vanvov.modules.goods.goods', 'goods', 'goods',
        '商品', 'vanv', '0', '/', '{\"parentMenuId\":\"2006\"}', 'dev', '2021-09-30 09:59:24', 'super_xl',
        '2022-12-23 16:47:22', NULL),
       (2, 'ept_goods_field', '商品字段管理', NULL, NULL, 'EptGoodsField', 'crud', 'com.vanvov.modules.goods.field', 'goods',
        'field', '商品字段', 'vanv', '0', '/', '{\"parentMenuId\":\"2006\"}', 'dev', '2021-09-30 09:59:25', 'dev',
        '2021-10-09 09:59:35', NULL),
       (3, 'ept_price_tag', '价签管理', '', '', 'EptPriceTag', 'crud', 'com.vanvov.modules.priceTag', 'priceTag',
        'priceTag', '价签', 'vanv', '0', '/', '{\"parentMenuId\":\"2061\"}', 'dev', '2021-09-30 09:59:25', 'super_xl',
        '2022-12-23 09:29:01', NULL),
       (5, 'ept_station', '基站管理', NULL, NULL, 'EptStation', 'crud', 'com.vanvov.modules.station', 'station', 'station',
        '基站', 'vanv', '0', '/', '{}', 'dev', '2021-09-30 09:59:25', 'super_xl', '2022-12-29 17:57:01', NULL),
       (6, 'ept_send_queue', '下发队列', NULL, NULL, 'EptSendQueue', 'crud', 'com.vanvov.modules.sendqueue', 'sendqueue',
        'sendqueue', '下发队列', 'vanv', '0', '/', '{}', 'dev', '2021-10-12 13:58:26', 'super_xl', '2022-12-22 16:35:50',
        NULL),
       (7, 'ept_goods_expand', '商品扩展信息', NULL, NULL, 'EptGoodsExpand', 'crud', 'com.vanvov.modules.goods.expand',
        'goods', 'expand', '商品扩展属性', 'vanv', '0', '/', '{}', 'dev', '2021-10-18 09:13:04', 'dev', '2021-10-18 09:25:37',
        NULL),
       (8, 'ept_store', '门店管理系统', NULL, NULL, 'EptStore', 'crud', 'com.vanvov.modules.store', 'store', 'store', '门店',
        'vanv', '0', '/', '{\"parentMenuId\":\"2071\"}', 'dev', '2022-08-10 10:06:23', 'super_xl',
        '2023-01-09 12:20:46', ''),
       (10, 'ept_resolution', '价签尺寸管理', NULL, NULL, 'EptResolution', 'crud', 'com.vanvov.modules.resolution',
        'resolution', 'resolution', '尺寸', 'vanv', '0', '/', '{\"parentMenuId\":\"2061\"}', 'dev', '2022-09-23 16:03:34',
        'dev', '2022-10-14 15:23:15', ''),
       (11, 'ept_template', '模板管理', NULL, NULL, 'EptTemplate', 'crud', 'com.vanvov.modules.template', 'template',
        'template', '模版', 'vanv', '0', '/', '{}', 'dev', '2022-08-30 11:59:51', 'dev', '2022-08-30 11:59:51', NULL),
       (12, 'ept_warehouse', '仓库', NULL, NULL, 'EptWarehouse', 'crud', 'com.vanvov.modules.warehouse', 'warehouse',
        'warehouse', '仓库', 'vanv', '0', '/', '{}', 'dev', '2022-10-11 15:35:14', 'dev', '2022-10-11 15:35:14', NULL);
/*!40000 ALTER TABLE `gen_table` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `gen_table_column`
--

DROP TABLE IF EXISTS `gen_table_column`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `gen_table_column`
(
    `column_id`      bigint       DEFAULT NULL,
    `table_id`       varchar(64)  DEFAULT NULL,
    `column_name`    varchar(200) DEFAULT NULL,
    `column_comment` varchar(500) DEFAULT NULL,
    `column_type`    varchar(100) DEFAULT NULL,
    `java_type`      varchar(500) DEFAULT NULL,
    `java_field`     varchar(200) DEFAULT NULL,
    `is_pk`          char(1)      DEFAULT NULL,
    `is_increment`   char(1)      DEFAULT NULL,
    `is_required`    char(1)      DEFAULT NULL,
    `is_insert`      char(1)      DEFAULT NULL,
    `is_edit`        char(1)      DEFAULT NULL,
    `is_list`        char(1)      DEFAULT NULL,
    `is_query`       char(1)      DEFAULT NULL,
    `query_type`     varchar(200) DEFAULT NULL,
    `html_type`      varchar(200) DEFAULT NULL,
    `dict_type`      varchar(200) DEFAULT NULL,
    `sort`           int          DEFAULT NULL,
    `create_by`      varchar(64)  DEFAULT NULL,
    `create_time`    datetime     DEFAULT NULL,
    `update_by`      varchar(64)  DEFAULT NULL,
    `update_time`    datetime     DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gen_table_column`
--

LOCK
TABLES `gen_table_column` WRITE;
/*!40000 ALTER TABLE `gen_table_column` DISABLE KEYS */;
INSERT INTO `gen_table_column`
VALUES (1, '1', 'goods_id', '商品Id', 'bigint(20)', 'Long', 'goodsId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (2, '1', 'goods_name', '商品名称', 'varchar(100)', 'String', 'goodsName', '0', '0', NULL, '1', '1', '1', '1', 'LIKE',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (3, '1', 'bar_code', '条形码', 'varchar(100)', 'String', 'barCode', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (4, '1', 'sales_unit', '计价单位', 'varchar(2)', 'String', 'salesUnit', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (5, '1', 'retail_price', '零售价', 'decimal(6,2)', 'BigDecimal', 'retailPrice', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'input', '', 5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (6, '1', 'member_price', '会员价', 'decimal(6,2)', 'BigDecimal', 'memberPrice', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'input', '', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (7, '1', 'sale_price', '促销价', 'decimal(6,2)', 'BigDecimal', 'salePrice', '0', '0', NULL, '1', '1', '1', NULL,
        'EQ', 'input', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (8, '1', 'qrcode_url', '二维码URL', 'varchar(100)', 'String', 'qrcodeUrl', '0', '0', NULL, '1', '1', '1', NULL,
        'EQ', 'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (9, '1', 'refresh_times', '刷新次数', 'int(11)', 'Long', 'refreshTimes', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (12, '1', 'del_flag', '删除标志（0代表存在 2代表删除）', 'char(1)', 'String', 'delFlag', '0', '0', NULL, NULL, NULL, NULL,
        NULL, 'EQ', 'input', '', 12, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (13, '1', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 13, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (14, '1', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'datetime', '', 14, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (15, '1', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 15, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (16, '1', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 16, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03'),
       (17, '2', 'field_id', 'Id', 'bigint(20)', 'Long', 'fieldId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (18, '2', 'field_code', '字段code', 'varchar(50)', 'String', 'fieldCode', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (19, '2', 'field_name', '字段名', 'varchar(100)', 'String', 'fieldName', '0', '0', NULL, '1', '1', '1', '1', 'LIKE',
        'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (20, '2', 'status', '帐号状态（0正常 1停用）', 'char(1)', 'String', 'status', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ',
        'radio', '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (21, '2', 'is_del', '可删除（N代表不可删 Y代表可删）', 'char(1)', 'String', 'isDel', '0', '0', NULL, NULL, NULL, '1', NULL,
        'EQ', 'input', '', 5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (22, '2', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (23, '2', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (24, '2', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (25, '2', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (26, '2', 'remark', '备注', 'varchar(500)', 'String', 'remark', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'textarea', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14'),
       (27, '3', 'tag_id', '价签Id', 'bigint(20)', 'Long', 'tagId', '1', '0', NULL, NULL, NULL, NULL, '1', 'EQ', 'input',
        '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (28, '3', 'tag_code', '价签code', 'varchar(20)', 'String', 'tagCode', '0', '0', '1', '1', '1', '1', '1', 'EQ',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (29, '3', 'goods_id', '商品Id', 'bigint(20)', 'Long', 'goodsId', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (30, '3', 'mac', 'MAC地址', 'varchar(50)', 'String', 'mac', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ', 'input',
        '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (32, '3', 'tag_resolution', '价签分辨率', 'varchar(5)', 'Long', 'tagResolution', '0', '0', '1', '1', '1', '1', '1',
        'EQ', 'select', '', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (33, '3', 'tag_color', '价签颜色', 'varchar(5)', 'String', 'tagColor', '0', '0', '1', '1', '1', '1', '1', 'EQ',
        'input', 'tag_color', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (34, '3', 'tag_model', '价签型号', 'varchar(20)', 'String', 'tagModel', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (35, '3', 'binding_time', '绑定时间', 'datetime', 'Date', 'bindingTime', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'datetime', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (36, '3', 'last_update_time', '最近更新时间', 'datetime', 'Date', 'lastUpdateTime', '0', '0', NULL, NULL, NULL, '1',
        NULL, 'EQ', 'datetime', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (37, '3', 'status', '价签状态（0在线 1离线）', 'char(1)', 'String', 'status', '0', '0', NULL, '1', NULL, '1', '1', 'EQ',
        'select', 'online_status', 11, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (38, '3', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 12, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (39, '3', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 13, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (40, '3', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 14, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (41, '3', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 15, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (42, '3', 'remark', '备注', 'varchar(500)', 'String', 'remark', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'textarea', '', 16, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59'),
       (57, '5', 'station_id', 'Id', 'bigint(20)', 'Long', 'stationId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (58, '5', 'station_num', '基站编号', 'varchar(15)', 'String', 'stationNum', '0', '0', '1', '1', '1', '1', NULL, 'EQ',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (59, '5', 'station_name', '基站名称', 'varchar(80)', 'String', 'stationName', '0', '0', '1', '1', '1', '1', '1',
        'LIKE', 'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (60, '5', 'station_ip', '基站IP', 'varchar(128)', 'String', 'stationIp', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (61, '5', 'mac', 'MAC地址', 'varchar(50)', 'String', 'mac', '0', '0', NULL, '1', '1', '1', NULL, 'EQ', 'input', '',
        5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (62, '5', 'status', '状态（0在线 1离线）', 'char(1)', 'String', 'status', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ',
        'select', 'online_status', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (63, '5', 'range_tag', '信号范围内价签', 'int(11)', 'Integer', 'rangeTag', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'input', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (64, '5', 'send_times', '下发次数', 'int(11)', 'Integer', 'sendTimes', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (65, '5', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (66, '5', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, '1', NULL, 'EQ',
        'datetime', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (67, '5', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'input', '', 11, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (68, '5', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 12, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51'),
       (70, '6', 'queue_id', 'Id', 'bigint(20)', 'Long', 'queueId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (71, '6', 'tag_code', '价签code', 'varchar(20)', 'String', 'tagCode', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 2, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (73, '6', 'goods_name', '商品名称', 'varchar(100)', 'String', 'goodsName', '0', '0', NULL, '1', '1', '1', NULL,
        'LIKE', 'input', '', 4, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (74, '6', 'bar_code', '条形码', 'varchar(100)', 'String', 'barCode', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 5, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (75, '6', 'retail_price', '零售价', 'decimal(6,2)', 'BigDecimal', 'retailPrice', '0', '0', NULL, '1', '1', '1',
        NULL, 'EQ', 'input', '', 6, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (76, '6', 'station_num', '基站编号', 'varchar(15)', 'String', 'stationNum', '0', '0', NULL, '1', '1', '1', NULL,
        'EQ', 'input', '', 7, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (77, '6', 'send_time', '下发时间', 'datetime', 'Date', 'sendTime', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'datetime', '', 8, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (78, '6', 'done_time', '完成时间', 'datetime', 'Date', 'doneTime', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'datetime', '', 9, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (79, '6', 'status', '刷新状态(1待更新 2更新中 3已更新 4已过期)', 'char(1)', 'String', 'status', '0', '0', NULL, '1', '1', '1',
        '1', 'EQ', 'select', '', 10, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (80, '6', 'send_json', '下发的数据', 'text', 'String', 'sendJson', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'textarea', '', 11, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (81, '6', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 12, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (82, '6', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'datetime', '', 13, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (83, '6', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'input', '', 14, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (84, '6', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 15, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20'),
       (85, '7', 'expand_id', '主键', 'bigint(20)', 'Long', 'expandId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37'),
       (86, '7', 'goods_id', '商品Id', 'bigint(20)', 'Long', 'goodsId', '0', '0', NULL, '1', '1', '1', '1', 'EQ', 'input',
        '', 2, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37'),
       (87, '7', 'field_id', '商品字段Id', 'bigint(20)', 'Long', 'fieldId', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 3, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37'),
       (88, '7', 'value', '扩展字段值', 'varchar(200)', 'String', 'value', '0', '0', NULL, '1', '1', '1', '1', 'EQ', 'input',
        '', 4, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37'),
       (89, '8', 'id', '门店ID', 'bigint(20)', 'Long', 'id', '1', '1', NULL, NULL, NULL, NULL, NULL, 'EQ', 'input', '', 1,
        'dev', '2022-08-10 10:06:49', 'dev', '2022-08-10 10:09:42'),
       (90, '8', 'store_name', '门店名称', 'varchar(100)', 'String', 'storeName', '0', '0', '1', '1', '1', '1', '1', 'LIKE',
        'input', '', 2, 'dev', '2022-08-10 10:06:49', 'dev', '2022-08-10 10:09:42'),
       (94, '8', 'store_manager', '门店管理者', 'varchar(20)', 'String', 'storeManager', '0', '0', NULL, '1', '1', '1', '1',
        'LIKE', 'input', '', 3, 'dev', '2022-08-10 10:06:49', 'dev', '2022-08-10 10:09:42'),
       (95, '8', 'telephone', '联系电话', 'varchar(11)', 'String', 'telephone', '0', '0', NULL, '1', '1', '1', '1', '',
        'input', '', 4, 'dev', '2022-08-10 10:06:49', 'dev', '2022-08-10 10:09:42'),
       (96, '8', 'equipment_count', '门店设备数', 'int(11)', 'Integer', 'equipmentCount', '0', '0', NULL, '1', '1', '1', '1',
        '', 'input', '', 5, 'dev', '2022-08-10 10:06:49', 'dev', '2022-08-10 10:09:42'),
       (110, '11', 'template_id', '主键', 'bigint(20)', 'Long', 'templateId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (111, '11', 'template_code', '模板代码', 'varchar(8)', 'String', 'templateCode', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'input', '', 2, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (112, '11', 'auto_num', '自动编号', 'int(6)', 'Integer', 'autoNum', '0', '1', '1', '1', '1', '1', '1', 'EQ', 'input',
        '', 3, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (113, '11', 'template_name', '模板名称', 'varchar(200)', 'String', 'templateName', '0', '0', '1', '1', '1', '1', '1',
        'LIKE', 'input', '', 4, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (114, '11', 'template_resolution', '价签分辨率', 'bigint(20)', 'Long', 'templateResolution', '0', '0', '1', '1', '1',
        '1', '1', 'EQ', 'input', '', 5, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (115, '11', 'template_color', '价签颜色', 'varchar(5)', 'String', 'templateColor', '0', '0', '1', '1', '1', '1', '1',
        'EQ', 'input', '', 6, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (116, '11', 'template_status', '模板状态（0：未绘制，1：已绘制）', 'varchar(2)', 'String', 'templateStatus', '0', '0', NULL,
        '1', '1', '1', '1', 'EQ', 'radio', '', 7, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (117, '11', 'template_data', '模板绘制数据', 'json', 'String', 'templateData', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', NULL, '', 8, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (118, '11', 'preview', '模板预览图(base64)', 'mediumtext', 'String', 'preview', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'textarea', '', 9, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (119, '11', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 10, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (120, '11', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'datetime', '', 11, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (121, '11', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'input', '', 12, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (122, '11', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 13, 'dev', '2022-09-23 16:05:20', NULL, NULL),
       (132, '10', 'dpi', '价签DPI', 'smallint(255)', 'Long', 'dpi', '0', '0', NULL, '1', '1', '1', '1', 'EQ', 'input',
        '', 7, 'dev', '2022-09-26 14:37:07', 'dev', '2022-09-26 14:38:04'),
       (133, '10', 'scale', '缩放尺寸', 'varchar(255)', 'String', 'scale', '0', '0', '1', '1', '1', '1', '1', 'EQ', 'input',
        '', 8, 'dev', '2022-09-26 14:37:07', 'dev', '2022-09-26 14:38:04'),
       (138, '10', 'resolution_id', '主键', 'bigint(20)', 'Long', 'resolutionId', '1', '1', NULL, '1', NULL, NULL, NULL,
        'EQ', 'input', '', 1, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (139, '10', 'width', '宽度', 'smallint(10)', 'Integer', 'width', '0', '0', '1', '1', '1', '1', '1', 'EQ', 'input',
        '', 2, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (140, '10', 'height', '高度', 'smallint(10)', 'Integer', 'height', '0', '0', '1', '1', '1', '1', '1', 'EQ',
        'input', '', 3, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (141, '10', 'description', '尺寸描述', 'varchar(500)', 'String', 'description', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'textarea', '', 6, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (142, '10', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, NULL, NULL, NULL, NULL,
        'EQ', 'input', '', 10, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (143, '10', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, NULL, NULL, NULL, NULL,
        'EQ', 'datetime', '', 11, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (144, '10', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, NULL, NULL, NULL, NULL,
        'EQ', 'input', '', 12, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (145, '10', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, NULL, NULL, NULL, NULL,
        'EQ', 'datetime', '', 13, 'dev', '2022-10-11 16:28:10', 'dev', '2022-10-11 16:33:09'),
       (146, '3', 'template_id', '模板Id', 'bigint(20)', 'Long', 'templateId', '0', '0', NULL, NULL, '1', '1', '1', 'EQ',
        'input', '', 4, 'dev', '2022-10-11 17:58:12', 'dev', '2022-10-12 12:20:52'),
       (147, '3', 'last_online_time', '最后在线时间', 'datetime', 'Date', 'lastOnlineTime', '0', '0', NULL, NULL, NULL, '1',
        '1', 'EQ', 'datetime', '', 11, 'dev', '2022-10-11 17:58:12', 'dev', '2022-10-12 12:20:52'),
       (148, '3', 'tag_photo', '价签图片（base64）', 'longtext', 'String', 'tagPhoto', '0', '0', NULL, NULL, NULL, '1', '1',
        'EQ', 'textarea', '', 13, 'dev', '2022-10-11 17:58:12', 'dev', '2022-10-12 12:20:52'),
       (149, '3', 'img_src', '价签图片url', 'varchar(500)', 'String', 'imgSrc', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ',
        'textarea', '', 19, 'dev', '2022-10-11 17:58:12', 'dev', '2022-10-12 12:20:52'),
       (150, '3', 'soc', '剩余电量', 'float(5,2)', 'BigDecimal', 'soc', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ', 'input',
        '', 20, 'dev', '2022-10-11 17:58:12', 'dev', '2022-10-12 12:20:52'),
       (151, '3', 'centigrade', '摄氏温度', 'float(5,2)', 'BigDecimal', 'centigrade', '0', '0', NULL, NULL, NULL, '1', '1',
        'EQ', 'input', '', 21, 'dev', '2022-10-11 17:58:12', 'dev', '2022-10-12 12:20:52'),
       (153, '10', 'to_rotate', '是否需要翻转（0：无须；1：需要）', 'tinyint(4)', 'Integer', 'toRotate', '0', '0', '1', '1', '1', '1',
        '1', 'EQ', 'radio', '', 9, 'dev', '2022-10-14 15:22:37', 'dev', '2022-10-14 15:23:15'),
       (160, '12', 'id', 'ID', 'int(11)', 'Long', 'id', '1', '1', NULL, '1', NULL, NULL, NULL, 'EQ', 'input', '', 1,
        'super_xl', '2022-12-13 16:46:24', NULL, NULL),
       (161, '12', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'datetime', '', 2, 'super_xl', '2022-12-13 16:46:24', NULL, NULL),
       (162, '12', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 3, 'super_xl', '2022-12-13 16:46:24', NULL, NULL),
       (163, '12', 'production_time', '产品出厂时间', 'datetime', 'Date', 'productionTime', '0', '0', NULL, '1', '1', '1',
        '1', 'EQ', 'datetime', '', 4, 'super_xl', '2022-12-13 16:46:24', NULL, NULL),
       (164, '12', 'expiration_time', '产品过期时间', 'datetime', 'Date', 'expirationTime', '0', '0', NULL, '1', '1', '1',
        '1', 'EQ', 'datetime', '', 5, 'super_xl', '2022-12-13 16:46:24', NULL, NULL),
       (165, '6', 'goods_id', '商品ID', 'bigint(20)', 'Long', 'goodsId', '0', '0', '0', NULL, NULL, '1', '1', 'EQ',
        'input', '', 3, '', NULL, '', '2022-12-22 16:35:50'),
       (166, '6', 'retry_times', '重试次数', 'int(11)', 'Integer', 'retryTimes', '0', '0', '0', NULL, NULL, '1', '1', 'EQ',
        'input', '', 10, '', NULL, '', '2022-12-22 16:35:50'),
       (167, '6', 'packet_sn', '任务标识', 'int(11)', 'Integer', 'packetSn', '0', '0', '0', NULL, NULL, '1', '1', 'EQ',
        'input', '', 10, '', NULL, '', '2022-12-22 16:35:50'),
       (168, '6', 'tag_resolution', '价签尺寸', 'bigint(20)', 'Long', 'tagResolution', '0', '0', '0', NULL, NULL, '1', '1',
        'EQ', 'input', '', 11, '', NULL, '', '2022-12-22 16:35:50'),
       (169, '3', 'station_id', '所属基站/网关', 'bigint(20)', 'Long', 'stationId', NULL, NULL, NULL, NULL, NULL, '1', '1',
        'EQ', NULL, '', 7, '', NULL, '', '2022-12-23 09:20:09'),
       (170, '3', 'rssi', '此基站连接该价签的信号强度值（0-100）', 'tinyint(3) unsigned', 'Integer', 'rssi', NULL, NULL, NULL, NULL,
        NULL, '1', '1', 'EQ', NULL, '', 16, '', NULL, '', '2022-12-23 09:20:09'),
       (171, '3', 'refresh_times', '此价签刷新次数', 'int(11)', 'Integer', 'refreshTimes', NULL, NULL, NULL, NULL, NULL, '1',
        '1', 'EQ', NULL, '', 17, '', NULL, '', '2022-12-23 09:20:09'),
       (172, '3', 'current_fwcode', '价签固件的当前版本（更新自价签心跳包）', 'varchar(50)', 'String', 'currentFwcode', NULL, NULL, NULL,
        NULL, NULL, '1', '1', 'EQ', NULL, '', 18, '', NULL, '', '2022-12-23 09:20:09'),
       (173, '3', 'requested_fwcode', '上次请求升级到的固件版本', 'varchar(50)', 'String', 'requestedFwcode', NULL, NULL, NULL,
        NULL, NULL, '1', '1', 'EQ', NULL, '', 19, '', NULL, '', '2022-12-23 09:20:09'),
       (174, '3', 'upgrade_result', '固件升级的结果（0：成功；1：失败）', 'tinyint(1) unsigned', 'Integer', 'upgradeResult', NULL, NULL,
        NULL, NULL, NULL, '1', '1', 'EQ', NULL, '', 20, '', NULL, '', '2022-12-23 09:20:09'),
       (175, '3', 'station_id', NULL, 'bigint(20)', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'EQ', NULL,
        '', NULL, '', NULL, '', NULL),
       (176, '3', 'rssi', NULL, 'tinyint(3) unsigned', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'EQ', NULL,
        '', NULL, '', NULL, '', NULL),
       (177, '3', 'refresh_times', NULL, 'int(11)', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'EQ', NULL,
        '', NULL, '', NULL, '', NULL),
       (178, '3', 'current_fwcode', NULL, 'varchar(50)', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'EQ',
        NULL, '', NULL, '', NULL, '', NULL),
       (179, '3', 'requested_fwcode', NULL, 'varchar(50)', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'EQ',
        NULL, '', NULL, '', NULL, '', NULL),
       (180, '3', 'upgrade_result', NULL, 'tinyint(1) unsigned', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL,
        'EQ', NULL, '', NULL, '', NULL, '', NULL),
       (182, '11', 'scale', '缩放比例', 'float', 'Float', 'scale', '0', '0', '0', '1', '1', '1', '1', 'EQ', 'input', '', 9,
        'dev', NULL, '', NULL),
       (183, '1', 'goods_photo', '商品图片(多张用分号隔开)', 'varchar(200)', 'String', 'goodsPhoto', '0', '0', NULL, NULL, NULL,
        '1', '1', 'EQ', NULL, '', 8, '', NULL, '', NULL),
       (184, '8', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', NULL, NULL, NULL, NULL, NULL, '1', NULL,
        'EQ', NULL, '', 6, '', NULL, '', '2022-12-28 09:56:29'),
       (185, '8', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', NULL, NULL, NULL, NULL, NULL, '1', NULL,
        'EQ', NULL, '', 7, '', NULL, '', '2022-12-28 09:56:29'),
       (186, '8', 'parent_id', '总店ID', 'bigint(20)', 'Long', 'parentId', '0', '0', '0', '0', '0', '0', '0', 'EQ',
        'input', '', 2, 'dev', '2022-12-29 15:04:37', 'dev', '2022-12-29 15:04:41'),
       (187, '5', 'dept_id', '门店', 'bigint(20)', 'Long', 'deptId', '0', '0', '0', '0', '0', '1', '0', 'EQ', 'input', '',
        7, 'dev', '2022-12-29 17:57:50', 'dev', '2022-12-29 17:57:01'),
       (188, '5', 'dept_id', '门店', 'bigint(20)', 'Long', 'deptId', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'EQ', NULL,
        '', NULL, '', NULL, '', NULL);
/*!40000 ALTER TABLE `gen_table_column` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_blob_triggers`
--

DROP TABLE IF EXISTS `qrtz_blob_triggers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_blob_triggers`
(
    `sched_name`    varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_name`  varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `blob_data`     blob,
    PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
    CONSTRAINT `QRTZ_BLOB_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `qrtz_triggers` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_blob_triggers`
--

LOCK
TABLES `qrtz_blob_triggers` WRITE;
/*!40000 ALTER TABLE `qrtz_blob_triggers` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_blob_triggers` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_calendars`
--

DROP TABLE IF EXISTS `qrtz_calendars`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_calendars`
(
    `sched_name`    varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `calendar_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `calendar`      blob                                                          NOT NULL,
    PRIMARY KEY (`sched_name`, `calendar_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_calendars`
--

LOCK
TABLES `qrtz_calendars` WRITE;
/*!40000 ALTER TABLE `qrtz_calendars` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_calendars` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_cron_triggers`
--

DROP TABLE IF EXISTS `qrtz_cron_triggers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_cron_triggers`
(
    `sched_name`      varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_name`    varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group`   varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `cron_expression` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `time_zone_id`    varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
    CONSTRAINT `QRTZ_CRON_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `qrtz_triggers` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_cron_triggers`
--

LOCK
TABLES `qrtz_cron_triggers` WRITE;
/*!40000 ALTER TABLE `qrtz_cron_triggers` DISABLE KEYS */;
INSERT INTO `qrtz_cron_triggers`
VALUES ('vanvScheduler', 'TASK_CLASS_NAME1', 'DEFAULT', '0/30 * * * * ?', 'Asia/Shanghai'),
       ('vanvScheduler', 'TASK_CLASS_NAME101', 'SYSTEM', '0 0/10 * * * ?', 'Asia/Shanghai'),
       ('vanvScheduler', 'TASK_CLASS_NAME102', 'SYSTEM', '0 0/1 * * * ?', 'Asia/Shanghai'),
       ('vanvScheduler', 'TASK_CLASS_NAME103', 'SYSTEM', '0 0/5 * * * ?', 'Asia/Shanghai'),
       ('vanvScheduler', 'TASK_CLASS_NAME2', 'DEFAULT', '0/15 * * * * ?', 'Asia/Shanghai'),
       ('vanvScheduler', 'TASK_CLASS_NAME3', 'DEFAULT', '0/20 * * * * ?', 'Asia/Shanghai');
/*!40000 ALTER TABLE `qrtz_cron_triggers` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_fired_triggers`
--

DROP TABLE IF EXISTS `qrtz_fired_triggers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_fired_triggers`
(
    `sched_name`        varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `entry_id`          varchar(95) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL,
    `trigger_name`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `instance_name`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `fired_time`        bigint                                                        NOT NULL,
    `sched_time`        bigint                                                        NOT NULL,
    `priority`          int                                                           NOT NULL,
    `state`             varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL,
    `job_name`          varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `job_group`         varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `is_nonconcurrent`  varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT NULL,
    `requests_recovery` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT NULL,
    PRIMARY KEY (`sched_name`, `entry_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_fired_triggers`
--

LOCK
TABLES `qrtz_fired_triggers` WRITE;
/*!40000 ALTER TABLE `qrtz_fired_triggers` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_fired_triggers` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_job_details`
--

DROP TABLE IF EXISTS `qrtz_job_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_job_details`
(
    `sched_name`        varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `job_name`          varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `job_group`         varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `description`       varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `job_class_name`    varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `is_durable`        varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL,
    `is_nonconcurrent`  varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL,
    `is_update_data`    varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL,
    `requests_recovery` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL,
    `job_data`          blob,
    PRIMARY KEY (`sched_name`, `job_name`, `job_group`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_job_details`
--

LOCK
TABLES `qrtz_job_details` WRITE;
/*!40000 ALTER TABLE `qrtz_job_details` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_job_details` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_locks`
--

DROP TABLE IF EXISTS `qrtz_locks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_locks`
(
    `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `lock_name`  varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL,
    PRIMARY KEY (`sched_name`, `lock_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_locks`
--

LOCK
TABLES `qrtz_locks` WRITE;
/*!40000 ALTER TABLE `qrtz_locks` DISABLE KEYS */;
INSERT INTO `qrtz_locks`
VALUES ('vanvScheduler', 'STATE_ACCESS'),
       ('vanvScheduler', 'TRIGGER_ACCESS');
/*!40000 ALTER TABLE `qrtz_locks` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_paused_trigger_grps`
--

DROP TABLE IF EXISTS `qrtz_paused_trigger_grps`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_paused_trigger_grps`
(
    `sched_name`    varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    PRIMARY KEY (`sched_name`, `trigger_group`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_paused_trigger_grps`
--

LOCK
TABLES `qrtz_paused_trigger_grps` WRITE;
/*!40000 ALTER TABLE `qrtz_paused_trigger_grps` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_paused_trigger_grps` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_scheduler_state`
--

DROP TABLE IF EXISTS `qrtz_scheduler_state`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_scheduler_state`
(
    `sched_name`        varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `instance_name`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `last_checkin_time` bigint                                                        NOT NULL,
    `checkin_interval`  bigint                                                        NOT NULL,
    PRIMARY KEY (`sched_name`, `instance_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_scheduler_state`
--

LOCK
TABLES `qrtz_scheduler_state` WRITE;
/*!40000 ALTER TABLE `qrtz_scheduler_state` DISABLE KEYS */;
INSERT INTO `qrtz_scheduler_state`
VALUES ('vanvScheduler', 'lang-PC1673319619120', 1673319952074, 15000);
/*!40000 ALTER TABLE `qrtz_scheduler_state` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_simple_triggers`
--

DROP TABLE IF EXISTS `qrtz_simple_triggers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_simple_triggers`
(
    `sched_name`      varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_name`    varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group`   varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `repeat_count`    bigint                                                        NOT NULL,
    `repeat_interval` bigint                                                        NOT NULL,
    `times_triggered` bigint                                                        NOT NULL,
    PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
    CONSTRAINT `QRTZ_SIMPLE_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `qrtz_triggers` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_simple_triggers`
--

LOCK
TABLES `qrtz_simple_triggers` WRITE;
/*!40000 ALTER TABLE `qrtz_simple_triggers` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_simple_triggers` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_simprop_triggers`
--

DROP TABLE IF EXISTS `qrtz_simprop_triggers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_simprop_triggers`
(
    `sched_name`    varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_name`  varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `str_prop_1`    varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `str_prop_2`    varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `str_prop_3`    varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `int_prop_1`    int                                                           DEFAULT NULL,
    `int_prop_2`    int                                                           DEFAULT NULL,
    `long_prop_1`   bigint                                                        DEFAULT NULL,
    `long_prop_2`   bigint                                                        DEFAULT NULL,
    `dec_prop_1`    decimal(13, 4)                                                DEFAULT NULL,
    `dec_prop_2`    decimal(13, 4)                                                DEFAULT NULL,
    `bool_prop_1`   varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT NULL,
    `bool_prop_2`   varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT NULL,
    PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
    CONSTRAINT `QRTZ_SIMPROP_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `qrtz_triggers` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_simprop_triggers`
--

LOCK
TABLES `qrtz_simprop_triggers` WRITE;
/*!40000 ALTER TABLE `qrtz_simprop_triggers` DISABLE KEYS */;
/*!40000 ALTER TABLE `qrtz_simprop_triggers` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `qrtz_triggers`
--

DROP TABLE IF EXISTS `qrtz_triggers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `qrtz_triggers`
(
    `sched_name`     varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_name`   varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `trigger_group`  varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `job_name`       varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `job_group`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `description`    varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `next_fire_time` bigint                                                        DEFAULT NULL,
    `prev_fire_time` bigint                                                        DEFAULT NULL,
    `priority`       int                                                           DEFAULT NULL,
    `trigger_state`  varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL,
    `trigger_type`   varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL,
    `start_time`     bigint                                                        NOT NULL,
    `end_time`       bigint                                                        DEFAULT NULL,
    `calendar_name`  varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    `misfire_instr`  smallint                                                      DEFAULT NULL,
    `job_data`       blob,
    PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
    KEY              `sched_name` (`sched_name`,`job_name`,`job_group`) USING BTREE,
    CONSTRAINT `QRTZ_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `job_name`, `job_group`) REFERENCES `qrtz_job_details` (`sched_name`, `job_name`, `job_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qrtz_triggers`
--

LOCK
TABLES `qrtz_triggers` WRITE;
/*!40000 ALTER TABLE `qrtz_triggers` DISABLE KEYS */;
INSERT INTO `qrtz_triggers`
VALUES ('vanvScheduler', 'TASK_CLASS_NAME1', 'DEFAULT', 'TASK_CLASS_NAME1', 'DEFAULT', NULL, 1673319630000, -1, 5,
        'PAUSED', 'CRON', 1673319621000, 0, NULL, 2, ''),
       ('vanvScheduler', 'TASK_CLASS_NAME101', 'SYSTEM', 'TASK_CLASS_NAME101', 'SYSTEM', NULL, 1673320200000, -1, 5,
        'WAITING', 'CRON', 1673319621000, 0, NULL, -1, ''),
       ('vanvScheduler', 'TASK_CLASS_NAME102', 'SYSTEM', 'TASK_CLASS_NAME102', 'SYSTEM', NULL, 1673320020000,
        1673319960000, 5, 'WAITING', 'CRON', 1673319621000, 0, NULL, -1, ''),
       ('vanvScheduler', 'TASK_CLASS_NAME103', 'SYSTEM', 'TASK_CLASS_NAME103', 'SYSTEM', NULL, 1673320200000,
        1673319900000, 5, 'WAITING', 'CRON', 1673319621000, 0, NULL, -1, ''),
       ('vanvScheduler', 'TASK_CLASS_NAME2', 'DEFAULT', 'TASK_CLASS_NAME2', 'DEFAULT', NULL, 1673319630000, -1, 5,
        'PAUSED', 'CRON', 1673319621000, 0, NULL, 2, ''),
       ('vanvScheduler', 'TASK_CLASS_NAME3', 'DEFAULT', 'TASK_CLASS_NAME3', 'DEFAULT', NULL, 1673319640000, -1, 5,
        'PAUSED', 'CRON', 1673319621000, 0, NULL, 2, '');
/*!40000 ALTER TABLE `qrtz_triggers` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_config`
--

DROP TABLE IF EXISTS `sys_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_config`
(
    `config_id`    int NOT NULL AUTO_INCREMENT COMMENT '参数主键',
    `config_name`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '参数名称',
    `config_key`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '参数键名',
    `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '参数键值',
    `config_type`  char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '创建者',
    `create_time`  datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '更新者',
    `update_time`  datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `remark`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='参数配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_config`
--

LOCK
TABLES `sys_config` WRITE;
/*!40000 ALTER TABLE `sys_config` DISABLE KEYS */;
INSERT INTO `sys_config`
VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', '2021-09-30 09:59:21', '', NULL,
        '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow'),
       (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', '2021-09-30 09:59:21', '', NULL,
        '初始化密码 123456'),
       (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', '2021-09-30 09:59:21', '', NULL,
        '深色主题theme-dark，浅色主题theme-light');
/*!40000 ALTER TABLE `sys_config` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_dept`
--

DROP TABLE IF EXISTS `sys_dept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_dept`
(
    `dept_id`     bigint NOT NULL AUTO_INCREMENT COMMENT '机构id',
    `parent_id`   bigint                                                       DEFAULT '0' COMMENT '父机构id',
    `ancestors`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '祖级列表',
    `dept_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '机构名称',
    `order_num`   int                                                          DEFAULT '0' COMMENT '显示顺序',
    `leader`      varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '负责人',
    `phone`       varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系电话',
    `email`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '邮箱',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci     DEFAULT '0' COMMENT '机构状态（0正常 1停用）',
    `del_flag`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci     DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime                                                     DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime                                                     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=200 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='机构表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dept`
--

LOCK
TABLES `sys_dept` WRITE;
/*!40000 ALTER TABLE `sys_dept` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_dept` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_dict_data`
--

DROP TABLE IF EXISTS `sys_dict_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_dict_data`
(
    `dict_code`   bigint NOT NULL AUTO_INCREMENT COMMENT '字典编码',
    `dict_sort`   int                                                           DEFAULT '0' COMMENT '字典排序',
    `dict_label`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '字典标签',
    `dict_value`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '字典键值',
    `dict_type`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '字典类型',
    `css_class`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
    `list_class`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '表格回显样式',
    `is_default`  char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '创建者',
    `create_time` datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '更新者',
    `update_time` datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=120 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='字典数据表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict_data`
--

LOCK
TABLES `sys_dict_data` WRITE;
/*!40000 ALTER TABLE `sys_dict_data` DISABLE KEYS */;
INSERT INTO `sys_dict_data`
VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '性别男'),
       (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '性别女'),
       (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '性别未知'),
       (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '显示菜单'),
       (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '隐藏菜单'),
       (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '正常状态'),
       (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '停用状态'),
       (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '正常状态'),
       (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '停用状态'),
       (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '默认分组'),
       (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统分组'),
       (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统默认是'),
       (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统默认否'),
       (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '通知'),
       (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '公告'),
       (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '正常状态'),
       (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '关闭状态'),
       (18, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '新增操作'),
       (19, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '修改操作'),
       (20, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '删除操作'),
       (21, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '授权操作'),
       (22, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '导出操作'),
       (23, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '导入操作'),
       (24, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '强退操作'),
       (25, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '生成操作'),
       (26, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '清空操作'),
       (27, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '正常状态'),
       (28, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '停用状态'),
       (100, 0, '在线', '0', 'online_status', NULL, NULL, 'N', '0', 'dev', '2021-09-30 10:40:41', NULL, NULL, NULL),
       (101, 0, '离线', '1', 'online_status', NULL, NULL, 'N', '0', 'dev', '2021-09-30 10:40:47', NULL, NULL, NULL),
       (102, 0, '启用', '0', 'enable_disable', NULL, NULL, 'N', '0', 'dev', '2021-10-09 15:43:44', 'dev',
        '2021-10-09 15:53:01', NULL),
       (103, 1, '禁用', '1', 'enable_disable', NULL, NULL, 'N', '0', 'dev', '2021-10-09 15:43:56', 'dev',
        '2021-10-09 15:44:08', NULL),
       (108, 0, '黑白红', '1', 'tag_color', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:00:32', NULL, NULL, NULL),
       (109, 1, '黑白', '2', 'tag_color', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:00:42', NULL, NULL, NULL),
       (110, 2, '黑白黄', '3', 'tag_color', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:00:50', NULL, NULL, NULL),
       (111, 0, '250×122px（2.13寸）', '1', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:18:53', NULL,
        NULL, NULL),
       (112, 1, '296*128px（2.19寸）', '2', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:19:04', NULL,
        NULL, NULL),
       (113, 2, '400×300px（4.2寸）', '3', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:19:17', NULL,
        NULL, NULL),
       (114, 3, '640*384px（7.5寸）', '4', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:19:32', NULL,
        NULL, NULL),
       (115, 0, '待更新', '1', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:58:23', NULL, NULL, NULL),
       (116, 1, '更新中', '2', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:58:35', NULL, NULL, NULL),
       (117, 2, '已更新', '3', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:58:45', 'dev',
        '2021-10-14 09:59:21', ''),
       (118, 3, '已过期', '4', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:59:11', NULL, NULL, NULL),
       (119, 4, '已删除', '5', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-18 16:24:17', 'dev',
        '2021-10-18 16:24:27', NULL);
/*!40000 ALTER TABLE `sys_dict_data` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_dict_type`
--

DROP TABLE IF EXISTS `sys_dict_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_dict_type`
(
    `dict_id`     bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
    `dict_name`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '字典名称',
    `dict_type`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '字典类型',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '创建者',
    `create_time` datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '更新者',
    `update_time` datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_id`) USING BTREE,
    UNIQUE KEY `dict_type` (`dict_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=106 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='字典类型表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict_type`
--

LOCK
TABLES `sys_dict_type` WRITE;
/*!40000 ALTER TABLE `sys_dict_type` DISABLE KEYS */;
INSERT INTO `sys_dict_type`
VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '用户性别列表'),
       (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '菜单状态列表'),
       (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统开关列表'),
       (4, '任务状态', 'sys_job_status', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '任务状态列表'),
       (5, '任务分组', 'sys_job_group', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '任务分组列表'),
       (6, '系统是否', 'sys_yes_no', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统是否列表'),
       (7, '通知类型', 'sys_notice_type', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '通知类型列表'),
       (8, '通知状态', 'sys_notice_status', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '通知状态列表'),
       (9, '操作类型', 'sys_oper_type', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '操作类型列表'),
       (10, '系统状态', 'sys_common_status', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '登录状态列表'),
       (100, '在线状态', 'online_status', '0', 'dev', '2021-09-30 10:40:26', NULL, NULL, NULL),
       (101, '使用状态', 'enable_disable', '0', 'dev', '2021-10-09 15:43:15', NULL, NULL, '启用禁用'),
       (103, '价签颜色', 'tag_color', '0', 'dev', '2021-10-12 15:59:33', NULL, NULL, NULL),
       (104, '价签分辨率（尺寸）', 'tag_resolution', '0', 'dev', '2021-10-12 16:17:49', NULL, NULL, '价签分辨率（尺寸）'),
       (105, '刷新状态', 'refresh_status', '0', 'dev', '2021-10-14 09:57:46', NULL, NULL, '刷新状态');
/*!40000 ALTER TABLE `sys_dict_type` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_job`
--

DROP TABLE IF EXISTS `sys_job`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_job`
(
    `job_id`          bigint       DEFAULT NULL,
    `job_name`        varchar(64)  DEFAULT NULL,
    `job_group`       varchar(64)  DEFAULT NULL,
    `invoke_target`   varchar(500) DEFAULT NULL,
    `cron_expression` varchar(255) DEFAULT NULL,
    `misfire_policy`  varchar(20)  DEFAULT NULL,
    `concurrent`      char(1)      DEFAULT NULL,
    `status`          char(1)      DEFAULT NULL,
    `create_by`       varchar(64)  DEFAULT NULL,
    `create_time`     datetime     DEFAULT NULL,
    `update_by`       varchar(64)  DEFAULT NULL,
    `update_time`     datetime     DEFAULT NULL,
    `remark`          varchar(500) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_job`
--

LOCK
TABLES `sys_job` WRITE;
/*!40000 ALTER TABLE `sys_job` DISABLE KEYS */;
INSERT INTO `sys_job`
VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/30 * * * * ?', '3', '1', '1', 'admin', '2021-09-30 09:59:22',
        '', NULL, ''),
       (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin',
        '2021-09-30 09:59:22', '', NULL, ''),
       (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3',
        '1', '1', 'admin', '2021-09-30 09:59:22', '', NULL, ''),
       (101, '价签离线检测', 'SYSTEM', 'sysTask.offline(30)', '0 0/10 * * * ?', '1', '1', '0', 'dev', '2022-12-26 09:53:44',
        'dev', '2022-12-26 09:53:50', '每10分钟执行一次'),
       (102, '下发队列任务', 'SYSTEM', 'sysTask.resend', '0 0/1 * * * ?', '1', '1', '0', 'dev', '2022-12-26 09:56:04', 'dev',
        '2022-12-26 09:56:08', '每1分钟执行一次'),
       (103, '下发过期任务', 'SYSTEM', 'sysTask.overdue(10)', '0 0/5 * * * ?', '1', '1', '0', 'dev', '2022-12-26 09:58:01',
        'dev', '2022-12-26 09:58:06', '每5分钟执行一次');
/*!40000 ALTER TABLE `sys_job` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_job_log`
--

DROP TABLE IF EXISTS `sys_job_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_job_log`
(
    `job_log_id`     bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
    `job_name`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '任务名称',
    `job_group`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '任务组名',
    `invoke_target`  varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调用目标字符串',
    `job_message`    varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT NULL COMMENT '日志信息',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci       DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
    `exception_info` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '异常信息',
    `create_time`    datetime                                                       DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`job_log_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='定时任务调度日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_job_log`
--

LOCK
TABLES `sys_job_log` WRITE;
/*!40000 ALTER TABLE `sys_job_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_job_log` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_logininfor`
--

DROP TABLE IF EXISTS `sys_logininfor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_logininfor`
(
    `info_id`        bigint NOT NULL AUTO_INCREMENT COMMENT '访问ID',
    `user_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '用户账号',
    `ipaddr`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '登录IP地址',
    `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '登录地点',
    `browser`        varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '浏览器类型',
    `os`             varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '操作系统',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
    `msg`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '提示消息',
    `login_time`     datetime                                                      DEFAULT NULL COMMENT '访问时间',
    PRIMARY KEY (`info_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=202 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='系统访问记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_logininfor`
--

LOCK
TABLES `sys_logininfor` WRITE;
/*!40000 ALTER TABLE `sys_logininfor` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_logininfor` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_menu`
(
    `menu_id`     bigint       DEFAULT NULL,
    `menu_name`   varchar(50)  DEFAULT NULL,
    `parent_id`   bigint       DEFAULT NULL,
    `order_num`   int          DEFAULT NULL,
    `path`        varchar(200) DEFAULT NULL,
    `component`   varchar(255) DEFAULT NULL,
    `is_frame`    int          DEFAULT NULL,
    `is_cache`    int          DEFAULT NULL,
    `menu_type`   char(1)      DEFAULT NULL,
    `visible`     char(1)      DEFAULT NULL,
    `status`      char(1)      DEFAULT NULL,
    `perms`       varchar(100) DEFAULT NULL,
    `icon`        varchar(100) DEFAULT NULL,
    `create_by`   varchar(64)  DEFAULT NULL,
    `create_time` datetime     DEFAULT NULL,
    `update_by`   varchar(64)  DEFAULT NULL,
    `update_time` datetime     DEFAULT NULL,
    `remark`      varchar(500) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK
TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu`
VALUES (1, '系统管理', 0, 14, 'system', NULL, 1, 0, 'M', '0', '0', '', 'system', 'admin', '2021-09-30 09:59:19', 'dev',
        '2022-08-16 15:25:48', '系统管理目录'),
       (2, '系统监控', 0, 13, 'monitor', NULL, 1, 0, 'M', '1', '0', '', 'monitor', 'admin', '2021-09-30 09:59:19',
        'super_xl', '2022-08-16 15:26:16', '系统监控目录'),
       (3, '系统工具', 0, 11, 'tool', NULL, 1, 0, 'M', '0', '0', '', 'tool', 'admin', '2021-09-30 09:59:19', 'super_xl',
        '2022-08-16 15:25:58', '系统工具目录'),
       (100, '用户管理', 0, 8, 'system/user', 'system/user/index', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin',
        '2021-09-30 09:59:19', 'dev', '2021-10-19 16:36:33', '用户管理菜单'),
       (101, '角色管理', 1, 2, 'role', 'system/role/index', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin',
        '2021-09-30 09:59:19', '', NULL, '角色管理菜单'),
       (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin',
        '2021-09-30 09:59:19', '', NULL, '菜单管理菜单'),
       (103, '机构管理', 1, 4, 'dept', 'system/dept/index', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin',
        '2021-09-30 09:59:19', '', NULL, '机构管理菜单'),
       (105, '字典管理', 1, 6, 'dict', 'system/dict/index', 1, 0, 'C', '1', '0', 'system:dict:list', 'dict', 'admin',
        '2021-09-30 09:59:19', 'super_xl', '2022-12-08 16:14:44', '字典管理菜单'),
       (106, '参数设置', 1, 7, 'config', 'system/config/index', 1, 0, 'C', '1', '0', 'system:config:list', 'edit', 'admin',
        '2021-09-30 09:59:19', 'super_xl', '2022-12-08 16:14:49', '参数设置菜单'),
       (108, '日志管理', 1, 9, 'log', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', '2021-09-30 09:59:19', '', NULL,
        '日志管理菜单'),
       (109, '在线用户', 2, 1, 'online', 'monitor/online/index', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online',
        'admin', '2021-09-30 09:59:19', '', NULL, '在线用户菜单'),
       (110, '定时任务', 2, 2, 'job', 'monitor/job/index', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin',
        '2021-09-30 09:59:19', '', NULL, '定时任务菜单'),
       (111, '数据监控', 2, 3, 'druid', 'monitor/druid/index', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin',
        '2021-09-30 09:59:19', '', NULL, '数据监控菜单'),
       (113, '缓存监控', 2, 5, 'cache', 'monitor/cache/index', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin',
        '2021-09-30 09:59:19', '', NULL, '缓存监控菜单'),
       (114, '表单构建', 3, 1, 'build', 'tool/build/index', 1, 0, 'C', '1', '0', 'tool:build:list', 'build', 'admin',
        '2021-09-30 09:59:19', 'super_xl', '2022-12-08 16:14:05', '表单构建菜单'),
       (115, '代码生成', 3, 2, 'gen', 'tool/gen/index', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin',
        '2021-09-30 09:59:19', 'super_xl', '2022-12-08 16:14:12', '代码生成菜单'),
       (116, '系统接口', 3, 3, 'swagger', 'tool/swagger/index', 1, 0, 'C', '0', '0', 'tool:swagger:list', 'swagger',
        'admin', '2021-09-30 09:59:19', 'super_xl', '2022-12-08 16:14:17', '系统接口菜单'),
       (500, '操作日志', 108, 1, 'operlog', 'monitor/operlog/index', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form',
        'admin', '2021-09-30 09:59:19', '', NULL, '操作日志菜单'),
       (501, '登录日志', 108, 2, 'logininfor', 'monitor/logininfor/index', 1, 0, 'C', '0', '0', 'monitor:logininfor:list',
        'logininfor', 'admin', '2021-09-30 09:59:19', '', NULL, '登录日志菜单'),
       (1001, '用户查询', 100, 1, '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1002, '用户新增', 100, 2, '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1003, '用户修改', 100, 3, '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1004, '用户删除', 100, 4, '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1005, '用户导出', 100, 5, '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1006, '用户导入', 100, 6, '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1007, '重置密码', 100, 7, '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1008, '角色查询', 101, 1, '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1009, '角色新增', 101, 2, '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1010, '角色修改', 101, 3, '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1011, '角色删除', 101, 4, '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1012, '角色导出', 101, 5, '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1013, '菜单查询', 102, 1, '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1014, '菜单新增', 102, 2, '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1015, '菜单修改', 102, 3, '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1016, '菜单删除', 102, 4, '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1017, '机构查询', 103, 1, '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1018, '机构新增', 103, 2, '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1019, '机构修改', 103, 3, '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1020, '机构删除', 103, 4, '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1026, '字典查询', 105, 1, '#', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1027, '字典新增', 105, 2, '#', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1028, '字典修改', 105, 3, '#', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, ''),
       (1029, '字典删除', 105, 4, '#', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1030, '字典导出', 105, 5, '#', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1031, '参数查询', 106, 1, '#', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1032, '参数新增', 106, 2, '#', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1033, '参数修改', 106, 3, '#', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1034, '参数删除', 106, 4, '#', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1035, '参数导出', 106, 5, '#', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, ''),
       (1040, '操作查询', 500, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 'admin',
        '2021-09-30 09:59:19', '', NULL, ''),
       (1041, '操作删除', 500, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1042, '日志导出', 500, 4, '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1043, '登录查询', 501, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1044, '登录删除', 501, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1045, '日志导出', 501, 3, '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1046, '在线查询', 109, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, ''),
       (1047, '批量强退', 109, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1048, '单条强退', 109, 3, '#', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1049, '任务查询', 110, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, ''),
       (1050, '任务新增', 110, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1051, '任务修改', 110, 3, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1052, '任务删除', 110, 4, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, ''),
       (1053, '状态修改', 110, 5, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, ''),
       (1054, '任务导出', 110, 7, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, ''),
       (1055, '生成查询', 115, 1, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1056, '生成修改', 115, 2, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1057, '生成删除', 115, 3, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1058, '导入代码', 115, 2, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1059, '预览代码', 115, 4, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (1060, '生成代码', 115, 5, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, ''),
       (2000, '基站管理', 0, 4, 'station', 'station/station/index', 1, 1, 'C', '0', '0', 'station:station:list', 'form',
        'admin', '2021-10-08 10:53:34', 'dev', '2021-10-08 16:32:51', '基站管理菜单'),
       (2001, '基站管理查询', 2000, 1, '#', '', 1, 0, 'F', '0', '0', 'station:station:query', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, ''),
       (2002, '基站管理新增', 2000, 2, '#', '', 1, 0, 'F', '0', '0', 'station:station:add', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, ''),
       (2003, '基站管理修改', 2000, 3, '#', '', 1, 0, 'F', '0', '0', 'station:station:edit', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, ''),
       (2004, '基站管理删除', 2000, 4, '#', '', 1, 0, 'F', '0', '0', 'station:station:remove', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, ''),
       (2005, '基站管理导出', 2000, 5, '#', '', 1, 0, 'F', '0', '0', 'station:station:export', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, ''),
       (2006, '商品管理', 0, 2, 'goods', NULL, 1, 0, 'M', '0', '0', NULL, 'build', 'dev', '2021-10-08 16:52:59', 'dev',
        '2021-10-08 16:55:31', ''),
       (2027, '商品信息', 2006, 1, 'goods', 'goods/goods/index', 1, 0, 'C', '0', '0', 'goods:goods:list', '#', 'admin',
        '2021-10-09 10:18:06', '', NULL, '商品信息菜单'),
       (2028, '商品信息查询', 2027, 1, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:query', '#', 'admin', '2021-10-09 10:18:06',
        '', NULL, ''),
       (2029, '商品信息新增', 2027, 2, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:add', '#', 'admin', '2021-10-09 10:18:06',
        '', NULL, ''),
       (2030, '商品信息修改', 2027, 3, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:edit', '#', 'admin', '2021-10-09 10:18:06',
        '', NULL, ''),
       (2031, '商品信息删除', 2027, 4, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:remove', '#', 'admin',
        '2021-10-09 10:18:06', '', NULL, ''),
       (2032, '商品信息导出', 2027, 5, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:export', '#', 'admin',
        '2021-10-09 10:18:06', '', NULL, ''),
       (2033, '商品字段', 2006, 1, 'field', 'goods/field/index', 1, 0, 'C', '0', '0', 'goods:field:list', '#', 'admin',
        '2021-10-09 10:18:14', '', NULL, '商品字段菜单'),
       (2034, '商品字段查询', 2033, 1, '#', '', 1, 0, 'F', '0', '0', 'goods:field:query', '#', 'admin', '2021-10-09 10:18:14',
        '', NULL, ''),
       (2035, '商品字段新增', 2033, 2, '#', '', 1, 0, 'F', '0', '0', 'goods:field:add', '#', 'admin', '2021-10-09 10:18:14',
        '', NULL, ''),
       (2036, '商品字段修改', 2033, 3, '#', '', 1, 0, 'F', '0', '0', 'goods:field:edit', '#', 'admin', '2021-10-09 10:18:14',
        '', NULL, ''),
       (2037, '商品字段删除', 2033, 4, '#', '', 1, 0, 'F', '0', '0', 'goods:field:remove', '#', 'admin',
        '2021-10-09 10:18:14', '', NULL, ''),
       (2038, '商品字段导出', 2033, 5, '#', '', 1, 0, 'F', '0', '0', 'goods:field:export', '#', 'admin',
        '2021-10-09 10:18:14', '', NULL, ''),
       (2039, '商品信息导入', 2027, 6, '', NULL, 1, 0, 'F', '0', '0', 'goods:goods:import', '#', 'dev', '2021-10-11 14:42:40',
        'dev', '2021-10-11 14:43:03', ''),
       (2040, '批量改价', 2027, 7, '', NULL, 1, 0, 'F', '0', '0', 'goods:goods:batchChangePrice', '#', 'dev',
        '2021-10-11 14:44:23', NULL, NULL, ''),
       (2041, '价签管理', 2061, 5, 'priceTag', 'priceTag/priceTag/index', 1, 1, 'C', '0', '0', 'priceTag:priceTag:list',
        'druid', 'admin', '2021-10-12 11:11:15', 'dev', '2021-10-13 14:18:10', '价签管理菜单'),
       (2042, '价签管理查询', 2041, 1, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:query', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, ''),
       (2043, '价签管理新增', 2041, 2, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:add', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, ''),
       (2044, '价签管理修改', 2041, 3, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:edit', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, ''),
       (2045, '价签管理删除', 2041, 4, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:remove', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, ''),
       (2046, '价签管理导出', 2041, 5, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:export', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, ''),
       (2047, '下发队列', 0, 7, 'sendqueue', 'sendqueue/sendqueue/index', 1, 1, 'C', '0', '0', 'sendqueue:sendqueue:list',
        'tree-table', 'admin', '2021-10-12 14:08:41', 'dev', '2021-10-13 14:18:39', '下发队列菜单'),
       (2048, '下发队列查询', 2047, 1, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:query', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, ''),
       (2049, '下发队列新增', 2047, 2, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:add', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, ''),
       (2050, '下发队列修改', 2047, 3, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:edit', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, ''),
       (2051, '下发队列删除', 2047, 4, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:remove', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, ''),
       (2052, '下发队列导出', 2047, 5, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:export', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, ''),
       (2053, '价签管理导入', 2041, 6, '', NULL, 1, 0, 'F', '0', '0', 'priceTag:priceTag:import', '#', 'dev',
        '2021-10-13 09:56:25', NULL, NULL, ''),
       (2054, '价签商品绑定', 2041, 7, '', NULL, 1, 0, 'F', '0', '0', 'priceTag:priceTag:bind', '#', 'dev',
        '2021-10-13 13:38:21', NULL, NULL, ''),
       (2055, '重新下发', 2047, 6, '', NULL, 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:reissue', '#', 'dev',
        '2021-10-14 13:42:25', NULL, NULL, ''),
       (2056, '价签商品解绑', 2041, 8, '', NULL, 1, 0, 'F', '0', '0', 'priceTag:priceTag:untie', '#', 'dev',
        '2021-10-27 14:41:55', NULL, NULL, ''),
       (2061, '价签模块', 0, 1, 'price-template', '', 1, 0, 'M', '0', '0', NULL, 'component', 'dev', '2022-03-08 09:42:07',
        'dev', '2022-03-14 17:16:20', ''),
       (2062, '模板管理', 0, 1, 'template-manager', 'template/template/index', 1, 0, 'C', '0', '0',
        'template:template:list', 'international', 'dev', '2022-03-14 17:15:07', 'super_xl', '2022-03-14 17:23:39', ''),
       (2063, '模板编辑器', 2061, 1, 'price-template', '', 1, 0, 'C', '1', '1', NULL, 'example', 'dev',
        '2022-03-14 17:18:07', 'dev', '2022-08-16 15:30:38', ''),
       (2065, '模板管理查询', 2062, 1, '', NULL, 1, 0, 'F', '0', '0', 'template:template:query', '#', 'dev',
        '2022-04-08 17:12:32', NULL, NULL, ''),
       (2066, '模板管理新增', 2062, 2, '', NULL, 1, 0, 'F', '0', '0', 'template:template:add', '#', 'dev',
        '2022-04-08 17:12:50', 'dev', '2022-04-08 17:13:20', ''),
       (2067, '模板管理修改', 2062, 3, '', NULL, 1, 0, 'F', '0', '0', 'template:template:edit', '#', 'dev',
        '2022-04-08 17:13:42', NULL, NULL, ''),
       (2068, '模板管理删除', 2062, 4, '', NULL, 1, 0, 'F', '0', '0', 'template:template:remove', '#', 'dev',
        '2022-04-08 17:13:58', NULL, NULL, ''),
       (2069, '模板管理导出', 2062, 5, '', NULL, 1, 0, 'F', '0', '0', 'template:template:export', '#', 'dev',
        '2022-04-08 17:14:10', NULL, NULL, ''),
       (2071, '门店管理', 0, 19, 'store', 'store/store/index', 1, 0, 'C', '0', '0', 'store', 'input', 'dev',
        '2022-08-10 10:08:55', 'super_xl', '2022-08-10 10:22:56', ''),
       (2072, '网关管理', 0, 21, 'area', 'area/area/index', 1, 0, 'C', '1', '0', 'area', 'tree', 'dev',
        '2022-08-12 11:15:51', 'super_xl', '2022-08-12 11:18:52', ''),
       (2074, '模板绘制', 0, 10, 'core', 'core/core/index', 1, 0, 'C', '1', '0', 'template:template:edit', '#', 'dev',
        '2022-08-30 12:56:25', 'super_xl', '2022-10-28 12:13:51', ''),
       (2075, '绑定下发', 2061, 1, 'tag-device', 'device/device/index', 1, 0, 'C', '0', '0', NULL, 'form', 'dev',
        '2022-09-20 14:03:44', 'dev', '2022-09-20 15:07:51', ''),
       (2091, '尺寸管理', 2061, 4, 'resolution', 'resolution/resolution/index', 1, 0, 'C', '0', '0',
        'resolution:resolution:list', 'druid', 'admin', '2022-09-26 17:32:42', 'dev', '2022-10-11 17:56:15',
        'resolution菜单'),
       (2092, '尺寸查询', 2091, 1, '#', '', 1, 0, 'F', '0', '0', 'resolution:resolution:query', '#', 'admin',
        '2022-09-26 17:32:42', '', NULL, ''),
       (2093, '尺寸新增', 2091, 2, '#', '', 1, 0, 'F', '0', '0', 'resolution:resolution:add', '#', 'admin',
        '2022-09-26 17:32:42', '', NULL, ''),
       (2094, '尺寸修改', 2091, 3, '#', '', 1, 0, 'F', '0', '0', 'resolution:resolution:edit', '#', 'admin',
        '2022-09-26 17:32:42', '', NULL, ''),
       (2095, '尺寸删除', 2091, 4, '#', '', 1, 0, 'F', '0', '0', 'resolution:resolution:remove', '#', 'admin',
        '2022-09-26 17:32:42', '', NULL, ''),
       (2096, '尺寸导出', 2091, 5, '#', '', 1, 0, 'F', '0', '0', 'resolution:resolution:export', '#', 'admin',
        '2022-09-26 17:32:42', '', NULL, ''),
       (2109, '翻译模块', 3, 5, 'lang', 'tool/index', 1, 0, 'C', '0', '0', 'tool:lang', 'language', 'super_xl',
        '2022-12-13 16:42:03', 'super_xl', '2022-12-13 16:44:33', ''),
       (2110, '门店', 2071, 1, 'store', 'store/store/index', 1, 0, 'C', '0', '0', 'store:store:list', '#', 'admin',
        '2022-12-30 14:04:44', '', NULL, '门店菜单'),
       (2111, '门店查询', 2110, 1, '#', '', 1, 0, 'F', '0', '0', 'store:store:query', '#', 'admin', '2022-12-30 14:04:44',
        '', NULL, ''),
       (2112, '门店新增', 2110, 2, '#', '', 1, 0, 'F', '0', '0', 'store:store:add', '#', 'admin', '2022-12-30 14:04:45', '',
        NULL, ''),
       (2113, '门店修改', 2110, 3, '#', '', 1, 0, 'F', '0', '0', 'store:store:edit', '#', 'admin', '2022-12-30 14:04:45',
        '', NULL, ''),
       (2114, '门店删除', 2110, 4, '#', '', 1, 0, 'F', '0', '0', 'store:store:remove', '#', 'admin', '2022-12-30 14:04:45',
        '', NULL, ''),
       (2115, '门店导出', 2110, 5, '#', '', 1, 0, 'F', '0', '0', 'store:store:export', '#', 'admin', '2022-12-30 14:04:45',
        '', NULL, '');
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_oper_log`
--

DROP TABLE IF EXISTS `sys_opera_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_opera_log`
(
    `oper_id`        bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    `title`          varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT '' COMMENT '模块标题',
    `business_type`  int                                                            DEFAULT '0' COMMENT '业务类型（0其它 1新增 2修改 3删除）',
    `method`         varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '方法名称',
    `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT '' COMMENT '请求方式',
    `operator_type`  int                                                            DEFAULT '0' COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
    `oper_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT '' COMMENT '操作人员',
    `dept_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT '' COMMENT '机构名称',
    `oper_url`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '请求URL',
    `oper_ip`        varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '主机地址',
    `oper_location`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '操作地点',
    `oper_param`     varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '请求参数',
    `json_result`    varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '返回参数',
    `status`         int                                                            DEFAULT '0' COMMENT '操作状态（0正常 1异常）',
    `error_msg`      varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '错误消息',
    `oper_time`      datetime                                                       DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (`oper_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='操作日志记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_oper_log`
--

LOCK
TABLES `sys_oper_log` WRITE;
/*!40000 ALTER TABLE `sys_oper_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_oper_log` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_role`
(
    `role_id`             bigint       DEFAULT NULL,
    `role_name`           varchar(30)  DEFAULT NULL,
    `role_key`            varchar(100) DEFAULT NULL,
    `role_sort`           int          DEFAULT NULL,
    `data_scope`          char(1)      DEFAULT NULL,
    `menu_check_strictly` tinyint      DEFAULT NULL,
    `dept_check_strictly` tinyint      DEFAULT NULL,
    `status`              char(1)      DEFAULT NULL,
    `create_by`           varchar(64)  DEFAULT NULL,
    `create_time`         datetime     DEFAULT NULL,
    `update_by`           varchar(64)  DEFAULT NULL,
    `update_time`         datetime     DEFAULT NULL,
    `remark`              varchar(500) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK
TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role`
VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', 'admin', '2021-09-30 09:59:19', '', NULL, '超级管理员'), ,
       (100, '总店', 'major', 5, '2', 1, 1, '0', 'dev', '2022-12-27 17:45:05', 'super_xl', '2022-12-27 17:45:09', '总店'),
       (101, '分店', 'branch', 6, '2', 1, 1, '0', 'dev', '2022-12-27 17:45:05', 'super_xl', '2022-12-27 17:45:09', '分店'),
       (102, '店员', 'clerk', 7, '2', 1, 1, '0', 'dev', '2022-12-29 11:51:34', 'dev',
        '2022-12-29 11:51:3(2,'访客','common',2,'2',1,1,'0','admin','2021-09-30 09:59:19','dev','2021-09-30 10:58:36','普通角色'),(3,'管理员','manager',3,'1',1,1,'0','dev','2022-10-28 11:53:32','dev','2022-10-28 14:07:51','管理员'),(4,'受限访客','play',4,'1',1,1,'0','dev','2022-10-28 13:40:34','dev','2022-10-28 13:43:39','来宾')7',
        '店员');
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_role_dept`
--

DROP TABLE IF EXISTS `sys_role_dept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_role_dept`
(
    `role_id` bigint DEFAULT NULL,
    `dept_id` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_dept`
--

LOCK
TABLES `sys_role_dept` WRITE;
/*!40000 ALTER TABLE `sys_role_dept` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_role_dept` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_role_menu`
(
    `role_id` bigint DEFAULT NULL,
    `menu_id` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK
TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu`
VALUES (2, 2000),
       (2, 2001),
       (2, 2002),
       (2, 2003),
       (2, 2004),
       (2, 2005),
       (2, 2006),
       (2, 2027),
       (2, 2028),
       (2, 2029),
       (2, 2030),
       (2, 2031),
       (2, 2032),
       (2, 2033),
       (2, 2034),
       (2, 2035),
       (2, 2036),
       (2, 2037),
       (2, 2038),
       (2, 2039),
       (2, 2040),
       (2, 2041),
       (2, 2042),
       (2, 2043),
       (2, 2044),
       (2, 2045),
       (2, 2046),
       (2, 2053),
       (2, 2054),
       (2, 2056),
       (2, 2061),
       (2, 2062),
       (2, 2063),
       (2, 2065),
       (2, 2066),
       (2, 2067),
       (2, 2068),
       (2, 2069),
       (2, 2071),
       (2, 2072),
       (2, 2074),
       (3, 100),
       (3, 1001),
       (3, 1002),
       (3, 1003),
       (3, 1004),
       (3, 1005),
       (3, 1006),
       (3, 1007),
       (3, 2000),
       (3, 2001),
       (3, 2002),
       (3, 2003),
       (3, 2004),
       (3, 2005),
       (3, 2006),
       (3, 2027),
       (3, 2028),
       (3, 2029),
       (3, 2030),
       (3, 2031),
       (3, 2032),
       (3, 2033),
       (3, 2034),
       (3, 2035),
       (3, 2036),
       (3, 2037),
       (3, 2038),
       (3, 2039),
       (3, 2040),
       (3, 2041),
       (3, 2042),
       (3, 2043),
       (3, 2044),
       (3, 2045),
       (3, 2046),
       (3, 2047),
       (3, 2048),
       (3, 2049),
       (3, 2050),
       (3, 2051),
       (3, 2052),
       (3, 2053),
       (3, 2054),
       (3, 2055),
       (3, 2056),
       (3, 2061),
       (3, 2062),
       (3, 2063),
       (3, 2065),
       (3, 2066),
       (3, 2067),
       (3, 2068),
       (3, 2069),
       (3, 2071),
       (3, 2072),
       (3, 2074),
       (3, 2075),
       (3, 2091),
       (3, 2092),
       (3, 2093),
       (3, 2094),
       (3, 2095),
       (3, 2096),
       (4, 2074),
       (100, 100),
       (100, 1001),
       (100, 1002),
       (100, 1003),
       (100, 1004),
       (100, 1005),
       (100, 1006),
       (100, 1007),
       (100, 2000),
       (100, 2001),
       (100, 2002),
       (100, 2003),
       (100, 2004),
       (100, 2005),
       (100, 2006),
       (100, 2027),
       (100, 2028),
       (100, 2029),
       (100, 2030),
       (100, 2031),
       (100, 2032),
       (100, 2033),
       (100, 2034),
       (100, 2035),
       (100, 2036),
       (100, 2037),
       (100, 2038),
       (100, 2039),
       (100, 2040),
       (100, 2041),
       (100, 2042),
       (100, 2043),
       (100, 2044),
       (100, 2045),
       (100, 2046),
       (100, 2047),
       (100, 2048),
       (100, 2049),
       (100, 2050),
       (100, 2051),
       (100, 2052),
       (100, 2053),
       (100, 2054),
       (100, 2055),
       (100, 2056),
       (100, 2061),
       (100, 2062),
       (100, 2063),
       (100, 2065),
       (100, 2066),
       (100, 2067),
       (100, 2068),
       (100, 2069),
       (100, 2071),
       (100, 2074),
       (100, 2075),
       (100, 2091),
       (100, 2092),
       (100, 2093),
       (100, 2094),
       (100, 2095),
       (100, 2096),
       (100, 2110),
       (100, 2111),
       (100, 2112),
       (100, 2113),
       (100, 2114),
       (100, 2115),
       (101, 2000),
       (101, 2001),
       (101, 2002),
       (101, 2003),
       (101, 2004),
       (101, 2005),
       (101, 2006),
       (101, 2027),
       (101, 2028),
       (101, 2029),
       (101, 2030),
       (101, 2031),
       (101, 2032),
       (101, 2033),
       (101, 2034),
       (101, 2039),
       (101, 2040),
       (101, 2041),
       (101, 2042),
       (101, 2043),
       (101, 2044),
       (101, 2045),
       (101, 2046),
       (101, 2047),
       (101, 2048),
       (101, 2049),
       (101, 2050),
       (101, 2051),
       (101, 2052),
       (101, 2053),
       (101, 2054),
       (101, 2055),
       (101, 2056),
       (101, 2061),
       (101, 2062),
       (101, 2063),
       (101, 2065),
       (101, 2066),
       (101, 2067),
       (101, 2068),
       (101, 2069),
       (101, 2074),
       (101, 2075),
       (101, 2091),
       (101, 2092);
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_user`
(
    `user_id`     bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `user_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户账号',
    `nick_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户昵称',
    `user_type`   varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   DEFAULT '00' COMMENT '用户类型（00系统用户）',
    `email`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '用户邮箱',
    `telephone`   varchar(11) COLLATE utf8mb4_general_ci                        DEFAULT '' COMMENT '手机号码',
    `sex`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
    `avatar`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '头像地址',
    `password`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '密码',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
    `dept_id`     bigint                                                        DEFAULT NULL COMMENT '机构ID',
    `login_ip`    varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '最后登录IP',
    `login_date`  datetime                                                      DEFAULT NULL COMMENT '最后登录时间',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '创建者',
    `create_time` datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  DEFAULT '' COMMENT '更新者',
    `update_time` datetime                                                      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=159 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK
TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user`
VALUES (1, 'dev', '研发运维', '00', '', '15888888888', '1', '',
        '$2a$10$QQTDlvIQm6oIdz3p4YX8xu.LNr4tP96I5r3GHiPlGWrbjE/m8Msmm', '0', 0, '127.0.0.1', '2023-01-10 11:00:44',
        'dev', '2021-09-30 09:59:19', 'dev', '2023-01-10 11:00:44'),
       (100, '13012345678', '旭龙', '00', '', '', '0', '', '$2a$10$DJ3eXG.WVI0MjLY9NhYztubW9iVSrNiz25xlyjwgxRTItokf0dXcS',
        '0', 0, '127.0.0.1', '2021-10-19 16:54:08', 'dev', '2021-10-09 10:57:13', '13012345678', '2021-10-19 16:54:08'),
       (150, 'gz001', '广州总店', '00', '', '', '0', '', '$2a$10$QQTDlvIQm6oIdz3p4YX8xu.LNr4tP96I5r3GHiPlGWrbjE/m8Msmm',
        '0', 1, '127.0.0.1', '2023-01-09 17:37:04', 'dev', '2022-12-29 16:09:25', 'gz001', '2023-01-09 17:37:04'),
       (151, 'gz002', '小白', '00', '', '', '0', '', '$2a$10$Vn4H3sUdZoik0q0x68h4OeW34/I67f0eBa90.u.7iPF4v/3OD/cpK', '0',
        1608743793750626305, '127.0.0.1', '2023-01-09 15:17:20', 'super_xl', '2022-12-30 16:36:24', 'gz002',
        '2023-01-09 15:17:20');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK
TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_user_role`
(
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `role_id` bigint NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户和角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK
TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role`
VALUES (1, 1),
       (100, 2),
       (150, 100),
       (151, 101);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK
TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2023-01-10 11:06:01

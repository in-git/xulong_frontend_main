--
-- Table structure for table `ept_goods`
--

DROP TABLE IF EXISTS `ept_goods`;
CREATE TABLE `ept_goods` (
  `goods_id` bigint(20) NOT NULL COMMENT '商品Id',
  `goods_name` varchar(50)  DEFAULT NULL COMMENT '商品名称',
  `bar_code` varchar(32)  DEFAULT NULL COMMENT '条形码',
  `sales_unit` varchar(4)  DEFAULT NULL COMMENT '计价单位',
  `retail_price` decimal(6,2) DEFAULT NULL COMMENT '零售价',
  `member_price` decimal(6,2) DEFAULT NULL COMMENT '会员价',
  `sale_price` decimal(6,2) DEFAULT NULL COMMENT '促销价',
  `qrcode_url` varchar(100)  DEFAULT NULL COMMENT '二维码URL',
  `refresh_times` int(11) DEFAULT NULL COMMENT '刷新次数',
  `goods_photo` varchar(200)  DEFAULT NULL COMMENT '商品图片(多张用分号隔开)',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`goods_id`) USING BTREE,
  UNIQUE KEY `AK_bar_code` (`dept_id`,`bar_code`) USING BTREE,
  KEY `ept_goods_name_index` (`goods_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='商品管理';

--
-- Table structure for table `ept_goods_expand`
--

DROP TABLE IF EXISTS `ept_goods_expand`;
CREATE TABLE `ept_goods_expand` (
  `expand_id` bigint(20) NOT NULL COMMENT 'Id',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品Id',
  `field_id` bigint(20) DEFAULT NULL COMMENT '商品字段Id',
  `value` varchar(50)  DEFAULT NULL COMMENT '扩展字段值',
  PRIMARY KEY (`expand_id`) USING BTREE,
  KEY `ept_goods_expand_field_id_index` (`field_id`,`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='商品扩展信息';

--
-- Table structure for table `ept_goods_field`
--

DROP TABLE IF EXISTS `ept_goods_field`;
CREATE TABLE `ept_goods_field` (
  `field_id` bigint(20) NOT NULL COMMENT 'Id',
  `field_code` varchar(50)  DEFAULT NULL COMMENT '字段code',
  `field_name` varchar(100)  DEFAULT NULL COMMENT '字段名',
  `status` char(1)  DEFAULT '0' COMMENT '使用状态（0正常 1停用）',
  `is_del` char(1)  DEFAULT 'Y' COMMENT '可删除（N代表不可删 Y代表可删）',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `remark` varchar(100)  DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`field_id`) USING BTREE,
  UNIQUE KEY `AK_field_code` (`field_code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='商品字段管理';

--
-- Table structure for table `ept_price_tag`
--

DROP TABLE IF EXISTS `ept_price_tag`;
CREATE TABLE `ept_price_tag` (
  `tag_id` bigint(20) NOT NULL COMMENT '价签Id',
  `tag_code` varchar(18) NOT NULL COMMENT '价签code',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品Id',
  `station_id` bigint(20) NOT NULL COMMENT '所属基站/网关',
  `template_id` bigint(20) DEFAULT NULL COMMENT '模板Id',
  `mac` varchar(50) DEFAULT NULL COMMENT 'MAC地址',
  `tag_resolution` bigint(20) NOT NULL COMMENT '分辨率（尺寸）',
  `tag_color` varchar(15) NOT NULL COMMENT '价签颜色',
  `tag_model` varchar(20) DEFAULT NULL COMMENT '价签型号',
  `rssi` tinyint(3) unsigned NOT NULL DEFAULT 0 COMMENT '信号强度（0-100）',
  `binding_time` datetime DEFAULT NULL COMMENT '绑定时间',
  `last_update_time` datetime DEFAULT NULL COMMENT '最近刷新时间',
  `last_online_time` datetime DEFAULT NULL COMMENT '最后在线时间',
  `status` char(1) DEFAULT '1' COMMENT '状态（0在线 1离线）',
  `img_src` varchar(200) DEFAULT NULL COMMENT '价签预览图片(URL)',
  `refresh_times` int(11) DEFAULT NULL COMMENT '刷新次数',
  `centigrade` float(5,2) DEFAULT NULL COMMENT '摄氏温度',
  `soc` float(5,2) DEFAULT NULL COMMENT '剩余电量',
  `power` float(5,2) DEFAULT NULL COMMENT '功率',
  `rate` float(5,2) DEFAULT NULL COMMENT '速率',
  `fw_version` varchar(20) DEFAULT NULL COMMENT '固件版本',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `remark` varchar(50) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`tag_id`) USING BTREE,
  UNIQUE KEY `AK_tag_code` (`tag_code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='价签管理';

--
-- Table structure for table `ept_resolution`
--

DROP TABLE IF EXISTS `ept_resolution`;
CREATE TABLE `ept_resolution` (
  `resolution_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `width` smallint(10) NOT NULL DEFAULT 0 COMMENT '宽度',
  `height` smallint(10) NOT NULL DEFAULT 0 COMMENT '高度',
  `scale` float(5,2) DEFAULT NULL COMMENT '缩放比例（%）',
  `dpi` int(6) DEFAULT NULL COMMENT '价签DPI',
  `description` varchar(50)  DEFAULT NULL COMMENT '尺寸描述',
  `to_rotate` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否需要翻转（0：无须；1：需要）',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`resolution_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Table structure for table `ept_send_queue`
--

DROP TABLE IF EXISTS `ept_send_queue`;
CREATE TABLE `ept_send_queue` (
  `queue_id` bigint(20) NOT NULL COMMENT 'Id',
  `tag_code` varchar(20)  NOT NULL COMMENT '价签code',
  `tag_resolution` bigint(20) NOT NULL COMMENT '分辨率（尺寸）',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `goods_name` varchar(100)  DEFAULT NULL COMMENT '商品名称',
  `bar_code` varchar(100)  DEFAULT NULL COMMENT '条形码',
  `retail_price` decimal(6,2) DEFAULT NULL COMMENT '零售价',
  `station_num` varchar(15)  DEFAULT NULL COMMENT '基站编号',
  `send_time` datetime DEFAULT NULL COMMENT '下发时间',
  `retry_times` tinyint(2) DEFAULT NULL COMMENT '重发次数',
  `done_time` datetime DEFAULT NULL COMMENT '完成时间',
  `status` char(1)  DEFAULT '1' COMMENT '刷新状态(1待更新 2更新中 3已更新 4已过期)',
  `packet_sn` smallint(5) DEFAULT NULL COMMENT '包流号',
  `err_reason` varchar(50)  DEFAULT NULL COMMENT '下发异常原因',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`queue_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='下发队列';

--
-- Table structure for table `ept_station`
--

DROP TABLE IF EXISTS `ept_station`;
CREATE TABLE `ept_station` (
  `station_id` bigint(20) NOT NULL COMMENT 'Id',
  `station_num` varchar(15)  NOT NULL COMMENT '基站编号',
  `station_name` varchar(80)  NOT NULL COMMENT '基站名称',
  `station_ip` varchar(128)  DEFAULT NULL COMMENT '基站IP',
  `mac` varchar(50)  DEFAULT NULL COMMENT 'MAC地址',
  `status` char(1)  DEFAULT '1' COMMENT '状态（0在线 1离线）',
  `range_tag` int(6) DEFAULT NULL COMMENT '信号范围内价签',
  `send_times` int(11) DEFAULT NULL COMMENT '下发次数',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`station_id`) USING BTREE,
  UNIQUE KEY `AK_station_num` (`dept_id`,`station_num`) USING BTREE,
  UNIQUE KEY `AK_station_mac` (`mac`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='基站管理';

--
-- Table structure for table `ept_store`
--

DROP TABLE IF EXISTS `ept_store`;
CREATE TABLE `ept_store` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `parent_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '总店ID',
  `store_name` varchar(100) NOT NULL DEFAULT '' COMMENT '门店名称',
  `store_manager` varchar(20) NOT NULL DEFAULT '' COMMENT '管理人员',
  `telephone` varchar(11) NOT NULL DEFAULT '' COMMENT '联系电话',
  `equipment_count` int(11) NOT NULL DEFAULT 0 COMMENT '门店设备数',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `AK_store_name` (`store_name`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='门店';

--
-- Table structure for table `ept_template`
--

DROP TABLE IF EXISTS `ept_template`;
CREATE TABLE `ept_template` (
  `template_id` bigint(20) NOT NULL COMMENT '主键',
  `template_name` varchar(20)  NOT NULL COMMENT '模板名称',
  `template_resolution` bigint(20) NOT NULL COMMENT '价签分辨率（尺寸）',
  `template_color` varchar(5)  NOT NULL COMMENT '价签颜色',
  `template_data` longtext  DEFAULT NULL COMMENT '模板绘制数据',
  `scale` float(5,2) DEFAULT 1.00 COMMENT '缩放比例',
  `img_src` varchar(150)  DEFAULT NULL COMMENT '模板图片(URL)',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`template_id`) USING BTREE,
  UNIQUE KEY `AK_template_name` (`template_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='模板管理表';

--
-- Table structure for table `ept_firmware_version`
--
CREATE TABLE `ept_firmware` (
  `firmware_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `file_name` varchar(100) NOT NULL COMMENT '固件名称',
  `fw_version`varchar(20) NOT NULL COMMENT '固件版本',
  `resolution_id` bigint(20) NOT NULL COMMENT '尺寸ID',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`firmware_id`),
  UNIQUE KEY `ept_firmware_version_un` (`file_name`),
  KEY `ept_firmware_version_FK` (`resolution_id`),
  KEY `ept_firmware_dept_FK` (`dept_id`),
  CONSTRAINT `ept_firmware_version_FK` FOREIGN KEY (`resolution_id`) REFERENCES `ept_resolution` (`resolution_id`) ON DELETE CASCADE,
  CONSTRAINT `ept_firmware_dept_FK` FOREIGN KEY (`dept_id`) REFERENCES `ept_store` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='固件版本';
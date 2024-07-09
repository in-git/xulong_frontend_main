--
-- Table structure for table `ept_resolution`
--

CREATE TABLE `ept_resolution` (
  `resolution_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `width` smallint(5) NOT NULL DEFAULT 0 COMMENT '宽度',
  `height` smallint(5) NOT NULL DEFAULT 0 COMMENT '高度',
  `code` char(2) NULL DEFAULT NULL COMMENT '型号代码',
  `color` char(1) NULL DEFAULT '1' COMMENT '颜色 (0黑白 1黑白红 2黑白黄)',
  `scale` float(5,2) DEFAULT 1.00 COMMENT '缩放比例（%）',
  `dpi` int(6) DEFAULT NULL COMMENT '价签DPI',
  `mode` char(1) DEFAULT '0' COMMENT '颜色模式 (0：单色 1：全彩)',
  `description` varchar(50)  DEFAULT NULL COMMENT '尺寸描述',
  `rotate` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否需要翻转（0：无须 1：需要）',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`resolution_id`) USING BTREE,
  UNIQUE KEY (`code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Table structure for table `ept_firmware_version`
--

CREATE TABLE `ept_firmware` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `resolution_id` bigint(20) NOT NULL COMMENT '尺寸ID',
  `fw_version` varchar(20) NOT NULL COMMENT '固件版本',
  `fw_file` varchar(255) NOT NULL COMMENT '文件路径',
  `fw_md5` varchar(128) NOT NULL COMMENT '文件MD5',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY(`id`) USING BTREE,
  UNIQUE KEY (`resolution_id`,`fw_version`) USING BTREE,
  CONSTRAINT `ept_firmware_resolution_id_FK` FOREIGN KEY (`resolution_id`) REFERENCES `ept_resolution` (`resolution_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='固件版本';

--
-- Table structure for table `ept_store`
--

CREATE TABLE `ept_store` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `parent_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '总店ID',
  `store_name` varchar(100) NOT NULL DEFAULT '' COMMENT '门店名称',
  `store_manager` varchar(20) NOT NULL DEFAULT '' COMMENT '管理人员',
  `telephone` varchar(11) NOT NULL DEFAULT '' COMMENT '联系电话',
  `status` char(1)  DEFAULT '1' COMMENT '状态（0正常 1过期）',
  `renew` datetime NOT NULL DEFAULT current_timestamp() COMMENT '续费日期',
  `expire` datetime NULL COMMENT '到期日期',
  `details` varchar(255) DEFAULT '' NULL COMMENT '自定义参数',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `AK_store_name` (`store_name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='门店';

--
-- Table structure for table `ept_station`
--

CREATE TABLE `ept_station` (
  `station_id` bigint(20) NOT NULL COMMENT 'Id',
  `station_num` varchar(15)  NOT NULL COMMENT '基站编号',
  `station_name` varchar(80)  NOT NULL COMMENT '基站名称',
  `station_ip` varchar(128)  DEFAULT NULL COMMENT '基站IP',
  `mac` varchar(50)  DEFAULT NULL COMMENT 'MAC地址',
  `fw_version` varchar(100) DEFAULT '' COMMENT '固件版本',
  `fw_target` varchar(20) DEFAULT '' COMMENT '升级版本',
  `status` char(1)  DEFAULT '1' COMMENT '状态（0在线 1离线）',
  `range_tag` int(6) DEFAULT NULL COMMENT '信号范围内价签',
  `send_times` int(11) DEFAULT NULL COMMENT '下发次数',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`station_id`) USING BTREE,
  UNIQUE KEY `UK_station_num`(`station_num`) USING BTREE,
  KEY dept_id(`dept_id`,`station_num`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='基站管理';

--
-- Table structure for table `ept_goods`
--

CREATE TABLE `ept_goods` (
  `goods_id` bigint(20) NOT NULL COMMENT '商品Id',
  `sku` varchar(120) DEFAULT NULL COMMENT '商品SKU',
  `goods_name` varchar(200) DEFAULT NULL COMMENT '商品名称',
  `bar_code` varchar(32)  DEFAULT NULL COMMENT '条形码',
  `sales_unit` varchar(10)  DEFAULT NULL COMMENT '计价单位',
  `retail_price` decimal(12,2) DEFAULT NULL COMMENT '零售价',
  `member_price` decimal(12,2) DEFAULT NULL COMMENT '会员价',
  `sale_price` decimal(12,2) DEFAULT NULL COMMENT '促销价',
  `qrcode_url` varchar(255)  DEFAULT NULL COMMENT '二维码URL',
  `refresh_times` int(11) DEFAULT NULL COMMENT '刷新次数',
  `goods_photo` varchar(255)  DEFAULT NULL COMMENT '商品图片',
  `goods_video` varchar(255) DEFAULT NULL COMMENT '商品视频',
  `category` varchar(120) DEFAULT NULL COMMENT '商品类别',
  `department` varchar(100) DEFAULT '' COMMENT '部门',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`goods_id`) USING BTREE,
  UNIQUE KEY `AK_sku` (`dept_id`,`sku`) USING BTREE,
  UNIQUE KEY `AK_bar_code` (`dept_id`,`bar_code`) USING BTREE,
  KEY `ept_goods_index` (`dept_id`,`goods_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='商品管理';

--
-- Table structure for table `ept_goods_field`
--

CREATE TABLE `ept_goods_field` (
  `field_id` bigint(20) NOT NULL COMMENT 'Id',
  `field_code` varchar(50)  DEFAULT NULL COMMENT '字段code',
  `field_name` varchar(100)  DEFAULT NULL COMMENT '字段名',
  `field_type` char(1) DEFAULT '0' COMMENT '类型 (0文本 1数值 2图片)',
  `status` char(1)  DEFAULT '0' COMMENT '使用状态（0正常 1停用）',
  `is_del` char(1)  DEFAULT 'Y' COMMENT '可删除（N代表不可删 Y代表可删）',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `remark` varchar(100)  DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`field_id`) USING BTREE,
  UNIQUE KEY `ept_goods_field_index` (`dept_id`,`field_code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='商品字段管理';

--
-- Table structure for table `ept_goods_expand`
--

CREATE TABLE `ept_goods_expand` (
  `expand_id` bigint(20) NOT NULL COMMENT 'Id',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品Id',
  `field_id` bigint(20) DEFAULT NULL COMMENT '商品字段Id',
  `value` varchar(255) DEFAULT NULL COMMENT '扩展字段值',
  PRIMARY KEY (`expand_id`) USING BTREE,
  UNIQUE KEY `AK_goods_field` (`field_id`,`goods_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='商品扩展信息';

--
-- Table structure for table `ept_goods_category`
--
CREATE TABLE `ept_goods_category` (
  `category_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'Id',
  `category_name` varchar(100)  DEFAULT NULL COMMENT '名称',
  `status` char(1)  DEFAULT '0' COMMENT '使用状态（0正常 1停用）',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`category_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Table structure for table `ept_template`
--

CREATE TABLE `ept_template` (
  `template_id` bigint(20) NOT NULL COMMENT '主键',
  `template_name` varchar(100) COMMENT '模板名称',
  `template_color` varchar(5)  NOT NULL COMMENT '价签颜色',
  `template_data` longtext  DEFAULT NULL COMMENT '模板绘制数据',
  `scale` float(5,2) DEFAULT 1.00 COMMENT '缩放比例',
  `img_src` varchar(150)  DEFAULT NULL COMMENT '模板图片(URL)',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `resolution_id` bigint(20) NOT NULL COMMENT '价签分辨率（尺寸）',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`template_id`) USING BTREE,
  UNIQUE KEY `ept_template_un` (`dept_id`,`template_name`) USING BTREE,
  KEY `ept_template_resolution_id` (`dept_id`,`resolution_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='模板管理表';

--
-- Table structure for table `ept_price_tag`
--

CREATE TABLE `ept_price_tag` (
  `tag_id` bigint(20) NOT NULL COMMENT '价签Id',
  `tag_code` varchar(18) NOT NULL COMMENT '价签code',
  `goods_id` bigint(20) NULL COMMENT '商品Id',
  `station_id` bigint(20) NULL COMMENT '所属基站/网关',
  `template_id` bigint(20) DEFAULT NULL COMMENT '模板Id',
  `mac` varchar(50) DEFAULT NULL COMMENT 'MAC地址',
  `resolution_id` bigint(20) NOT NULL COMMENT '分辨率（尺寸）',
  `tag_color` varchar(15) NOT NULL COMMENT '价签颜色',
  `tag_model` varchar(20) DEFAULT NULL COMMENT '价签型号',
  `rssi` tinyint(3) unsigned NOT NULL DEFAULT 0 COMMENT '信号强度（0-100）',
  `bind_mode` char(1) DEFAULT '0' COMMENT '绑定模式(0自动 1手动)',
  `binding_time` datetime DEFAULT NULL COMMENT '绑定时间',
  `last_update_time` datetime DEFAULT NULL COMMENT '最近刷新时间',
  `last_online_time` datetime DEFAULT NULL COMMENT '最后在线时间',
  `status` char(1) DEFAULT '1' COMMENT '状态（0在线 1离线）',
  `img_src` varchar(200) DEFAULT NULL COMMENT '价签预览图片(URL)',
  `refresh_times` int(11) DEFAULT NULL COMMENT '刷新次数',
  `centigrade` float(5,2) DEFAULT NULL COMMENT '摄氏温度',
  `soc` int(11) NULL COMMENT '剩余电量',
  `power` float(5,2) DEFAULT NULL COMMENT '功率',
  `rate` float(5,2) DEFAULT NULL COMMENT '速率',
  `fw_version` varchar(20) DEFAULT NULL COMMENT '固件版本',
  `fw_target` varchar(20) DEFAULT '' COMMENT '升级版本',
  `location` varchar(100) DEFAULT '' COMMENT '位置',
  `n_last` BIGINT DEFAULT 0 NULL COMMENT '已刷新版本',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `remark` varchar(50) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`tag_id`) USING BTREE,
  UNIQUE KEY `AK_tag_code` (`tag_code`) USING BTREE,
  KEY `goods_id` (`goods_id`) USING BTREE,
  KEY `template_id` (`template_id`) USING BTREE,
  KEY `resolution_id` (`resolution_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='价签管理';

--
-- Table structure for table `ept_send_queue`
--

CREATE TABLE `ept_send_queue` (
  `queue_id` bigint(20) NOT NULL COMMENT 'Id',
  `tag_code` varchar(20)  NOT NULL COMMENT '价签code',
  `resolution_id` bigint(20) NOT NULL COMMENT '分辨率（尺寸）',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `goods_name` varchar(100)  DEFAULT NULL COMMENT '商品名称',
  `bar_code` varchar(100)  DEFAULT NULL COMMENT '条形码',
  `retail_price` decimal(8,2) DEFAULT NULL COMMENT '零售价',
  `station_num` varchar(15)  DEFAULT NULL COMMENT '基站编号',
  `send_time` datetime DEFAULT NULL COMMENT '下发时间',
  `retry_times` tinyint(2) DEFAULT NULL COMMENT '重发次数',
  `done_time` datetime DEFAULT NULL COMMENT '完成时间',
  `status` char(1)  DEFAULT '1' COMMENT '刷新状态(1待更新 2更新中 3已更新 4已过期)',
  `trigger_type` char(1) DEFAULT '0' COMMENT '触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)',
  `packet_sn` int(6) DEFAULT NULL COMMENT '包流号',
  `err` char(1) DEFAULT NULL COMMENT '下发异常原因',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`queue_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='下发队列';

--
-- Table structure for table `ept_saas`
--

CREATE TABLE `ept_saas` (
  `sid` varchar(32) NOT NULL COMMENT 'SID',
  `encrypt` varchar(32) NOT NULL COMMENT '密钥',
  `platform` varchar(20) NOT NULL COMMENT '名称',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态 (0启用 1停用)',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '更新时间',
  PRIMARY KEY (`sid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='saas平台信息';

--
-- Table structure for table `ept_saas_map`
--

CREATE TABLE `ept_saas_map` (
  `uid` varchar(32) NOT NULL COMMENT '商户UID',
  `parent_uid` varchar(32) NULL COMMENT '总商户UID',
  `platform` varchar(20) NOT NULL COMMENT '平台标识',
  `extend_params` text DEFAULT NULL COMMENT '自定义参数',
  `dept_id` bigint(20) NULL COMMENT '门店ID',
  `retry_tm` INT DEFAULT -1 NULL COMMENT '下次通知时间',
  `notice` varchar(255) NULL COMMENT '激活回调',
  `sid` varchar(32) NOT NULL COMMENT 'SID',
  `status` char(1) NOT NULL DEFAULT '1' COMMENT '状态 (0已注册 1审核中 2已注销)',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '更新时间',
  PRIMARY KEY (`uid`) USING BTREE,
  UNIQUE KEY (`dept_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台注册信息';

--
-- Table structure for table `ept_fonts`
--

CREATE TABLE `ept_fonts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(100) NOT NULL DEFAULT '' COMMENT '名称',
  `path` varchar(255) NOT NULL DEFAULT '' COMMENT '路径',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态(0有效 1无效)',
  `dept_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '门店ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `AK_name` (`dept_id`,`name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='字体';

--
-- Table structure for table `ept_jobs`
--

CREATE TABLE `ept_jobs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(100) NOT NULL DEFAULT '' COMMENT '计划名称',
  `type` char(1) NOT NULL DEFAULT '0' COMMENT '计划类型(0单次 1每天 2自定义日期 3星期)',
  `start` time DEFAULT 0 COMMENT '开始时间',
  `stop`  time DEFAULT 0 COMMENT '结束时间',
  `details` longtext COMMENT '自定义参数',
  `time_zone` varchar(20) DEFAULT '' COMMENT '时区',
  `exec_state` char(1) DEFAULT '0' COMMENT '执行状态（0:待执行 1:已执行 2:已终止 3:已过期 4:已丢弃）',
  `status` char(1) NULL DEFAULT '1' COMMENT '状态(0启用 1停用)',
  `dept_id` bigint(20) NOT NULL COMMENT '门店ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `ept_jobs_name_index` (`dept_id`,`name`,`status`) USING BTREE,
  KEY `ept_jobs_tm_index` (`start`,`stop`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='计划任务';
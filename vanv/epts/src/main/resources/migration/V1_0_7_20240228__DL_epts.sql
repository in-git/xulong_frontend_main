--
-- Table structure for table `ept_resource_size`
--

CREATE TABLE `ept_resource_size` (
    `size_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `size_desc` varchar(100) NULL DEFAULT '' COMMENT '描述',
    `width` int(11) NOT NULL DEFAULT 0 COMMENT '宽度',
    `height` int(11) NOT NULL DEFAULT 0 COMMENT '高度',
    `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
    `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
    PRIMARY KEY (`size_id`) USING BTREE,
    UNIQUE KEY `UK_size`(`width`,`height`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='素材尺寸';

--
-- Table structure for table `ept_resource_library`
--

CREATE TABLE `ept_resource_library` (
  `res_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) NOT NULL DEFAULT '' COMMENT '名称',
  `type` char(1) NOT NULL DEFAULT '0' COMMENT '类型（0图片 1视频 2字体 3文档 4归档 5其他）',
  `lang` varchar(4) NOT NULL DEFAULT 'zh' COMMENT '语种支持（eg:zh、en...）',
  `word` varchar(255) NULL DEFAULT '' COMMENT '关键词',
  `uri` varchar(255) NOT NULL DEFAULT '' COMMENT 'URL',
  `cover` varchar(255) NOT NULL DEFAULT '' COMMENT '封面',
  `md5` varchar(32) NOT NULL DEFAULT '' COMMENT 'MD5',
  `format` varchar(20) NULL DEFAULT NULL COMMENT '格式',
  `bytes` bigint(20) NOT NULL DEFAULT 0 COMMENT '字节大小',
  `share` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）',
  `mode` char(1) NOT NULL DEFAULT '0' COMMENT '模式(0 LCD 1 ESL)',
  `status` char(1)  DEFAULT '1' COMMENT '状态（0生效 1审核中 2驳回）',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `size_id` bigint(20) NOT NULL COMMENT '素材尺寸',
  `reason` varchar(255) NULL DEFAULT '' COMMENT '原因',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`res_id`) USING BTREE,
  UNIQUE KEY `UK_name`(`dept_id`,`name`) USING BTREE,
  CONSTRAINT `ept_resource_library_size_id_FK` FOREIGN KEY (`size_id`) REFERENCES `ept_resource_size` (`size_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='素材库';

--
-- Table structure for table `ept_media_device`
--

CREATE TABLE `ept_media_device` (
    `media_id` varchar(18) NOT NULL COMMENT '设备编码',
    `mac` varchar(50) DEFAULT NULL COMMENT 'MAC地址',
    `status` char(1) DEFAULT '1' COMMENT '状态（0在线 1离线）',
    `location` varchar(100) DEFAULT '' COMMENT '位置',
    `uri` varchar(200) DEFAULT NULL COMMENT 'URL',
    `ref` json DEFAULT NULL COMMENT '多商品绑定',
    `label` varchar(120) NULL DEFAULT NULL COMMENT '标签',
    `refresh_times` int(11) DEFAULT NULL COMMENT '刷新次数',
    `last_update_time` datetime DEFAULT NULL COMMENT '最近更新时间',
    `last_online_time` datetime DEFAULT NULL COMMENT '最后在线时间',
    `template_id` bigint(20) DEFAULT NULL COMMENT '模板Id',
    `resp` json DEFAULT NULL COMMENT '响应报文',
    `publish` json DEFAULT NULL COMMENT '广告',
    `idle` char(1) DEFAULT '0' COMMENT '空闲(0是 1否)',
    `resolution_id` bigint(20) NOT NULL COMMENT '尺寸',
    `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
    `n_last` bigint(20) DEFAULT 0 NULL COMMENT '数据版本',
    `fw_version` varchar(20) DEFAULT NULL COMMENT '固件版本',
    `fw_target` varchar(20) DEFAULT NULL COMMENT '升级版本',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
    `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
    PRIMARY KEY (`media_id`) USING BTREE,
    KEY `ept_rgb_device_resolution_index` (`dept_id`,`resolution_id`) USING BTREE,
    KEY `ept_rgb_device_location_index` (`dept_id`,`location`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='LCD设备';

--
-- Table structure for table `ept_lcd_queue`
--

CREATE TABLE `ept_media_queue` (
  `queue_id` bigint(20) NOT NULL COMMENT 'ID',
  `media_id` varchar(18)  NOT NULL COMMENT '编码',
  `resolution_id` bigint(20) NOT NULL COMMENT '分辨率',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `goods_name` varchar(100)  DEFAULT NULL COMMENT '商品名称',
  `bar_code` varchar(100)  DEFAULT NULL COMMENT '条形码',
  `retail_price` decimal(8,2) DEFAULT NULL COMMENT '零售价',
  `member_price` decimal(8,2) DEFAULT NULL COMMENT '会员价',
  `sale_price` decimal(8,2) DEFAULT NULL COMMENT '促销价',
  `send_time` datetime DEFAULT NULL COMMENT '下发时间',
  `done_time` datetime DEFAULT NULL COMMENT '完成时间',
  `retry_times` tinyint(2) DEFAULT NULL COMMENT '重试次数',
  `status` char(1)  DEFAULT '1' COMMENT '刷新状态(1待更新 2更新中 3已更新 4已超时)',
  `trigger_type` char(1) DEFAULT '0' COMMENT '触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)',
  `n_last` bigint(20) DEFAULT 0 NULL COMMENT '数据版本',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
   PRIMARY KEY (`queue_id`) USING BTREE
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='LCD下发记录';

--
-- Table structure for table `ept_upgrade_queue`
--

CREATE TABLE `ept_queue_upgrade` (
  `queue_id` bigint(20) NOT NULL COMMENT 'ID',
  `tag_code` varchar(20)  NOT NULL COMMENT '编码',
  `station_num` varchar(15)  DEFAULT NULL COMMENT '基站编号',
  `send_time` datetime DEFAULT NULL COMMENT '下发时间',
  `done_time` datetime DEFAULT NULL COMMENT '完成时间',
  `retry_times` tinyint(2) DEFAULT NULL COMMENT '重试次数',
  `fw_version` varchar(20) NOT NULL COMMENT '固件版本',
  `fw_target` varchar(20) DEFAULT '' COMMENT '升级版本',
  `status` char(1)  DEFAULT '1' COMMENT '刷新状态(1待升级 2升级中 3已升级 4已超时)',
  `username` varchar(32) NOT NULL COMMENT '账号',
  `operator` varchar(64)  DEFAULT NULL COMMENT '操作人',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
   PRIMARY KEY (`queue_id`) USING BTREE
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='升级记录';

--
-- Table structure for table `ept_light_queue`
--

CREATE TABLE `ept_queue_light` (
  `queue_id` bigint(20) NOT NULL COMMENT 'ID',
  `tag_code` varchar(20)  NOT NULL COMMENT '编码',
  `station_num` varchar(15)  DEFAULT NULL COMMENT '基站编号',
  `light_times` tinyint(2) DEFAULT NULL COMMENT '闪灯次数',
  `send_time` datetime DEFAULT NULL COMMENT '下发时间',
  `done_time` datetime DEFAULT NULL COMMENT '完成时间',
  `retry_times` tinyint(2) DEFAULT NULL COMMENT '重试次数',
  `status` char(1)  DEFAULT '1' COMMENT '刷新状态(1指令待发送 2指令发送中 3指令已完成 4指令已超时)',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
   PRIMARY KEY (`queue_id`) USING BTREE
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='闪灯记录';

--
-- Table structure for table `ept_goods_record`
--
CREATE TABLE `ept_goods_record` (
  `record_id` bigint(20) NOT NULL COMMENT 'ID',
  `goods_id`  bigint(20) NOT NULL  DEFAULT 0 COMMENT '商品ID',
  `goods_name` varchar(100) DEFAULT NULL COMMENT '商品名称',
  `platform`   varchar(20) NOT NULL DEFAULT 'SUNLUX' COMMENT '来源标识',
  `raw_data` text NOT NULL COMMENT '原始数据',
  `post_data` text NOT NULL COMMENT '提交数据',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `username` varchar(32) NOT NULL COMMENT '账号',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`record_id`) USING BTREE
)ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='变价记录';

--
-- Table structure for table `ept_app_version`
--

CREATE TABLE `ept_app_version` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(50) NOT NULL COMMENT '版本名称',
  `version` bigint(20) NOT NULL COMMENT '版本号',
  `bytes` bigint(20) DEFAULT 0 COMMENT '文件大小',
  `uri` varchar(255) NOT NULL DEFAULT '' COMMENT '链接',
  `platform` char(1) NOT NULL DEFAULT '0' COMMENT '平台(0:Android 1:IOS)',
  `force_update` char(1) NOT NULL DEFAULT '1' COMMENT '强制更新 (0:是 1:否)',
  `note` varchar(255) NULL DEFAULT '' COMMENT '更新明细',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_time` datetime DEFAULT current_timestamp() COMMENT '更新时间',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY (`name`,`platform`) USING BTREE
)ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'APP版本信息';

--
-- Table structure for table `ept_popularize`
--
CREATE TABLE `ept_publicize`(
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(120) NOT NULL DEFAULT '' COMMENT '广告名称',
  `publicize_size` varchar(20) NOT NULL DEFAULT '800*450' COMMENT '广告尺寸',
  `materials` json NOT NULL COMMENT '投放素材',
  `materials_bytes` bigint(11) NOT NULL DEFAULT 0 COMMENT '内容大小',
  `type` char(1) NOT NULL DEFAULT '0' COMMENT '目标类型(0选择设备 1全部设备 2分组设备)',
  `time_zone` varchar(20) DEFAULT '' COMMENT '时区',
  `time_type` char(1) DEFAULT '0' COMMENT '触发类型(0单次 1每天 2自定义日期 3星期)',
  `week` varchar(15) DEFAULT '' COMMENT '星期',
  `objects` json NOT NULL COMMENT '投放对象',
  `publish_time` json NOT NULL COMMENT '投放时间',
  `publish_status` char(1) NOT NULL DEFAULT '1' COMMENT '投放状态 (0投放中 1未投放)',
  `dept_id` bigint(20)  DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY (`name`,`dept_id`) USING BTREE
)engine = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '广告投放';


--
-- Table structure for table `ept_media_queue_h`
--

CREATE TABLE `ept_media_queue_h` (
  `queue_id` bigint(20) NOT NULL COMMENT 'ID',
  `media_id` varchar(18)  NOT NULL COMMENT '编码',
  `resolution_id` bigint(20) NOT NULL COMMENT '分辨率',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `goods_name` varchar(100)  DEFAULT NULL COMMENT '商品名称',
  `bar_code` varchar(100)  DEFAULT NULL COMMENT '条形码',
  `retail_price` decimal(8,2) DEFAULT NULL COMMENT '零售价',
  `member_price` decimal(8,2) DEFAULT NULL COMMENT '会员价',
  `sale_price` decimal(8,2) DEFAULT NULL COMMENT '促销价',
  `send_time` datetime DEFAULT NULL COMMENT '下发时间',
  `done_time` datetime DEFAULT NULL COMMENT '完成时间',
  `retry_times` tinyint(2) DEFAULT NULL COMMENT '重试次数',
  `status` char(1)  DEFAULT '1' COMMENT '刷新状态(1待更新 2更新中 3已更新 4已超时)',
  `trigger_type` char(1) DEFAULT '0' COMMENT '触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)',
  `n_last` bigint(20) DEFAULT 0 NULL COMMENT '数据版本',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
   PRIMARY KEY (`queue_id`) USING BTREE
)ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='LCD下发记录';

--
-- Table structure for table `ept_send_queue_h`
--

CREATE TABLE `ept_send_queue_h` (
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
  `times` int(11) DEFAULT 0 COMMENT '次数',
  `batch_name` varchar(20) DEFAULT '' COMMENT '批次号',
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
-- Table structure for table `ept_theme_component`
--

CREATE TABLE `ept_theme_component` (
  `component_id` bigint(20) NOT NULL COMMENT '主键',
  `component_name` varchar(100) COMMENT '组件名称',
  `components` longtext  DEFAULT NULL COMMENT '组件内容',
  `width` smallint(5) NOT NULL DEFAULT 0 COMMENT '宽度',
  `height` smallint(5) NOT NULL DEFAULT 0 COMMENT '高度',
  `scale` float(5,2) DEFAULT 1.00 COMMENT '缩放比例',
  `img_src` varchar(150)  DEFAULT NULL COMMENT '组件(URL)',
  `major` char(1) DEFAULT '0' COMMENT '标识（0主体 1关联）',
  `ref` json DEFAULT NULL COMMENT '关联组件',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_by` varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`component_id`) USING BTREE,
  UNIQUE KEY (`dept_id`,`component_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='主题组件';

--
-- Table structure for table `ept_theme_template`
--

CREATE TABLE `ept_theme_template` (
  `theme_id` bigint(20) NOT NULL COMMENT '主键',
  `theme_name` varchar(100) NOT NULL COMMENT '模板名称',
  `scale` float(5,2) DEFAULT 1.00 COMMENT '缩放比例',
  `width` int(11) NOT NULL COMMENT '宽度',
  `height` int(11) NOT NULL COMMENT '高度',
  `background` varchar(200) NOT NULL DEFAULT '' COMMENT '背景链接',
  `texture` varchar(200) NOT NULL DEFAULT '' COMMENT '纹理链接',
  `image` json NOT NULL COMMENT '图片',
  `img_src` varchar(150)  DEFAULT NULL COMMENT '主题(URL)',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_time` datetime DEFAULT current_timestamp() COMMENT '更新时间',
   PRIMARY KEY (`theme_id`) USING BTREE,
   UNIQUE KEY (`theme_name`,`dept_id`) USING BTREE
)ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '主题模板';
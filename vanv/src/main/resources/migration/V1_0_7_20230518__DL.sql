-- 用户
ALTER TABLE `sys_user` ADD `lang` varchar(2) DEFAULT 'en' COMMENT '语言';
ALTER TABLE `sys_user` CHANGE `lang` `lang` varchar(2) DEFAULT 'en' COMMENT '语言' AFTER avatar;

-- 门店期限
ALTER TABLE `ept_store` ADD `status` char(1)  DEFAULT '1' COMMENT '状态（0正常 1过期）';
ALTER TABLE `ept_store` CHANGE `status` `status` char(1)  DEFAULT '1' COMMENT '状态（0正常 1过期）' AFTER `telephone`;
ALTER TABLE `ept_store` ADD `renew` datetime NOT NULL DEFAULT current_timestamp() COMMENT '续费日期';
ALTER TABLE `ept_store` CHANGE `renew` `renew` datetime NOT NULL DEFAULT current_timestamp() COMMENT '续费日期' AFTER `status`;
ALTER TABLE `ept_store` ADD `expire` datetime COMMENT '到期日期';
ALTER TABLE `ept_store` CHANGE `expire` `expire` datetime COMMENT '到期日期' AFTER `renew`;
ALTER TABLE `ept_store` ADD details varchar(255) DEFAULT '' NULL COMMENT '自定义参数';
ALTER TABLE `ept_store` CHANGE details details varchar(255) DEFAULT '' NULL COMMENT '自定义参数' AFTER `expire`;

-- 基站
ALTER TABLE `ept_station` ADD  UNIQUE KEY `UK_station_num`(`station_num`) USING BTREE;

-- 价签
ALTER TABLE `ept_price_tag` MODIFY COLUMN soc int(11) NULL COMMENT '剩余电量';
ALTER TABLE ept_price_tag MODIFY COLUMN station_id bigint(20) NULL COMMENT '所属基站/网关';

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
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态(0生效 1停用)',
  `dept_id` bigint(20) NOT NULL COMMENT '门店ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `ept_jobs_name_index` (`dept_id`,`name`,`status`) USING BTREE,
  KEY `ept_jobs_tm_index` (`start`,`stop`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='计划任务';
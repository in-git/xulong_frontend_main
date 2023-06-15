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
ALTER TABLE `ept_price_tag` MODIFY COLUMN station_id bigint(20) NULL COMMENT '所属基站/网关';

-- 下发队列
UPDATE `ept_send_queue` SET err = '0' WHERE err = 'offline';
UPDATE `ept_send_queue` SET err = '1' WHERE err = 'send';
UPDATE `ept_send_queue` SET err = '2' WHERE err = 'unanswered';
UPDATE `ept_send_queue` SET err = '3' WHERE err = 'cache_deleted';
UPDATE `ept_send_queue` SET err = '4' WHERE err = 'not_bind_station';

ALTER TABLE `ept_send_queue` MODIFY COLUMN err char(1) DEFAULT NULL COMMENT '下发异常原因';
ALTER TABLE `ept_send_queue` ADD `trigger_type` char(1) DEFAULT '0' COMMENT '触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)';
ALTER TABLE `ept_send_queue` CHANGE `trigger_type` `trigger_type` char(1) DEFAULT '0' COMMENT '触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)' AFTER status;

-- 修改字段
ALTER TABLE `sys_logininfor` CHANGE `info_id` `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID';
ALTER TABLE `sys_logininfor` CHANGE `login_location` `location` varchar(255) DEFAULT '' COMMENT '地点';
ALTER TABLE `sys_logininfor` CHANGE `login_time` `login_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '时间';

ALTER TABLE `sys_oper_log` CHANGE `oper_id` `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID';
ALTER TABLE `sys_oper_log` CHANGE `oper_name` `user_name` varchar(50)  DEFAULT '' COMMENT '账号';
ALTER TABLE `sys_oper_log` CHANGE `oper_ip` `ip` varchar(128) DEFAULT '' COMMENT 'IP';
ALTER TABLE `sys_oper_log` CHANGE `oper_location` `location` varchar(255) DEFAULT '' COMMENT '地点';
ALTER TABLE `sys_oper_log` CHANGE `oper_param` `opera_param` longtext DEFAULT NULL COMMENT '请求参数';
ALTER TABLE `sys_oper_log` CHANGE `json_result` `details` longtext DEFAULT NULL COMMENT '响应结果';
ALTER TABLE `sys_oper_log` CHANGE `oper_time` `opera_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '时间';
-- 删除字段
ALTER TABLE `sys_oper_log` DROP `dept_name`;
ALTER TABLE `sys_oper_log` DROP `oper_url`;
ALTER TABLE `sys_oper_log` DROP `error_msg`;
ALTER TABLE `sys_oper_log` DROP PRIMARY KEY , ADD PRIMARY KEY ( `id` );
-- 清空重置ID
TRUNCATE TABLE `sys_oper_log`;
TRUNCATE TABLE `sys_logininfor`;
-- 更改表名
ALTER TABLE `sys_oper_log`  RENAME TO sys_opera_log;
ALTER TABLE `sys_logininfor`  RENAME TO sys_login_log;

-- 合并定时任务
INSERT INTO sys_job VALUES(100,'定时任务','DEFAULT','sysTask.timer(10,3,10)','0/30 * * * * ?','3','1','0','super_xl','2023-06-12 17:21:17',NULL,'2023-06-13 09:05:21','每30秒执行一次，定期检查离线、过期、重发任务');
-- 停用其他任务
UPDATE `sys_job` SET status = '1' WHERE job_id <> 100;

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
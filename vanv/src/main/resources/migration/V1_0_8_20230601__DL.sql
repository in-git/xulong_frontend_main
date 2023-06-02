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
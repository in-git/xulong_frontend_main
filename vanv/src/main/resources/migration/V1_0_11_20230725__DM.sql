-- 删除冗余表
DROP TABLE IF EXISTS `sys_dept`;
DROP TABLE IF EXISTS `sys_role_dept`;
DROP TABLE IF EXISTS `sys_dict_data`;
DROP TABLE IF EXISTS `sys_dict_type`;
DROP TABLE IF EXISTS `gen_table_column`;
DROP TABLE IF EXISTS `gen_table`;
-- 角色
ALTER TABLE `sys_role` DROP `dept_check_strictly`;
ALTER TABLE `sys_role` CHANGE `role_sort` `role_sort` int(11) NULL DEFAULT 0 COMMENT '显示顺序';
ALTER TABLE `sys_role` CHANGE `data_scope` `data_scope` char(1) NULL DEFAULT '1' COMMENT '数据范围（0：全部数据权限 1：自身数据权限 2：自身及以下数据权限）';
ALTER TABLE `sys_role` CHANGE `status` `status` char(1) NULL DEFAULT '0' COMMENT '角色状态（0正常 1停用）';
ALTER TABLE `sys_role` ADD `dept_id` bigint(20)  DEFAULT 0 COMMENT '门店索引' AFTER `status`;
-- 约束
ALTER TABLE `sys_role` ADD CONSTRAINT sys_role_key_un UNIQUE KEY (`role_key`);
-- 索引
ALTER TABLE `sys_role` ADD KEY `sys_role_id_index` (`role_id`,`dept_id`);
-- 计划任务
ALTER TABLE `ept_jobs` CHANGE `status` `status` char(1) NULL DEFAULT '1' COMMENT '状态(0启用 1停用)';
ALTER TABLE `ept_jobs` ADD `time_zone` varchar(20) DEFAULT '' COMMENT '时区' AFTER `details`;
ALTER TABLE `ept_jobs` ADD `exec_state` char(1) DEFAULT '0' COMMENT '执行状态（0:待执行 1:已执行 2:已终止 3:已过期 4:已丢弃）' AFTER `time_zone`;
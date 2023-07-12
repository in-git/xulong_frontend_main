-- 删除约束
ALTER TABLE `ept_resolution` DROP KEY AK_wh_dip;
-- 型号
ALTER TABLE `ept_resolution` ADD `code` char(2) NULL DEFAULT NULL COMMENT '型号代码';
ALTER TABLE `ept_resolution` CHANGE `code` `code` char(2) NULL DEFAULT NULL COMMENT '型号代码' AFTER `height`;
-- 颜色
ALTER TABLE `ept_resolution` ADD `color` char(1) NOT NULL DEFAULT '1' COMMENT '颜色 (0黑白 1黑白红 2黑白黄)';
ALTER TABLE `ept_resolution` CHANGE `color` `color` varchar(4) NOT NULL DEFAULT '1' COMMENT '颜色' AFTER `code`;
-- 约束
ALTER TABLE `ept_resolution` ADD CONSTRAINT ept_resolution_un UNIQUE KEY (code);
-- 删除约束
alter table `ept_station` DROP KEY AK_station_num;
alter table `ept_station` DROP KEY AK_station_mac;
alter table `ept_station` DROP KEY dept_id;
ALTER TABLE `ept_station` ADD  KEY dept_id(`dept_id`,`station_num`) USING BTREE;
-- 版本
ALTER TABLE `ept_station` ADD `fw_version` varchar(100) DEFAULT '' COMMENT '固件版本';
ALTER TABLE `ept_station` CHANGE `fw_version` `fw_version` varchar(100)  DEFAULT '' COMMENT '固件版本' AFTER `mac`;

-- 升级版本
ALTER TABLE `ept_price_tag` ADD `fw_target` varchar(20) DEFAULT '' COMMENT '升级版本';
ALTER TABLE `ept_price_tag` CHANGE `fw_target` `fw_target` varchar(20) DEFAULT '' COMMENT '升级版本' AFTER `fw_version`;

-- 更新尺寸数据
update ept_resolution set `code` = '02', description ='2.9"' where resolution_id  = 1580814846643662850;
update ept_resolution set `code` = '07', description ='2.13"' where resolution_id  = 1593127636118802434;
update ept_resolution set `code` = '12', description ='4.2"' where resolution_id  = 1595254817724825602;
update ept_resolution set `code` = '17', description ='1.54"' where resolution_id  = 1595254639005532161;
update ept_resolution set `code` = '22', description ='7.5"' where resolution_id  = 1620348894927826946;
update ept_resolution set `code` = '27', description ='3.7"' where resolution_id  = 1627995755129999361;
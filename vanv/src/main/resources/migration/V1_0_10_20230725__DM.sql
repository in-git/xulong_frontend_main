-- 模版
ALTER TABLE `ept_template` CHANGE `template_name` `template_name` varchar(100) COMMENT '模板名称';
-- 商品
ALTER TABLE `ept_goods` ADD `department` varchar(100) DEFAULT '' COMMENT '部门';
ALTER TABLE `ept_goods` CHANGE `department` `department` varchar(100) DEFAULT '' COMMENT '部门' AFTER `goods_photo`;
-- 价签
ALTER TABLE `ept_price_tag` ADD `location` varchar(100) DEFAULT '' COMMENT '地点';
ALTER TABLE `ept_price_tag` CHANGE `location` `location` varchar(100) DEFAULT '' COMMENT '位置' AFTER `fw_target`;

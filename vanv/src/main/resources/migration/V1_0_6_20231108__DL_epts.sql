-- 用户
ALTER TABLE `sys_user` ADD `timezone` varchar(100) DEFAULT '' COMMENT '时区' AFTER `lang`;
-- 商品
ALTER TABLE `ept_goods` ADD `share` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `department`;
ALTER TABLE `ept_goods` ADD KEY `ept_barcode_index` (`bar_code`) USING BTREE;
ALTER TABLE `ept_goods` ADD KEY `ept_sku_index` (`sku`) USING BTREE;
ALTER TABLE `ept_goods` ADD KEY `ept_name_index` (`goods_name`) USING BTREE;
-- 商品字段
ALTER TABLE `ept_goods_field` ADD `share` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `is_del`;
ALTER TABLE `ept_goods_field` ADD KEY `ept_field_code_index` (`field_code`) USING BTREE;
-- 商品类别
ALTER TABLE `ept_goods_category` ADD `share` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `category_name`;
ALTER TABLE `ept_goods_category` ADD `is_del` char(1)  DEFAULT 'Y' COMMENT '可删除（N代表不可删 Y代表可删）' AFTER `share`;
-- 模版
ALTER TABLE `ept_template` ADD `field_id` bigint(20) DEFAULT NULL COMMENT '绑定字段' AFTER `img_src`;
ALTER TABLE `ept_template` ADD `share` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `field_id`;
ALTER TABLE `ept_template` ADD `major` char(1) DEFAULT '0' COMMENT '标识（0主体 1关联）' AFTER `share`;
ALTER TABLE `ept_template` ADD KEY `ept_template_name_index` (`template_name`) USING BTREE;
-- 门店
ALTER TABLE `ept_store` ADD `store_no` varchar(12) DEFAULT NULL COMMENT '门店编号' AFTER `store_manager`;
ALTER TABLE `ept_store` ADD UNIQUE KEY `AK_no` (`store_no`) USING BTREE;
-- 推送次数
ALTER TABLE `ept_send_queue` ADD `times` int(11) DEFAULT 0 COMMENT '次数' AFTER `retry_times`;
ALTER TABLE `ept_send_queue` ADD `batch_name` varchar(20) DEFAULT '' COMMENT '批次名称' AFTER `times`;
-- 基站
ALTER TABLE `ept_station` ADD KEY `ept_station_index` (`dept_id`,`station_name`) USING BTREE;
ALTER TABLE `ept_station` ADD KEY `ept_name_index` (`station_name`) USING BTREE;
-- 价签
ALTER TABLE `ept_price_tag` ADD KEY `ept_location_index` (`location`) USING BTREE;


--
-- Table structure for table `ept_template_ref`
--

CREATE TABLE `ept_template_ref` (
  `template_id` bigint(20) NOT NULL COMMENT '主键',
  `template_ref_id` bigint(20) NOT NULL COMMENT '关联模版',
  `template_ref_name` varchar(20) NOT NULL COMMENT '关联字段',
  PRIMARY KEY (`template_id`,`template_ref_id`) USING BTREE,
  CONSTRAINT `ept_template_id_FK` FOREIGN KEY (`template_id`) REFERENCES `ept_template` (`template_id`) ON DELETE CASCADE,
  CONSTRAINT `ept_template_ref_id_FK` FOREIGN KEY (`template_ref_id`) REFERENCES `ept_template` (`template_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='模版关联';
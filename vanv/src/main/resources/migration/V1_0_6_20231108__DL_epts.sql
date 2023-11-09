-- 商品
ALTER TABLE `ept_goods` ADD `genre` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `department`;
-- 商品字段
ALTER TABLE `ept_goods_field` ADD `genre` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `is_del`;
-- 商品类别
ALTER TABLE `ept_goods_category` ADD `genre` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `category_name`;
ALTER TABLE `ept_goods_category` ADD `is_del` char(1)  DEFAULT 'Y' COMMENT '可删除（N代表不可删 Y代表可删）' AFTER `genre`;
-- 模版
ALTER TABLE `ept_template` ADD `field_id` bigint(20) DEFAULT NULL COMMENT '绑定字段' AFTER `img_src`;
ALTER TABLE `ept_template` ADD `genre` char(1) DEFAULT '0' COMMENT '类型（0私有 1拷贝 2共享）' AFTER `field_id`;
-- 基站
ALTER TABLE `ept_station` ADD `station_xid` bigint(20) DEFAULT NULL COMMENT '备选基站ID' AFTER `mac`;
-- 门店
ALTER TABLE `ept_store` ADD `store_no` varchar(12) DEFAULT NULL COMMENT '门店编号' AFTER `store_manager`;
ALTER TABLE `ept_store` ADD UNIQUE KEY `AK_no` (`store_no`) USING BTREE;
-- 队列
ALTER TABLE `ept_send_queue` ADD `times` int(11) DEFAULT 0 COMMENT '次数' AFTER `retry_times`;
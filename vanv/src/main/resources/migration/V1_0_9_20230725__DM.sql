-- 商品
ALTER TABLE `ept_goods` MODIFY COLUMN `goods_name` varchar(100) DEFAULT NULL COMMENT '商品名称';
-- 商品字段
ALTER TABLE `ept_goods_field` ADD `type` char(1) DEFAULT '0' COMMENT '类型 (0文本 1数值 2图片)';
ALTER TABLE `ept_goods_field` CHANGE `type` `type` char(1) DEFAULT '0' COMMENT '类型 (0文本 1数值 2图片)' AFTER `field_name`;
-- 商品字段值
ALTER TABLE `ept_goods_expand` MODIFY COLUMN `value` varchar(255) DEFAULT NULL COMMENT '扩展字段值';
-- 商品
ALTER TABLE `ept_goods` MODIFY COLUMN bar_code varchar(120) NULL COMMENT '条形码';
ALTER TABLE `ept_goods` CHANGE sales_unit sales_unit varchar(10) NULL COMMENT '计价单位' AFTER sale_price;

ALTER TABLE `ept_goods` ADD `specif` varchar(100) DEFAULT NULL COMMENT '规格' AFTER `sales_unit`;
ALTER TABLE `ept_goods` ADD `grade` varchar(100) DEFAULT NULL COMMENT '等级' AFTER `specif`;
ALTER TABLE `ept_goods` ADD `origin` varchar(100) DEFAULT NULL COMMENT '产地' AFTER `grade`;
ALTER TABLE `ept_goods` ADD `stock` int(11) DEFAULT NULL COMMENT '库存' AFTER `origin`;
ALTER TABLE `ept_goods` ADD `model` varchar(100) DEFAULT NULL COMMENT '型号' AFTER `stock`;
ALTER TABLE `ept_goods` ADD `item_no` varchar(100) DEFAULT NULL COMMENT '货号' AFTER `model`;
ALTER TABLE `ept_goods` ADD `promotion_begin` varchar(25) DEFAULT NULL COMMENT '促销开始' AFTER `item_no`;
ALTER TABLE `ept_goods` ADD `promotion_end` varchar(25) DEFAULT NULL COMMENT '促销结束' AFTER `promotion_begin`;
ALTER TABLE `ept_goods` ADD `production_date` varchar(25) DEFAULT NULL COMMENT '生产日期' AFTER `promotion_end`;
ALTER TABLE `ept_goods` ADD `warehouse` varchar(100) DEFAULT NULL COMMENT '仓库' AFTER `production_date`;
ALTER TABLE `ept_goods` ADD `freight_space` varchar(100) DEFAULT NULL COMMENT '仓位' AFTER `warehouse`;
ALTER TABLE `ept_goods` ADD `shelf_life` varchar(100) DEFAULT NULL COMMENT '保质期' AFTER `freight_space`;
ALTER TABLE `ept_goods` ADD `mode` varchar(100) DEFAULT NULL COMMENT '模式' AFTER `shelf_life`;

INSERT INTO `ept_goods_field` VALUES
(1446682826434015243,'specif','规格','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434016874,'grade','等级','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434017213,'origin','产地','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434018403,'stock','库存','1','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434019318,'model','型号','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434020412,'goodsNumber','货号','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021043,'promotionBegin','促销开始','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021534,'promotionEnd','促销结束','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021721,'productionDate','生产日期','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021806,'warehouse','仓库','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021813,'freightSpace','仓位','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021911,'shelfLife','保质期','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL),
(1446682826434021925,'mode','模式','0','0','N',NULL,'DEFAULT','dev','2023-11-01 10:27:32',NULL,NULL);
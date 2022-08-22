
-- ----------------------------
-- Table structure for ept_goods
-- ----------------------------
DROP TABLE IF EXISTS `ept_goods`;
CREATE TABLE `ept_goods`
(
    `goods_id`      bigint(20)                                                    NOT NULL COMMENT '商品Id',
    `goods_name`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品名称',
    `bar_code`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '条形码',
    `sales_unit`    varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '计价单位',
    `retail_price`  decimal(6, 2)                                                 NULL DEFAULT NULL COMMENT '零售价',
    `member_price`  decimal(6, 2)                                                 NULL DEFAULT NULL COMMENT '会员价',
    `sale_price`    decimal(6, 2)                                                 NULL DEFAULT NULL COMMENT '促销价',
    `qrcode_url`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '二维码URL',
    `refresh_times` int(11)                                                       NULL DEFAULT NULL COMMENT '刷新次数',
    `goods_photo`   mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL COMMENT '商品图片(多张用分号隔开)',
    `del_flag`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建者',
    `create_time`   datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新者',
    `update_time`   datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`goods_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '商品管理'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ept_goods_expand
-- ----------------------------
DROP TABLE IF EXISTS `ept_goods_expand`;
CREATE TABLE `ept_goods_expand`
(
    `expand_id` bigint(20)                                                    NOT NULL COMMENT '主键',
    `goods_id`  bigint(20)                                                    NULL DEFAULT NULL COMMENT '商品Id',
    `field_id`  bigint(20)                                                    NULL DEFAULT NULL COMMENT '商品字段Id',
    `value`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段值',
    PRIMARY KEY (`expand_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '商品扩展信息'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ept_goods_field
-- ----------------------------
DROP TABLE IF EXISTS `ept_goods_field`;
CREATE TABLE `ept_goods_field`
(
    `field_id`    bigint(20)                                                    NOT NULL COMMENT 'Id',
    `field_code`  varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '字段code',
    `field_name`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段名',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '使用状态（0正常 1停用）',
    `is_del`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT 'Y' COMMENT '可删除（N代表不可删 Y代表可删）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建者',
    `create_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新者',
    `update_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`field_id`) USING BTREE,
    UNIQUE INDEX `AK_field_code` (`field_code`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '商品字段管理'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of ept_goods_field
-- ----------------------------
INSERT INTO `ept_goods_field`
VALUES (1446663589279690753, 'barCode', '条形码', '0', 'N', 'dev', '2021-10-09 10:27:32', 'dev', '2021-10-09 11:42:56',
        '默认字段');
INSERT INTO `ept_goods_field`
VALUES (1446682477056880642, 'goodsName', '商品名称', '0', 'N', 'dev', '2021-10-09 11:42:35', NULL, NULL, '默认字段');
INSERT INTO `ept_goods_field`
VALUES (1446682826434015233, 'salesUnit', '计价单位', '0', 'N', 'dev', '2021-10-09 11:43:59', NULL, NULL, '默认字段');
INSERT INTO `ept_goods_field`
VALUES (1446682932340191233, 'retailPrice', '零售价', '0', 'N', 'dev', '2021-10-09 11:44:24', NULL, NULL, '默认字段');
INSERT INTO `ept_goods_field`
VALUES (1446683043334057985, 'memberPrice', '会员价', '0', 'N', 'dev', '2021-10-09 11:44:50', NULL, NULL, '默认字段');
INSERT INTO `ept_goods_field`
VALUES (1446683228520968194, 'salePrice', '促销价', '0', 'N', 'dev', '2021-10-09 11:45:34', NULL, NULL, '默认字段');
INSERT INTO `ept_goods_field`
VALUES (1446683319625445378, 'qrcodeUrl', '二维码URL', '0', 'N', 'dev', '2021-10-09 11:45:56', NULL, NULL, '默认字段');

-- ----------------------------
-- Table structure for ept_price_tag
-- ----------------------------
DROP TABLE IF EXISTS `ept_price_tag`;
CREATE TABLE `ept_price_tag`
(
    `tag_id`           bigint(20)                                                    NOT NULL COMMENT '价签Id',
    `tag_code`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '价签code',
    `goods_id`         bigint(20)                                                    NULL DEFAULT NULL COMMENT '商品Id',
    `mac`              varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT 'MAC地址',
    `tag_resolution`   varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '价签分辨率',
    `tag_color`        varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '价签颜色',
    `tag_model`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '价签型号',
    `binding_time`     datetime(0)                                                   NULL DEFAULT NULL COMMENT '绑定时间',
    `last_update_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '最近更新时间',
    `last_online_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '最后在线时间',
    `status`           char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '1' COMMENT '状态（0在线 1离线）',
    `tag_photo`        mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL COMMENT '价签图片（base64）',
    `create_by`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建者',
    `create_time`      datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新者',
    `update_time`      datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`           varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`tag_id`) USING BTREE,
    UNIQUE INDEX `AK_tag_code` (`tag_code`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '价签管理'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ept_send_queue
-- ----------------------------
DROP TABLE IF EXISTS `ept_send_queue`;
CREATE TABLE `ept_send_queue`
(
    `queue_id`       bigint(20)                                                    NOT NULL COMMENT 'Id',
    `tag_code`       varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '价签code',
    `tag_resolution` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '价签分辨率（尺寸）',
    `goods_id`       bigint(20)                                                    NULL DEFAULT NULL COMMENT '商品id',
    `goods_name`     varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品名称',
    `bar_code`       varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '条形码',
    `retail_price`   decimal(6, 2)                                                 NULL DEFAULT NULL COMMENT '零售价',
    `station_num`    varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '基站编号',
    `send_time`      datetime(0)                                                   NULL DEFAULT NULL COMMENT '下发时间',
    `retry_times`    tinyint(2)                                                    NULL DEFAULT NULL COMMENT '重发次数',
    `done_time`      datetime(0)                                                   NULL DEFAULT NULL COMMENT '完成时间',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '1' COMMENT '刷新状态(1待更新 2更新中 3已更新 4已过期)',
    `send_json`      text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci         NULL COMMENT '下发的数据',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建者',
    `create_time`    datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新者',
    `update_time`    datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`queue_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '下发队列'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ept_station
-- ----------------------------
DROP TABLE IF EXISTS `ept_station`;
CREATE TABLE `ept_station`
(
    `station_id`   bigint(20)                                                    NOT NULL COMMENT 'Id',
    `station_num`  varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '基站编号',
    `station_name` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '基站名称',
    `station_ip`   varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '基站IP',
    `mac`          varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT 'MAC地址',
    `status`       char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '1' COMMENT '状态（0在线 1离线）',
    `range_tag`    int(11)                                                       NULL DEFAULT NULL COMMENT '信号范围内价签',
    `send_times`   int(11)                                                       NULL DEFAULT NULL COMMENT '下发次数',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建者',
    `create_time`  datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新者',
    `update_time`  datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`station_id`) USING BTREE,
    UNIQUE INDEX `AK_station_num` (`station_num`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '基站管理'
  ROW_FORMAT = Dynamic;

/*
 Navicat Premium Data Transfer

 Source Server         : 185
 Source Server Type    : MySQL
 Source Server Version : 50723
 Source Host           : 192.168.1.185:5000
 Source Schema         : epts_dev

 Target Server Type    : MySQL
 Target Server Version : 50723
 File Encoding         : 65001

 Date: 20/10/2021 08:51:28
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;


-- ----------------------------
-- Table structure for gen_table
-- ----------------------------
DROP TABLE IF EXISTS `gen_table`;
CREATE TABLE `gen_table`
(
    `table_id`          bigint(20)                                                     NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_name`        varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '表名称',
    `table_comment`     varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '表描述',
    `sub_table_name`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '关联子表的表名',
    `sub_table_fk_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '子表关联的外键名',
    `class_name`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '实体类名称',
    `tpl_category`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
    `package_name`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '生成包路径',
    `module_name`       varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '生成模块名',
    `business_name`     varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '生成业务名',
    `function_name`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '生成功能名',
    `function_author`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '生成功能作者',
    `gen_type`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci       NULL DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
    `gen_path`          varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
    `options`           varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '其它生成选项',
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '' COMMENT '创建者',
    `create_time`       datetime(0)                                                    NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '' COMMENT '更新者',
    `update_time`       datetime(0)                                                    NULL DEFAULT NULL COMMENT '更新时间',
    `remark`            varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`table_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 8
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '代码生成业务表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gen_table
-- ----------------------------
INSERT INTO `gen_table`
VALUES (1, 'ept_goods', '商品管理', NULL, NULL, 'EptGoods', 'crud', 'com.vanvov.modules.goods.goods', 'goods', 'goods',
        '商品信息', 'vanv', '0', '/', '{\"parentMenuId\":\"2006\"}', 'dev', '2021-09-30 09:59:24', 'dev',
        '2021-10-09 09:59:53', NULL);
INSERT INTO `gen_table`
VALUES (2, 'ept_goods_field', '商品字段管理', NULL, NULL, 'EptGoodsField', 'crud', 'com.vanvov.modules.goods.field', 'goods',
        'field', '商品字段', 'vanv', '0', '/', '{\"parentMenuId\":\"2006\"}', 'dev', '2021-09-30 09:59:25', 'dev',
        '2021-10-09 09:59:35', NULL);
INSERT INTO `gen_table`
VALUES (3, 'ept_price_tag', '价签管理', NULL, NULL, 'EptPriceTag', 'crud', 'com.vanvov.modules.priceTag', 'priceTag',
        'priceTag', '价签管理', 'vanv', '0', '/', '{}', 'dev', '2021-09-30 09:59:25', 'dev', '2021-10-12 11:08:59', NULL);
INSERT INTO `gen_table`
VALUES (5, 'ept_station', '基站管理', NULL, NULL, 'EptStation', 'crud', 'com.vanvov.modules.station', 'station', 'station',
        '基站管理', 'vanv', '0', '/', '{}', 'dev', '2021-09-30 09:59:25', 'dev', '2021-10-08 10:53:35', NULL);
INSERT INTO `gen_table`
VALUES (6, 'ept_send_queue', '下发队列', NULL, NULL, 'EptSendQueue', 'crud', 'com.vanvov.modules.sendqueue', 'sendqueue',
        'sendqueue', '下发队列', 'vanv', '0', '/', '{}', 'dev', '2021-10-12 13:58:26', 'dev', '2021-10-12 14:08:19', NULL);
INSERT INTO `gen_table`
VALUES (7, 'ept_goods_expand', '商品扩展信息', NULL, NULL, 'EptGoodsExpand', 'crud', 'com.vanvov.modules.goods.expand',
        'goods', 'expand', '商品扩展信息', 'vanv', '0', '/', '{}', 'dev', '2021-10-18 09:13:04', 'dev', '2021-10-18 09:25:37',
        NULL);

-- ----------------------------
-- Table structure for gen_table_column
-- ----------------------------
DROP TABLE IF EXISTS `gen_table_column`;
CREATE TABLE `gen_table_column`
(
    `column_id`      bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_id`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '归属表编号',
    `column_name`    varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '列名称',
    `column_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '列描述',
    `column_type`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '列类型',
    `java_type`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'JAVA类型',
    `java_field`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'JAVA字段名',
    `is_pk`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否主键（1是）',
    `is_increment`   char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否自增（1是）',
    `is_required`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否必填（1是）',
    `is_insert`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否为插入字段（1是）',
    `is_edit`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否编辑字段（1是）',
    `is_list`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否列表字段（1是）',
    `is_query`       char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT NULL COMMENT '是否查询字段（1是）',
    `query_type`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
    `html_type`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
    `dict_type`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典类型',
    `sort`           int(11)                                                       NULL DEFAULT NULL COMMENT '排序',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`column_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 89
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '代码生成业务表字段'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gen_table_column
-- ----------------------------
INSERT INTO `gen_table_column`
VALUES (1, '1', 'goods_id', '商品Id', 'bigint(20)', 'Long', 'goodsId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (2, '1', 'goods_name', '商品名称', 'varchar(100)', 'String', 'goodsName', '0', '0', NULL, '1', '1', '1', '1', 'LIKE',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (3, '1', 'bar_code', '条形码', 'varchar(100)', 'String', 'barCode', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (4, '1', 'sales_unit', '计价单位', 'varchar(2)', 'String', 'salesUnit', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (5, '1', 'retail_price', '零售价', 'decimal(6,2)', 'BigDecimal', 'retailPrice', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'input', '', 5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (6, '1', 'member_price', '会员价', 'decimal(6,2)', 'BigDecimal', 'memberPrice', '0', '0', NULL, '1', '1', '1', '1',
        'EQ', 'input', '', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (7, '1', 'sale_price', '促销价', 'decimal(6,2)', 'BigDecimal', 'salePrice', '0', '0', NULL, '1', '1', '1', NULL,
        'EQ', 'input', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (8, '1', 'qrcode_url', '二维码URL', 'varchar(100)', 'String', 'qrcodeUrl', '0', '0', NULL, '1', '1', '1', NULL,
        'EQ', 'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (9, '1', 'refresh_times', '刷新次数', 'int(11)', 'Long', 'refreshTimes', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (10, '1', 'goods_pictures', '商品图片(多张用分号隔开)', 'varchar(500)', 'String', 'goodsPictures', '0', '0', NULL, '1', '1',
        '1', NULL, 'EQ', 'textarea', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (11, '1', 'expand', '扩展信息（json）', 'json', 'String', 'expand', '0', '0', NULL, '1', '1', '1', NULL, 'EQ', NULL,
        '', 11, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (12, '1', 'del_flag', '删除标志（0代表存在 2代表删除）', 'char(1)', 'String', 'delFlag', '0', '0', NULL, NULL, NULL, NULL,
        NULL, 'EQ', 'input', '', 12, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (13, '1', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 13, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (14, '1', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'datetime', '', 14, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (15, '1', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 15, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (16, '1', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 16, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-09 09:24:03');
INSERT INTO `gen_table_column`
VALUES (17, '2', 'field_id', 'Id', 'bigint(20)', 'Long', 'fieldId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (18, '2', 'field_code', '字段code', 'varchar(50)', 'String', 'fieldCode', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (19, '2', 'field_name', '字段名', 'varchar(100)', 'String', 'fieldName', '0', '0', NULL, '1', '1', '1', '1', 'LIKE',
        'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (20, '2', 'status', '帐号状态（0正常 1停用）', 'char(1)', 'String', 'status', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ',
        'radio', '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (21, '2', 'is_del', '可删除（N代表不可删 Y代表可删）', 'char(1)', 'String', 'isDel', '0', '0', NULL, NULL, NULL, '1', NULL,
        'EQ', 'input', '', 5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (22, '2', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (23, '2', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (24, '2', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (25, '2', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'datetime', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (26, '2', 'remark', '备注', 'varchar(500)', 'String', 'remark', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'textarea', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-08 17:06:14');
INSERT INTO `gen_table_column`
VALUES (27, '3', 'tag_id', '价签Id', 'bigint(20)', 'Long', 'tagId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ', 'input',
        '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (28, '3', 'tag_code', '价签code', 'varchar(20)', 'String', 'tagCode', '0', '0', '1', '1', '1', '1', '1', 'EQ',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (29, '3', 'goods_id', '商品Id', 'bigint(20)', 'Long', 'goodsId', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (30, '3', 'mac', 'MAC地址', 'varchar(50)', 'String', 'mac', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ', 'input',
        '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (31, '3', 'tag_size', '价签尺寸', 'varchar(5)', 'String', 'tagSize', '0', '0', '1', '1', '1', '1', '1', 'EQ',
        'select', '', 5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (32, '3', 'tag_resolution', '价签分辨率', 'varchar(5)', 'String', 'tagResolution', '0', '0', '1', '1', '1', '1', NULL,
        'EQ', 'input', '', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (33, '3', 'tag_color', '价签颜色', 'varchar(5)', 'String', 'tagColor', '0', '0', '1', '1', '1', '1', NULL, 'EQ',
        'input', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (34, '3', 'tag_model', '价签型号', 'varchar(20)', 'String', 'tagModel', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (35, '3', 'binding_time', '绑定时间', 'datetime', 'Date', 'bindingTime', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'datetime', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (36, '3', 'last_update_time', '最近更新时间', 'datetime', 'Date', 'lastUpdateTime', '0', '0', NULL, NULL, NULL, '1',
        NULL, 'EQ', 'datetime', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (37, '3', 'status', '价签状态（0在线 1离线）', 'char(1)', 'String', 'status', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ',
        'select', 'online_status', 11, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (38, '3', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 12, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (39, '3', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'datetime', '', 13, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (40, '3', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'input', '', 14, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (41, '3', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 15, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (42, '3', 'remark', '备注', 'varchar(500)', 'String', 'remark', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'textarea', '', 16, 'dev', '2021-09-30 10:51:47', 'dev', '2021-10-12 11:08:59');
INSERT INTO `gen_table_column`
VALUES (57, '5', 'station_id', 'Id', 'bigint(20)', 'Long', 'stationId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (58, '5', 'station_num', '基站编号', 'varchar(15)', 'String', 'stationNum', '0', '0', '1', '1', '1', '1', NULL, 'EQ',
        'input', '', 2, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (59, '5', 'station_name', '基站名称', 'varchar(80)', 'String', 'stationName', '0', '0', '1', '1', '1', '1', '1',
        'LIKE', 'input', '', 3, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (60, '5', 'station_ip', '基站IP', 'varchar(128)', 'String', 'stationIp', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 4, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (61, '5', 'mac', 'MAC地址', 'varchar(50)', 'String', 'mac', '0', '0', NULL, '1', '1', '1', NULL, 'EQ', 'input', '',
        5, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (62, '5', 'status', '状态（0在线 1离线）', 'char(1)', 'String', 'status', '0', '0', NULL, NULL, NULL, '1', '1', 'EQ',
        'select', 'online_status', 6, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (63, '5', 'range_tag', '信号范围内价签', 'int(11)', 'Integer', 'rangeTag', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'input', '', 7, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (64, '5', 'send_times', '下发次数', 'int(11)', 'Integer', 'sendTimes', '0', '0', NULL, NULL, NULL, '1', NULL, 'EQ',
        'input', '', 8, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (65, '5', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 9, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (66, '5', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, '1', NULL, 'EQ',
        'datetime', '', 10, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (67, '5', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'input', '', 11, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (68, '5', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 12, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (69, '5', 'remark', '备注', 'varchar(500)', 'String', 'remark', '0', '0', NULL, NULL, NULL, NULL, NULL, 'EQ',
        'textarea', '', 13, 'dev', '2021-09-30 10:51:47', 'dev', '2021-09-30 10:56:51');
INSERT INTO `gen_table_column`
VALUES (70, '6', 'queue_id', 'Id', 'bigint(20)', 'Long', 'queueId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (71, '6', 'tag_code', '价签code', 'varchar(20)', 'String', 'tagCode', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 2, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (72, '6', 'tag_size', '价签尺寸', 'varchar(5)', 'String', 'tagSize', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 3, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (73, '6', 'goods_name', '商品名称', 'varchar(100)', 'String', 'goodsName', '0', '0', NULL, '1', '1', '1', NULL,
        'LIKE', 'input', '', 4, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (74, '6', 'bar_code', '条形码', 'varchar(100)', 'String', 'barCode', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'input', '', 5, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (75, '6', 'retail_price', '零售价', 'decimal(6,2)', 'BigDecimal', 'retailPrice', '0', '0', NULL, '1', '1', '1',
        NULL, 'EQ', 'input', '', 6, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (76, '6', 'station_num', '基站编号', 'varchar(15)', 'String', 'stationNum', '0', '0', NULL, '1', '1', '1', NULL,
        'EQ', 'input', '', 7, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (77, '6', 'send_time', '下发时间', 'datetime', 'Date', 'sendTime', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'datetime', '', 8, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (78, '6', 'done_time', '完成时间', 'datetime', 'Date', 'doneTime', '0', '0', NULL, '1', '1', '1', NULL, 'EQ',
        'datetime', '', 9, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (79, '6', 'status', '刷新状态(1待更新 2更新中 3已更新 4已过期)', 'char(1)', 'String', 'status', '0', '0', NULL, '1', '1', '1',
        '1', 'EQ', 'select', '', 10, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (80, '6', 'send_json', '下发的数据', 'text', 'String', 'sendJson', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'textarea', '', 11, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (81, '6', 'create_by', '创建者', 'varchar(64)', 'String', 'createBy', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 12, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (82, '6', 'create_time', '创建时间', 'datetime', 'Date', 'createTime', '0', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'datetime', '', 13, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (83, '6', 'update_by', '更新者', 'varchar(64)', 'String', 'updateBy', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'input', '', 14, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (84, '6', 'update_time', '更新时间', 'datetime', 'Date', 'updateTime', '0', '0', NULL, '1', '1', NULL, NULL, 'EQ',
        'datetime', '', 15, 'dev', '2021-10-12 14:03:37', 'dev', '2021-10-12 14:08:20');
INSERT INTO `gen_table_column`
VALUES (85, '7', 'expand_id', '主键', 'bigint(20)', 'Long', 'expandId', '1', '0', NULL, '1', NULL, NULL, NULL, 'EQ',
        'input', '', 1, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37');
INSERT INTO `gen_table_column`
VALUES (86, '7', 'goods_id', '商品Id', 'bigint(20)', 'Long', 'goodsId', '0', '0', NULL, '1', '1', '1', '1', 'EQ', 'input',
        '', 2, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37');
INSERT INTO `gen_table_column`
VALUES (87, '7', 'field_id', '商品字段Id', 'bigint(20)', 'Long', 'fieldId', '0', '0', NULL, '1', '1', '1', '1', 'EQ',
        'input', '', 3, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37');
INSERT INTO `gen_table_column`
VALUES (88, '7', 'value', '扩展字段值', 'varchar(200)', 'String', 'value', '0', '0', NULL, '1', '1', '1', '1', 'EQ', 'input',
        '', 4, 'dev', '2021-10-18 09:23:39', 'dev', '2021-10-18 09:25:37');

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`
(
    `config_id`    int(5)                                                        NOT NULL AUTO_INCREMENT COMMENT '参数主键',
    `config_name`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '参数名称',
    `config_key`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '参数键名',
    `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '参数键值',
    `config_type`  char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time`  datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 100
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '参数配置表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config`
VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', '2021-09-30 09:59:21', '', NULL,
        '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config`
VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', '2021-09-30 09:59:21', '', NULL,
        '初始化密码 123456');
INSERT INTO `sys_config`
VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', '2021-09-30 09:59:21', '', NULL,
        '深色主题theme-dark，浅色主题theme-light');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`
(
    `dept_id`     bigint(20)                                                   NOT NULL AUTO_INCREMENT COMMENT '机构id',
    `parent_id`   bigint(20)                                                   NULL DEFAULT 0 COMMENT '父机构id',
    `ancestors`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '祖级列表',
    `dept_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '机构名称',
    `order_num`   int(4)                                                       NULL DEFAULT 0 COMMENT '显示顺序',
    `leader`      varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '负责人',
    `phone`       varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
    `email`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci     NULL DEFAULT '0' COMMENT '机构状态（0正常 1停用）',
    `del_flag`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci     NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)                                                  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)                                                  NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 200
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '机构表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept`
VALUES (100, 0, '0', '万物科技', 0, '万物', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2021-09-30 09:59:19', '', NULL);
INSERT INTO `sys_dept`
VALUES (101, 100, '0,100', '广州总公司', 1, '万物', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2021-09-30 09:59:19', '',
        NULL);
INSERT INTO `sys_dept`
VALUES (103, 101, '0,100,101', '研发机构', 1, '万物', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2021-09-30 09:59:19',
        '', NULL);

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`
(
    `dict_code`   bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '字典编码',
    `dict_sort`   int(4)                                                        NULL DEFAULT 0 COMMENT '字典排序',
    `dict_label`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典标签',
    `dict_value`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典键值',
    `dict_type`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典类型',
    `css_class`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
    `list_class`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表格回显样式',
    `is_default`  char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 120
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '字典数据表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data`
VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '性别男');
INSERT INTO `sys_dict_data`
VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '性别女');
INSERT INTO `sys_dict_data`
VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '性别未知');
INSERT INTO `sys_dict_data`
VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '显示菜单');
INSERT INTO `sys_dict_data`
VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '隐藏菜单');
INSERT INTO `sys_dict_data`
VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '停用状态');
INSERT INTO `sys_dict_data`
VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '正常状态');
INSERT INTO `sys_dict_data`
VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '停用状态');
INSERT INTO `sys_dict_data`
VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '默认分组');
INSERT INTO `sys_dict_data`
VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统分组');
INSERT INTO `sys_dict_data`
VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统默认是');
INSERT INTO `sys_dict_data`
VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统默认否');
INSERT INTO `sys_dict_data`
VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '通知');
INSERT INTO `sys_dict_data`
VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '公告');
INSERT INTO `sys_dict_data`
VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '关闭状态');
INSERT INTO `sys_dict_data`
VALUES (18, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '新增操作');
INSERT INTO `sys_dict_data`
VALUES (19, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '修改操作');
INSERT INTO `sys_dict_data`
VALUES (20, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '删除操作');
INSERT INTO `sys_dict_data`
VALUES (21, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '授权操作');
INSERT INTO `sys_dict_data`
VALUES (22, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '导出操作');
INSERT INTO `sys_dict_data`
VALUES (23, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '导入操作');
INSERT INTO `sys_dict_data`
VALUES (24, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '强退操作');
INSERT INTO `sys_dict_data`
VALUES (25, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '生成操作');
INSERT INTO `sys_dict_data`
VALUES (26, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '清空操作');
INSERT INTO `sys_dict_data`
VALUES (27, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (28, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2021-09-30 09:59:21', '', NULL,
        '停用状态');
INSERT INTO `sys_dict_data`
VALUES (100, 0, '在线', '0', 'online_status', NULL, NULL, 'N', '0', 'dev', '2021-09-30 10:40:41', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (101, 0, '离线', '1', 'online_status', NULL, NULL, 'N', '0', 'dev', '2021-09-30 10:40:47', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (102, 0, '启用', '0', 'enable_disable', NULL, NULL, 'N', '0', 'dev', '2021-10-09 15:43:44', 'dev',
        '2021-10-09 15:53:01', NULL);
INSERT INTO `sys_dict_data`
VALUES (103, 1, '禁用', '1', 'enable_disable', NULL, NULL, 'N', '0', 'dev', '2021-10-09 15:43:56', 'dev',
        '2021-10-09 15:44:08', NULL);
INSERT INTO `sys_dict_data`
VALUES (108, 0, '黑白红', '1', 'tag_color', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:00:32', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (109, 1, '黑白', '2', 'tag_color', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:00:42', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (110, 2, '黑白黄', '3', 'tag_color', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:00:50', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (111, 0, '250×122px（2.13寸）', '1', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:18:53', NULL,
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (112, 1, '296*128px（2.19寸）', '2', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:19:04', NULL,
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (113, 2, '400×300px（4.2寸）', '3', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:19:17', NULL,
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (114, 3, '640*384px（7.5寸）', '4', 'tag_resolution', NULL, NULL, 'N', '0', 'dev', '2021-10-12 16:19:32', NULL,
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (115, 0, '待更新', '1', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:58:23', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (116, 1, '更新中', '2', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:58:35', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (117, 2, '已更新', '3', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:58:45', 'dev',
        '2021-10-14 09:59:21', '');
INSERT INTO `sys_dict_data`
VALUES (118, 3, '已过期', '4', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-14 09:59:11', NULL, NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (119, 4, '已删除', '5', 'refresh_status', NULL, NULL, 'N', '0', 'dev', '2021-10-18 16:24:17', 'dev',
        '2021-10-18 16:24:27', NULL);

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`
(
    `dict_id`     bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '字典主键',
    `dict_name`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典名称',
    `dict_type`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典类型',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_id`) USING BTREE,
    UNIQUE INDEX `dict_type` (`dict_type`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 106
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '字典类型表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type`
VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '用户性别列表');
INSERT INTO `sys_dict_type`
VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '菜单状态列表');
INSERT INTO `sys_dict_type`
VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统开关列表');
INSERT INTO `sys_dict_type`
VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '任务状态列表');
INSERT INTO `sys_dict_type`
VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '任务分组列表');
INSERT INTO `sys_dict_type`
VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '系统是否列表');
INSERT INTO `sys_dict_type`
VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '通知类型列表');
INSERT INTO `sys_dict_type`
VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '通知状态列表');
INSERT INTO `sys_dict_type`
VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '操作类型列表');
INSERT INTO `sys_dict_type`
VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', '2021-09-30 09:59:21', '', NULL, '登录状态列表');
INSERT INTO `sys_dict_type`
VALUES (100, '在线状态', 'online_status', '0', 'dev', '2021-09-30 10:40:26', NULL, NULL, NULL);
INSERT INTO `sys_dict_type`
VALUES (101, '使用状态', 'enable_disable', '0', 'dev', '2021-10-09 15:43:15', NULL, NULL, '启用禁用');
INSERT INTO `sys_dict_type`
VALUES (103, '价签颜色', 'tag_color', '0', 'dev', '2021-10-12 15:59:33', NULL, NULL, NULL);
INSERT INTO `sys_dict_type`
VALUES (104, '价签分辨率（尺寸）', 'tag_resolution', '0', 'dev', '2021-10-12 16:17:49', NULL, NULL, '价签分辨率（尺寸）');
INSERT INTO `sys_dict_type`
VALUES (105, '刷新状态', 'refresh_status', '0', 'dev', '2021-10-14 09:57:46', NULL, NULL, '刷新状态');

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`
(
    `job_id`          bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `job_name`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '任务名称',
    `job_group`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
    `invoke_target`   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调用目标字符串',
    `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT '' COMMENT 'cron执行表达式',
    `misfire_policy`  varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
    `concurrent`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL     DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
    `status`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL     DEFAULT '0' COMMENT '状态（0正常 1暂停）',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime(0)                                                   NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime(0)                                                   NULL     DEFAULT NULL COMMENT '更新时间',
    `remark`          varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT '' COMMENT '备注信息',
    PRIMARY KEY (`job_id`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 103
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '定时任务调度表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO `sys_job`
VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin', '2021-09-30 09:59:22',
        '', NULL, '');
INSERT INTO `sys_job`
VALUES (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin',
        '2021-09-30 09:59:22', '', NULL, '');
INSERT INTO `sys_job`
VALUES (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3',
        '1', '1', 'admin', '2021-09-30 09:59:22', '', NULL, '');
INSERT INTO `sys_job`
VALUES (100, '价签离线检测', 'SYSTEM', 'priceTagStatusCheck.offline(24)', '0 0/1 * * * ?', '1', '1', '0', 'dev',
        '2021-10-14 16:13:01', 'dev', '2021-10-14 16:13:18', '');
INSERT INTO `sys_job`
VALUES (101, '下发队列任务', 'SYSTEM', 'sendQueueTask.send(3,2)', '0 0/1 * * * ?', '1', '1', '0', 'dev',
        '2021-10-14 16:14:32', 'dev', '2021-10-14 16:14:36', '');
INSERT INTO `sys_job`
VALUES (102, '下发队列过期', 'SYSTEM', 'sendQueueTask.overdue(24)', '0 0/1 * * * ?', '1', '1', '0', 'dev',
        '2021-10-14 16:40:42', 'dev', '2021-10-14 16:40:45', '');

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log`
(
    `job_log_id`     bigint(20)                                                     NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
    `job_name`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '任务名称',
    `job_group`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '任务组名',
    `invoke_target`  varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '调用目标字符串',
    `job_message`    varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '日志信息',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci       NULL DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
    `exception_info` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '异常信息',
    `create_time`    datetime(0)                                                    NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`job_log_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '定时任务调度日志表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`
(
    `info_id`        bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '访问ID',
    `user_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '用户账号',
    `ipaddr`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '登录IP地址',
    `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '登录地点',
    `browser`        varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '浏览器类型',
    `os`             varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '操作系统',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
    `msg`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '提示消息',
    `login_time`     datetime(0)                                                   NULL DEFAULT NULL COMMENT '访问时间',
    PRIMARY KEY (`info_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 195
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统访问记录'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`
(
    `menu_id`     bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `menu_name`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '菜单名称',
    `parent_id`   bigint(20)                                                    NULL DEFAULT 0 COMMENT '父菜单ID',
    `order_num`   int(4)                                                        NULL DEFAULT 0 COMMENT '显示顺序',
    `path`        varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由地址',
    `component`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径',
    `is_frame`    int(1)                                                        NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
    `is_cache`    int(1)                                                        NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
    `menu_type`   char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    `visible`     char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
    `perms`       varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识',
    `icon`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '#' COMMENT '菜单图标',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 2056
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '菜单权限表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu`
VALUES (1, '系统管理', 0, 1, 'system', NULL, 1, 0, 'M', '0', '0', '', 'system', 'admin', '2021-09-30 09:59:19', '', NULL,
        '系统管理目录');
INSERT INTO `sys_menu`
VALUES (2, '系统监控', 0, 2, 'monitor', NULL, 1, 0, 'M', '0', '0', '', 'monitor', 'admin', '2021-09-30 09:59:19', '', NULL,
        '系统监控目录');
INSERT INTO `sys_menu`
VALUES (3, '系统工具', 0, 3, 'tool', NULL, 1, 0, 'M', '0', '0', '', 'tool', 'admin', '2021-09-30 09:59:19', '', NULL,
        '系统工具目录');
INSERT INTO `sys_menu`
VALUES (100, '用户管理', 0, 8, 'system/user', 'system/user/index', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin',
        '2021-09-30 09:59:19', 'dev', '2021-10-19 16:36:33', '用户管理菜单');
INSERT INTO `sys_menu`
VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin',
        '2021-09-30 09:59:19', '', NULL, '角色管理菜单');
INSERT INTO `sys_menu`
VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin',
        '2021-09-30 09:59:19', '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu`
VALUES (103, '机构管理', 1, 4, 'dept', 'system/dept/index', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin',
        '2021-09-30 09:59:19', '', NULL, '机构管理菜单');
INSERT INTO `sys_menu`
VALUES (105, '字典管理', 1, 6, 'dict', 'system/dict/index', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin',
        '2021-09-30 09:59:19', '', NULL, '字典管理菜单');
INSERT INTO `sys_menu`
VALUES (106, '参数设置', 1, 7, 'config', 'system/config/index', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin',
        '2021-09-30 09:59:19', '', NULL, '参数设置菜单');
INSERT INTO `sys_menu`
VALUES (108, '日志管理', 1, 9, 'log', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', '2021-09-30 09:59:19', '', NULL,
        '日志管理菜单');
INSERT INTO `sys_menu`
VALUES (109, '在线用户', 2, 1, 'online', 'monitor/online/index', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online',
        'admin', '2021-09-30 09:59:19', '', NULL, '在线用户菜单');
INSERT INTO `sys_menu`
VALUES (110, '定时任务', 2, 2, 'job', 'monitor/job/index', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin',
        '2021-09-30 09:59:19', '', NULL, '定时任务菜单');
INSERT INTO `sys_menu`
VALUES (111, '数据监控', 2, 3, 'druid', 'monitor/druid/index', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin',
        '2021-09-30 09:59:19', '', NULL, '数据监控菜单');
INSERT INTO `sys_menu`
VALUES (113, '缓存监控', 2, 5, 'cache', 'monitor/cache/index', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin',
        '2021-09-30 09:59:19', '', NULL, '缓存监控菜单');
INSERT INTO `sys_menu`
VALUES (114, '表单构建', 3, 1, 'build', 'tool/build/index', 1, 0, 'C', '0', '0', 'tool:build:list', 'build', 'admin',
        '2021-09-30 09:59:19', '', NULL, '表单构建菜单');
INSERT INTO `sys_menu`
VALUES (115, '代码生成', 3, 2, 'gen', 'tool/gen/index', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin',
        '2021-09-30 09:59:19', '', NULL, '代码生成菜单');
INSERT INTO `sys_menu`
VALUES (116, '系统接口', 3, 3, 'swagger', 'tool/swagger/index', 1, 0, 'C', '0', '0', 'tool:swagger:list', 'swagger',
        'admin', '2021-09-30 09:59:19', '', NULL, '系统接口菜单');
INSERT INTO `sys_menu`
VALUES (500, '操作日志', 108, 1, 'operlog', 'monitor/operlog/index', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form',
        'admin', '2021-09-30 09:59:19', '', NULL, '操作日志菜单');
INSERT INTO `sys_menu`
VALUES (501, '登录日志', 108, 2, 'logininfor', 'monitor/logininfor/index', 1, 0, 'C', '0', '0', 'monitor:logininfor:list',
        'logininfor', 'admin', '2021-09-30 09:59:19', '', NULL, '登录日志菜单');
INSERT INTO `sys_menu`
VALUES (1001, '用户查询', 100, 1, '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1002, '用户新增', 100, 2, '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1003, '用户修改', 100, 3, '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1004, '用户删除', 100, 4, '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1005, '用户导出', 100, 5, '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1006, '用户导入', 100, 6, '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1007, '重置密码', 100, 7, '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1008, '角色查询', 101, 1, '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1009, '角色新增', 101, 2, '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1010, '角色修改', 101, 3, '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1011, '角色删除', 101, 4, '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1012, '角色导出', 101, 5, '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1013, '菜单查询', 102, 1, '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1014, '菜单新增', 102, 2, '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1015, '菜单修改', 102, 3, '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1016, '菜单删除', 102, 4, '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1017, '机构查询', 103, 1, '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1018, '机构新增', 103, 2, '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1019, '机构修改', 103, 3, '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1020, '机构删除', 103, 4, '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1026, '字典查询', 105, 1, '#', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1027, '字典新增', 105, 2, '#', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1028, '字典修改', 105, 3, '#', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin', '2021-09-30 09:59:19', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1029, '字典删除', 105, 4, '#', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1030, '字典导出', 105, 5, '#', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1031, '参数查询', 106, 1, '#', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1032, '参数新增', 106, 2, '#', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1033, '参数修改', 106, 3, '#', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1034, '参数删除', 106, 4, '#', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1035, '参数导出', 106, 5, '#', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin', '2021-09-30 09:59:19',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1040, '操作查询', 500, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 'admin',
        '2021-09-30 09:59:19', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1041, '操作删除', 500, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1042, '日志导出', 500, 4, '#', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1043, '登录查询', 501, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1044, '登录删除', 501, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1045, '日志导出', 501, 3, '#', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1046, '在线查询', 109, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1047, '批量强退', 109, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1048, '单条强退', 109, 3, '#', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1049, '任务查询', 110, 1, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1050, '任务新增', 110, 2, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1051, '任务修改', 110, 3, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1052, '任务删除', 110, 4, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1053, '状态修改', 110, 5, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin',
        '2021-09-30 09:59:20', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1054, '任务导出', 110, 7, '#', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin', '2021-09-30 09:59:20',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1055, '生成查询', 115, 1, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1056, '生成修改', 115, 2, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1057, '生成删除', 115, 3, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1058, '导入代码', 115, 2, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1059, '预览代码', 115, 4, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (1060, '生成代码', 115, 5, '#', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 'admin', '2021-09-30 09:59:20', '',
        NULL, '');
INSERT INTO `sys_menu`
VALUES (2000, '基站管理', 0, 4, 'station', 'station/station/index', 1, 0, 'C', '0', '0', 'station:station:list', 'form',
        'admin', '2021-10-08 10:53:34', 'dev', '2021-10-08 16:32:51', '基站管理菜单');
INSERT INTO `sys_menu`
VALUES (2001, '基站管理查询', 2000, 1, '#', '', 1, 0, 'F', '0', '0', 'station:station:query', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2002, '基站管理新增', 2000, 2, '#', '', 1, 0, 'F', '0', '0', 'station:station:add', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2003, '基站管理修改', 2000, 3, '#', '', 1, 0, 'F', '0', '0', 'station:station:edit', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2004, '基站管理删除', 2000, 4, '#', '', 1, 0, 'F', '0', '0', 'station:station:remove', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2005, '基站管理导出', 2000, 5, '#', '', 1, 0, 'F', '0', '0', 'station:station:export', '#', 'admin',
        '2021-10-08 10:53:34', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2006, '商品管理', 0, 6, 'goods', NULL, 1, 0, 'M', '0', '0', NULL, 'build', 'dev', '2021-10-08 16:52:59', 'dev',
        '2021-10-08 16:55:31', '');
INSERT INTO `sys_menu`
VALUES (2027, '商品信息', 2006, 1, 'goods', 'goods/goods/index', 1, 0, 'C', '0', '0', 'goods:goods:list', '#', 'admin',
        '2021-10-09 10:18:06', '', NULL, '商品信息菜单');
INSERT INTO `sys_menu`
VALUES (2028, '商品信息查询', 2027, 1, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:query', '#', 'admin', '2021-10-09 10:18:06',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2029, '商品信息新增', 2027, 2, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:add', '#', 'admin', '2021-10-09 10:18:06',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2030, '商品信息修改', 2027, 3, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:edit', '#', 'admin', '2021-10-09 10:18:06',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2031, '商品信息删除', 2027, 4, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:remove', '#', 'admin',
        '2021-10-09 10:18:06', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2032, '商品信息导出', 2027, 5, '#', '', 1, 0, 'F', '0', '0', 'goods:goods:export', '#', 'admin',
        '2021-10-09 10:18:06', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2033, '商品字段', 2006, 1, 'field', 'goods/field/index', 1, 0, 'C', '0', '0', 'goods:field:list', '#', 'admin',
        '2021-10-09 10:18:14', '', NULL, '商品字段菜单');
INSERT INTO `sys_menu`
VALUES (2034, '商品字段查询', 2033, 1, '#', '', 1, 0, 'F', '0', '0', 'goods:field:query', '#', 'admin', '2021-10-09 10:18:14',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2035, '商品字段新增', 2033, 2, '#', '', 1, 0, 'F', '0', '0', 'goods:field:add', '#', 'admin', '2021-10-09 10:18:14',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2036, '商品字段修改', 2033, 3, '#', '', 1, 0, 'F', '0', '0', 'goods:field:edit', '#', 'admin', '2021-10-09 10:18:14',
        '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2037, '商品字段删除', 2033, 4, '#', '', 1, 0, 'F', '0', '0', 'goods:field:remove', '#', 'admin',
        '2021-10-09 10:18:14', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2038, '商品字段导出', 2033, 5, '#', '', 1, 0, 'F', '0', '0', 'goods:field:export', '#', 'admin',
        '2021-10-09 10:18:14', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2039, '商品信息导入', 2027, 6, '', NULL, 1, 0, 'F', '0', '0', 'goods:goods:import', '#', 'dev', '2021-10-11 14:42:40',
        'dev', '2021-10-11 14:43:03', '');
INSERT INTO `sys_menu`
VALUES (2040, '批量改价', 2027, 7, '', NULL, 1, 0, 'F', '0', '0', 'goods:goods:batchChangePrice', '#', 'dev',
        '2021-10-11 14:44:23', NULL, NULL, '');
INSERT INTO `sys_menu`
VALUES (2041, '价签管理', 0, 5, 'priceTag', 'priceTag/priceTag/index', 1, 0, 'C', '0', '0', 'priceTag:priceTag:list',
        'druid', 'admin', '2021-10-12 11:11:15', 'dev', '2021-10-13 14:18:10', '价签管理菜单');
INSERT INTO `sys_menu`
VALUES (2042, '价签管理查询', 2041, 1, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:query', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2043, '价签管理新增', 2041, 2, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:add', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2044, '价签管理修改', 2041, 3, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:edit', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2045, '价签管理删除', 2041, 4, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:remove', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2046, '价签管理导出', 2041, 5, '#', '', 1, 0, 'F', '0', '0', 'priceTag:priceTag:export', '#', 'admin',
        '2021-10-12 11:11:15', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2047, '下发队列', 0, 7, 'sendqueue', 'sendqueue/sendqueue/index', 1, 1, 'C', '0', '0', 'sendqueue:sendqueue:list',
        'tree-table', 'admin', '2021-10-12 14:08:41', 'dev', '2021-10-13 14:18:39', '下发队列菜单');
INSERT INTO `sys_menu`
VALUES (2048, '下发队列查询', 2047, 1, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:query', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2049, '下发队列新增', 2047, 2, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:add', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2050, '下发队列修改', 2047, 3, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:edit', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2051, '下发队列删除', 2047, 4, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:remove', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2052, '下发队列导出', 2047, 5, '#', '', 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:export', '#', 'admin',
        '2021-10-12 14:08:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2053, '价签管理导入', 2041, 6, '', NULL, 1, 0, 'F', '0', '0', 'priceTag:priceTag:import', '#', 'dev',
        '2021-10-13 09:56:25', NULL, NULL, '');
INSERT INTO `sys_menu`
VALUES (2054, '价签商品绑定', 2041, 7, '', NULL, 1, 0, 'F', '0', '0', 'priceTag:priceTag:bind', '#', 'dev',
        '2021-10-13 13:38:21', NULL, NULL, '');
INSERT INTO `sys_menu`
VALUES (2055, '重新下发', 2047, 6, '', NULL, 1, 0, 'F', '0', '0', 'sendqueue:sendqueue:reissue', '#', 'dev',
        '2021-10-14 13:42:25', NULL, NULL, '');

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`
(
    `oper_id`        bigint(20)                                                     NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    `title`          varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '' COMMENT '模块标题',
    `business_type`  int(2)                                                         NULL DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
    `method`         varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '方法名称',
    `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '' COMMENT '请求方式',
    `operator_type`  int(1)                                                         NULL DEFAULT 0 COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
    `oper_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '' COMMENT '操作人员',
    `dept_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '' COMMENT '机构名称',
    `oper_url`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '请求URL',
    `oper_ip`        varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '主机地址',
    `oper_location`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '操作地点',
    `oper_param`     varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '请求参数',
    `json_result`    varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '返回参数',
    `status`         int(1)                                                         NULL DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
    `error_msg`      varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '错误消息',
    `oper_time`      datetime(0)                                                    NULL DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (`oper_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '操作日志记录'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`
(
    `role_id`             bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`           varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '角色名称',
    `role_key`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色权限字符串',
    `role_sort`           int(4)                                                        NOT NULL COMMENT '显示顺序',
    `data_scope`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本机构数据权限 4：本机构及以下数据权限）',
    `menu_check_strictly` tinyint(1)                                                    NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
    `dept_check_strictly` tinyint(1)                                                    NULL DEFAULT 1 COMMENT '机构树选择项是否关联显示',
    `status`              char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NOT NULL COMMENT '角色状态（0正常 1停用）',
    `del_flag`            char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time`         datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time`         datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`              varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 104
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '角色信息表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role`
VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', '0', 'admin', '2021-09-30 09:59:19', '', NULL, '超级管理员');
INSERT INTO `sys_role`
VALUES (2, '普通角色', 'common', 2, '1', 1, 1, '0', '0', 'admin', '2021-09-30 09:59:19', 'dev', '2021-09-30 10:58:36',
        '普通角色');

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`
(
    `role_id` bigint(20) NOT NULL COMMENT '角色ID',
    `dept_id` bigint(20) NOT NULL COMMENT '机构ID',
    PRIMARY KEY (`role_id`, `dept_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '角色和机构关联表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`
(
    `role_id` bigint(20) NOT NULL COMMENT '角色ID',
    `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '角色和菜单关联表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu`
VALUES (2, 100);
INSERT INTO `sys_role_menu`
VALUES (2, 1001);
INSERT INTO `sys_role_menu`
VALUES (2, 1002);
INSERT INTO `sys_role_menu`
VALUES (2, 1003);
INSERT INTO `sys_role_menu`
VALUES (2, 1004);
INSERT INTO `sys_role_menu`
VALUES (2, 1005);
INSERT INTO `sys_role_menu`
VALUES (2, 1006);
INSERT INTO `sys_role_menu`
VALUES (2, 1007);
INSERT INTO `sys_role_menu`
VALUES (2, 2000);
INSERT INTO `sys_role_menu`
VALUES (2, 2001);
INSERT INTO `sys_role_menu`
VALUES (2, 2002);
INSERT INTO `sys_role_menu`
VALUES (2, 2003);
INSERT INTO `sys_role_menu`
VALUES (2, 2004);
INSERT INTO `sys_role_menu`
VALUES (2, 2005);
INSERT INTO `sys_role_menu`
VALUES (2, 2006);
INSERT INTO `sys_role_menu`
VALUES (2, 2027);
INSERT INTO `sys_role_menu`
VALUES (2, 2028);
INSERT INTO `sys_role_menu`
VALUES (2, 2029);
INSERT INTO `sys_role_menu`
VALUES (2, 2030);
INSERT INTO `sys_role_menu`
VALUES (2, 2031);
INSERT INTO `sys_role_menu`
VALUES (2, 2032);
INSERT INTO `sys_role_menu`
VALUES (2, 2033);
INSERT INTO `sys_role_menu`
VALUES (2, 2034);
INSERT INTO `sys_role_menu`
VALUES (2, 2035);
INSERT INTO `sys_role_menu`
VALUES (2, 2036);
INSERT INTO `sys_role_menu`
VALUES (2, 2037);
INSERT INTO `sys_role_menu`
VALUES (2, 2038);
INSERT INTO `sys_role_menu`
VALUES (2, 2039);
INSERT INTO `sys_role_menu`
VALUES (2, 2040);
INSERT INTO `sys_role_menu`
VALUES (2, 2041);
INSERT INTO `sys_role_menu`
VALUES (2, 2042);
INSERT INTO `sys_role_menu`
VALUES (2, 2043);
INSERT INTO `sys_role_menu`
VALUES (2, 2044);
INSERT INTO `sys_role_menu`
VALUES (2, 2045);
INSERT INTO `sys_role_menu`
VALUES (2, 2046);
INSERT INTO `sys_role_menu`
VALUES (2, 2047);
INSERT INTO `sys_role_menu`
VALUES (2, 2048);
INSERT INTO `sys_role_menu`
VALUES (2, 2049);
INSERT INTO `sys_role_menu`
VALUES (2, 2050);
INSERT INTO `sys_role_menu`
VALUES (2, 2051);
INSERT INTO `sys_role_menu`
VALUES (2, 2052);
INSERT INTO `sys_role_menu`
VALUES (2, 2053);
INSERT INTO `sys_role_menu`
VALUES (2, 2054);
INSERT INTO `sys_role_menu`
VALUES (2, 2055);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`
(
    `user_id`     bigint(20)                                                    NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `dept_id`     bigint(20)                                                    NULL DEFAULT NULL COMMENT '机构ID',
    `user_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '用户账号',
    `nick_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '用户昵称',
    `user_type`   varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
    `email`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '用户邮箱',
    `phonenumber` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '手机号码',
    `position`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '职位',
    `sex`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
    `avatar`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '头像地址',
    `password`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '密码',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
    `del_flag`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `login_ip`    varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '最后登录IP',
    `login_date`  datetime(0)                                                   NULL DEFAULT NULL COMMENT '最后登录时间',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)                                                   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 101
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '用户信息表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user`
VALUES (1, 103, 'dev', '研发运维', '00', '', '15888888888', NULL, '1', '',
        '$2a$10$XYd7G7hXsfY14zyDITa1heVSgkD9sx4UPhcSPpWhBFXims3QF6Hy.', '0', '0', '127.0.0.1', '2021-10-19 16:44:45',
        'dev', '2021-09-30 09:59:19', 'dev', '2021-10-19 16:44:45', '管理员');
INSERT INTO `sys_user`
VALUES (100, NULL, '13012345678', '旭龙', '00', '', '', 'ceo', '0', '',
        '$2a$10$DJ3eXG.WVI0MjLY9NhYztubW9iVSrNiz25xlyjwgxRTItokf0dXcS', '0', '0', '127.0.0.1', '2021-10-19 16:54:08',
        'dev', '2021-10-09 10:57:13', '13012345678', '2021-10-19 16:54:08', NULL);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`
(
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `role_id` bigint(20) NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '用户和角色关联表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role`
VALUES (1, 1);
INSERT INTO `sys_user_role`
VALUES (100, 2);

SET FOREIGN_KEY_CHECKS = 1;

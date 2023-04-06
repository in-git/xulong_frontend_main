--
-- Table structure for table `ept_platform`
--
CREATE TABLE `ept_platform` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `uid` varchar(32) NOT NULL COMMENT '商户UID',
  `parent_uid` varchar(32) NULL COMMENT '总商户UID',
  `platform` varchar(32) NOT NULL COMMENT '平台标识',
  `status` char(1) NOT NULL DEFAULT '1' COMMENT '状态 (0已注册 1审核中 2已注销)',
  `user_id` bigint(20) NULL COMMENT '账号ID',
  `create_by` varchar(64)  DEFAULT 'SUNLUX' COMMENT '创建者',
  `create_time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_by` varchar(64)  DEFAULT 'SUNLUX' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '更新时间',
  PRIMARY KEY(`id`) USING BTREE,
  UNIQUE KEY (`uid`) USING BTREE,
  UNIQUE KEY (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='平台注册信息';

ALTER TABLE sys_user MODIFY COLUMN user_name varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户账号';
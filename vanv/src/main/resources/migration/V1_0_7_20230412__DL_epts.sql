ALTER TABLE ept_price_tag ADD `type` char(1) DEFAULT '0' NULL COMMENT '价签类型(0 水墨屏 1 彩屏)';
ALTER TABLE ept_price_tag CHANGE `type` `type` char(1) DEFAULT '0' NULL COMMENT '价签类型(0 水墨屏 1 彩屏)' AFTER fw_version;
ALTER TABLE ept_price_tag ADD v_last BIGINT DEFAULT 0 NULL COMMENT '已刷新版本';
ALTER TABLE ept_price_tag CHANGE v_last v_last BIGINT DEFAULT 0 NULL COMMENT '已刷新版本' AFTER `type`;
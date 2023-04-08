ALTER TABLE ept_saas_map ADD retry_tm INT DEFAULT -1 NULL COMMENT '下次通知时间';
ALTER TABLE ept_saas_map CHANGE retry_tm retry_tm INT DEFAULT -1 NULL COMMENT '下次通知时间' AFTER user_id;
ALTER TABLE ept_saas_map ADD notice varchar(255) NULL COMMENT '激活回调';
ALTER TABLE ept_saas_map CHANGE notice notice varchar(255) NULL COMMENT '激活回调' AFTER retry_tm;
ALTER TABLE ept_saas_map ADD sid varchar(32) NOT NULL COMMENT 'SID';
ALTER TABLE ept_saas_map CHANGE sid sid varchar(32) NOT NULL COMMENT 'SID' AFTER notice;
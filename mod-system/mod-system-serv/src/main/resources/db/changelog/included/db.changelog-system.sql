-- liquibase formatted sql
-- https://docs.liquibase.com/concepts/changelogs/sql-format.html
-- @formatter:off

-- changeset sephy:20240130-0012-01
ALTER TABLE `sys_download_item`
    ADD COLUMN `download_start_time` datetime NULL COMMENT '下载开始时间' AFTER `dl_state`;

-- changeset sephy:20240130-0012-02
-- validCheckSum: 9:6699011d8f8c8c4b9b2e7d3af9e018d7
-- validCheckSum: 9:eb8e9b2feb23dcc291e2c0d63d7dbe1b
update sys_download_item set download_start_time = updated_time where download_start_time is null and dl_state = 'DOWNLOADING';

-- changeset sephy:20240130-1319-01
ALTER TABLE`sys_download_item` ADD INDEX `idx_dl_state`(`dl_state`);
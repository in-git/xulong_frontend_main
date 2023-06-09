-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('saas平台信息', '1', '1', 'saas', 'saas/saas/index', 1, 0, 'C', '0', '0', 'saas:saas:list', '#', 'admin', sysdate(), '', null, 'saas平台信息菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('saas平台信息查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'saas:saas:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('saas平台信息新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'saas:saas:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('saas平台信息修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'saas:saas:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('saas平台信息删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'saas:saas:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('saas平台信息导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'saas:saas:export',       '#', 'admin', sysdate(), '', null, '');-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('平台注册信息', '1', '1', 'map', 'saas/map/index', 1, 0, 'C', '0', '0', 'saas:map:list', '#', 'admin', sysdate(), '', null, '平台注册信息菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('平台注册信息查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'saas:map:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('平台注册信息新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'saas:map:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('平台注册信息修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'saas:map:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('平台注册信息删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'saas:map:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('平台注册信息导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'saas:map:export',       '#', 'admin', sysdate(), '', null, '');-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('字体', '3', '1', 'fonts', 'fonts/fonts/index', 1, 0, 'C', '0', '0', 'fonts:fonts:list', '#', 'admin', sysdate(), '', null, '字体菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('字体查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'fonts:fonts:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('字体新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'fonts:fonts:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('字体修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'fonts:fonts:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('字体删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'fonts:fonts:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('字体导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'fonts:fonts:export',       '#', 'admin', sysdate(), '', null, '');-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('计划任务', '3', '1', 'jobs', 'jobs/jobs/index', 1, 0, 'C', '0', '0', 'jobs:jobs:list', '#', 'admin', sysdate(), '', null, '计划任务菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('计划任务查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'jobs:jobs:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('计划任务新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'jobs:jobs:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('计划任务修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'jobs:jobs:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('计划任务删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'jobs:jobs:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('计划任务导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'jobs:jobs:export',       '#', 'admin', sysdate(), '', null, '');
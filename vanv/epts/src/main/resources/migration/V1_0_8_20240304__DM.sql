-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD设备', '1', '1', 'device', 'media', 1, 0, 'C', '0', '0', 'media:device:list', '#', 'admin', sysdate(), '', null, 'LCD设备菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD设备查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'media:device:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD设备新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'media:device:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD设备修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'media:device:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD设备删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'media:device:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD设备导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'media:device:export',       '#', 'admin', sysdate(), '', null, '');

-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD下发记录', '1', '1', 'queue', 'media', 1, 0, 'C', '0', '0', 'media:queue:list', '#', 'admin', sysdate(), '', null, 'LCD下发记录菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD下发记录查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'media:queue:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD下发记录新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'media:queue:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD下发记录修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'media:queue:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('LCD下发记录删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'media:queue:remove',       '#', 'admin', sysdate(), '', null, '');


-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材尺寸', '1', '1', 'size', 'library', 1, 0, 'C', '0', '0', 'library:size:list', '#', 'admin', sysdate(), '', null, '素材尺寸菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材尺寸查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'library:size:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材尺寸新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'library:size:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材尺寸修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'library:size:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材尺寸删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'library:size:remove',       '#', 'admin', sysdate(), '', null, '');


-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材库', '1', '1', 'library', 'library', 1, 0, 'C', '0', '0', 'library:library:list', '#', 'admin', sysdate(), '', null, '素材库菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材库查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'library:library:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材库新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'library:library:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材库修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'library:library:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('素材库删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'library:library:remove',       '#', 'admin', sysdate(), '', null, '');


-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('闪灯记录', '1', '1', 'light', 'queue', 1, 0, 'C', '0', '0', 'queue:light:list', '#', 'admin', sysdate(), '', null, '闪灯记录菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('闪灯记录查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'queue:light:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('闪灯记录新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'queue:light:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('闪灯记录修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'queue:light:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('闪灯记录删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'queue:light:remove',       '#', 'admin', sysdate(), '', null, '');


-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('升级记录', '1', '1', 'upgrade', 'queue', 1, 0, 'C', '0', '0', 'queue:upgrade:list', '#', 'admin', sysdate(), '', null, '升级记录菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('升级记录查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'queue:upgrade:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('升级记录新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'queue:upgrade:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('升级记录修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'queue:upgrade:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('升级记录删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'queue:upgrade:remove',       '#', 'admin', sysdate(), '', null, '');

-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('APP版本信息', '1', '1', 'version', 'app', 1, 0, 'C', '0', '0', 'app:version:list', '#', 'admin', sysdate(), '', null, 'APP版本信息菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('APP版本信息查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'app:version:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('APP版本信息新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'app:version:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('APP版本信息修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'app:version:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('APP版本信息删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'app:version:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('APP版本信息导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'app:version:export',       '#', 'admin', sysdate(), '', null, '');

-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('变价记录', '1', '1', 'record', 'goods', 1, 0, 'C', '0', '0', 'goods:record:list', '#', 'admin', sysdate(), '', null, '变价记录菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('变价记录查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'goods:record:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('变价记录新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'goods:record:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('变价记录修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'goods:record:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('变价记录删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'goods:record:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('变价记录导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'goods:record:export',       '#', 'admin', sysdate(), '', null, '');

-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('广告投放', '1', '1', 'publicize', 'publicize', 1, 0, 'C', '0', '0', 'publicize:publicize:list', '#', 'admin', sysdate(), '', null, '广告投放菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('广告投放查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'publicize:publicize:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('广告投放新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'publicize:publicize:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('广告投放修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'publicize:publicize:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('广告投放删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'publicize:publicize:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('广告投放导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'publicize:publicize:export',       '#', 'admin', sysdate(), '', null, '');

-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题模板', '1', '1', 'template', 'theme', 1, 0, 'C', '0', '0', 'theme:template:list', '#', 'admin', sysdate(), '', null, '主题模板菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题模板查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'theme:template:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题模板新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'theme:template:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题模板修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'theme:template:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题模板删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'theme:template:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题模板导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'theme:template:export',       '#', 'admin', sysdate(), '', null, '');

-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题组件', '1', '1', 'component', 'theme', 1, 0, 'C', '0', '0', 'theme:component:list', '#', 'admin', sysdate(), '', null, '主题组件菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题组件查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'theme:component:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题组件新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'theme:component:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题组件修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'theme:component:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题组件删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'theme:component:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('主题组件导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'theme:component:export',       '#', 'admin', sysdate(), '', null, '');
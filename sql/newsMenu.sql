-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('新闻', '1', '1', 'news', 'mall_news/news/index', 1, 0, 'C', '0', '0', 'mall_news:news:list', '#', 'admin', sysdate(), '', null, '新闻菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('新闻查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'mall_news:news:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('新闻新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'mall_news:news:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('新闻修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'mall_news:news:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('新闻删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'mall_news:news:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('新闻导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'mall_news:news:export',       '#', 'admin', sysdate(), '', null, '');
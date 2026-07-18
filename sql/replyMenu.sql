-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('商品评价（评论）', '1', '1', 'reply', 'ruoyi-mall/reply/index', 1, 0, 'C', '0', '0', 'ruoyi-mall:reply:list', '#', 'admin', sysdate(), '', null, '商品评价（评论）菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('商品评价（评论）查询', @parentId, '1',  '#', '', 1, 0, 'F', '0', '0', 'ruoyi-mall:reply:query',        '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('商品评价（评论）新增', @parentId, '2',  '#', '', 1, 0, 'F', '0', '0', 'ruoyi-mall:reply:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('商品评价（评论）修改', @parentId, '3',  '#', '', 1, 0, 'F', '0', '0', 'ruoyi-mall:reply:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('商品评价（评论）删除', @parentId, '4',  '#', '', 1, 0, 'F', '0', '0', 'ruoyi-mall:reply:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('商品评价（评论）导出', @parentId, '5',  '#', '', 1, 0, 'F', '0', '0', 'ruoyi-mall:reply:export',       '#', 'admin', sysdate(), '', null, '');
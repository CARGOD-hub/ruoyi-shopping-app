-- =====================================================================
-- 购物车表 mall_cart
-- 说明：表结构遵循 RuoYi 标准约定：主键 bigint 自增、del_flag 逻辑删除、
--       标准字段 create_by/create_time/update_by/update_time/remark。
--       依赖 mall_product 商品表，通过 product_id 关联；
--       依赖 sys_user 用户表，通过 user_id 关联。
--       product_price / product_name / product_image 为加入购物车时的快照，
--       防止商品后续改价 / 改名后购物车展示异常。
-- =====================================================================

-- ----------------------------
-- 购物车表 mall_cart
-- ----------------------------
drop table if exists mall_cart;
create table mall_cart (
  cart_id           bigint(20)      not null auto_increment    comment '购物车ID',
  user_id           bigint(20)      default 0                  comment '用户ID',
  product_id        bigint(20)      default 0                  comment '商品ID',
  cart_num          int(11)         default 1                  comment '购物车商品数量',
  product_price     decimal(10,2)   default 0.00               comment '商品价格（加入购物车时快照）',
  product_name      varchar(100)    default ''                 comment '商品名称（快照）',
  product_image     varchar(255)    default ''                 comment '商品主图地址（快照）',
  sku               varchar(500)    default ''                 comment '商品规格属性值，多个逗号隔开',
  is_checked        char(1)         default '1'                comment '是否选中（0未选中 1选中）',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (cart_id),
  key idx_user_id (user_id),
  key idx_product_id (product_id)
) engine=innodb auto_increment=1 comment = '购物车表' default charset=utf8mb4;

-- 初始化-购物车测试数据
insert into mall_cart (user_id, product_id, cart_num, product_price, product_name, product_image, sku, is_checked, status, create_by, create_time) values
(1, 1, 1, 99.00,  '无线蓝牙耳机', 'https://picsum.photos/seed/p1/400/400', '白色',     '1', '0', 'admin', sysdate()),
(1, 3, 2, 49.00,  '纯棉短袖T恤', 'https://picsum.photos/seed/p3/400/400', 'L,黑色',   '1', '0', 'admin', sysdate()),
(2, 2, 1, 199.00, '机械键盘',     'https://picsum.photos/seed/p2/400/400', '青轴,RGB', '0', '0', 'admin', sysdate());

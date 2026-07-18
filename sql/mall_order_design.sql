-- =====================================================================
-- 聚商盈电商系统 - 订单数据库表设计（订单头 + 独立订单项）
-- =====================================================================
-- 设计目标：把「一件商品订单」改造为「一单多件」结构。
--   原 mall_order 把 product_id / product_name / quantity 内嵌在订单头，
--   只能装一件商品。现将「商品明细」抽出为独立表 mall_order_item，
--   形成  mall_order（1）──< mall_order_item（N）  的一对多关系。
--
-- 设计约定（与现有 mall_product / mall_cart / mall_order 保持一致）：
--   - 主键 bigint 自增
--   - del_flag 逻辑删除（0存在，2删除）
--   - 标准字段 create_by / create_time / update_by / update_time / remark
--   - 金额 decimal(10,2)，引擎 innodb，字符集 utf8mb4
--   - 商品名称/单价/图片在明细里做「下单时快照」，不实时 join 商品表
--   - 不使用物理外键，仅以字段注释标明关联关系（RuoYi 习惯）
-- =====================================================================


-- ----------------------------
-- 1、订单头表 mall_order（改造：移除内嵌的商品字段）
-- ----------------------------
drop table if exists mall_order;
create table mall_order (
  order_id          bigint(20)      not null auto_increment    comment '订单ID',
  order_no          varchar(64)     default ''                 comment '订单编号（唯一，下单时生成）',
  user_id           bigint(20)      default 0                  comment '下单用户ID（关联 sys_user.user_id）',
  total_price       decimal(10,2)   default 0.00               comment '订单总金额（= 所有订单项 subtotal 之和）',
  pay_type          char(1)         default '0'                comment '支付方式（0未支付 1微信 2支付宝 3银行卡，可扩展）',
  receiver_name     varchar(50)     default ''                 comment '收货人',
  receiver_phone    varchar(20)     default ''                 comment '收货电话',
  receiver_address  varchar(255)    default ''                 comment '收货地址',
  status            char(1)         default '0'                comment '订单状态（0待付款 1已付款 2已发货 3已完成 4已取消）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                    comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                    comment '更新时间',
  remark            varchar(500)    default ''                  comment '备注',
  primary key (order_id),
  unique key uk_order_no (order_no),
  key idx_user_id (user_id)
) engine=innodb auto_increment=1 comment = '订单头表' default charset=utf8mb4;


-- ----------------------------
-- 2、订单项表 mall_order_item（新增：一单多件，独立成表）
-- ----------------------------
drop table if exists mall_order_item;
create table mall_order_item (
  order_item_id     bigint(20)      not null auto_increment    comment '订单项ID',
  order_id          bigint(20)      default 0                  comment '所属订单ID（关联 mall_order.order_id）',
  product_id        bigint(20)      default 0                  comment '商品ID（关联 mall_product.product_id，快照用）',
  product_name      varchar(100)    default ''                 comment '商品名称（下单时快照）',
  product_price     decimal(10,2)   default 0.00               comment '商品单价（下单时快照，单位：元）',
  product_image     varchar(255)    default ''                 comment '商品主图（下单时快照）',
  quantity          int(11)         default 1                  comment '购买数量',
  subtotal          decimal(10,2)   default 0.00               comment '小计金额（= product_price * quantity）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                    comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                    comment '更新时间',
  remark            varchar(500)    default ''                  comment '备注',
  primary key (order_item_id),
  key idx_order_id (order_id),
  key idx_product_id (product_id)
) engine=innodb auto_increment=1 comment = '订单项表（订单明细）' default charset=utf8mb4;


-- =====================================================================
-- 3、查询示例（演示一对多关系）
-- =====================================================================
-- 查看某订单的全部商品明细：
--   select * from mall_order_item where order_id = ? and del_flag = '0';
--
-- 查看订单头 + 明细（一单多件一次性取出）：
--   select o.order_id, o.order_no, o.total_price, o.status,
--          i.product_name, i.product_price, i.quantity, i.subtotal
--   from mall_order o
--   left join mall_order_item i on i.order_id = o.order_id and i.del_flag = '0'
--   where o.order_id = ? and o.del_flag = '0';
-- =====================================================================


-- =====================================================================
-- 4、示例数据（一单多件：订单 NO20260707001 含 2 件商品）
-- =====================================================================
insert into mall_order (order_no, user_id, total_price, pay_type, receiver_name, receiver_phone, receiver_address, status, create_by, create_time) values
('NO20260707001', 1, 397.00, '1', '张三', '13800000001', '广东省深圳市南山区', '1', 'admin', sysdate());

-- 注意：order_item 的 order_id 需与上一条订单实际生成的 order_id 对应；
--       下面用子查询取该订单的 order_id，便于直接执行。
insert into mall_order_item (order_id, product_id, product_name, product_price, product_image, quantity, subtotal, create_by, create_time)
select o.order_id, 1, '无线蓝牙耳机', 99.00, 'https://picsum.photos/seed/p1/400/400', 1, 99.00,  'admin', sysdate()
from mall_order o where o.order_no = 'NO20260707001'
union all
select o.order_id, 4, '运动跑鞋',    299.00, 'https://picsum.photos/seed/p4/400/400', 1, 299.00, 'admin', sysdate()
from mall_order o where o.order_no = 'NO20260707001';

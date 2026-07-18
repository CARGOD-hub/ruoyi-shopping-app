-- =====================================================================
-- 聚商盈电商系统 - 业务表初始化 SQL（商品 / 轮播 / 订单 / 新闻）
-- 说明：建表 + 测试数据，直接在本库（ry-vue）执行即可。
--       表结构遵循 RuoYi 标准约定：主键 bigint 自增、del_flag 逻辑删除、
--       标准字段 create_by/create_time/update_by/update_time/remark。
--       配合后台「代码生成器」导入即可一键生成前后端代码（路线 A）。
-- =====================================================================


-- ----------------------------
-- 1、商品表 mall_product
-- ----------------------------
drop table if exists mall_product;
create table mall_product (
  product_id        bigint(20)      not null auto_increment    comment '商品ID',
  product_name      varchar(100)    default ''                 comment '商品名称',
  product_price     decimal(10,2)   default 0.00               comment '商品价格',
  product_image     varchar(255)    default ''                 comment '商品主图地址',
  product_stock     int(11)         default 0                  comment '库存数量',
  category_id       bigint(20)      default 0                  comment '所属分类ID',
  product_desc      varchar(500)    default ''                 comment '商品描述',
  sort_order        bigint(20)      default 0                  comment '排序',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                    comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                    comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (product_id)
) engine=innodb auto_increment=1 comment = '商品表' default charset=utf8mb4;

-- 初始化-商品测试数据
insert into mall_product (product_name, product_price, product_image, product_stock, category_id, product_desc, sort_order, status, create_by, create_time) values
('无线蓝牙耳机',   99.00,  'https://picsum.photos/seed/p1/400/400', 100, 1, '高音质主动降噪，续航30小时', 1, '0', 'admin', sysdate()),
('机械键盘',       199.00, 'https://picsum.photos/seed/p2/400/400', 50,  1, 'RGB背光，青轴手感',        2, '0', 'admin', sysdate()),
('纯棉短袖T恤',    49.00,  'https://picsum.photos/seed/p3/400/400', 200, 2, '夏季透气，多色可选',        3, '0', 'admin', sysdate()),
('运动跑鞋',       299.00, 'https://picsum.photos/seed/p4/400/400', 80,  2, '轻量缓震，适合日常跑步',    4, '0', 'admin', sysdate()),
('保温杯',         39.00,  'https://picsum.photos/seed/p5/400/400', 150, 3, '316不锈钢，12小时保温',     5, '0', 'admin', sysdate());


-- ----------------------------
-- 2、轮播图表 mall_banner
-- ----------------------------
drop table if exists mall_banner;
create table mall_banner (
  banner_id         bigint(20)      not null auto_increment    comment '轮播ID',
  banner_title      varchar(100)    default ''                 comment '轮播标题',
  banner_image      varchar(255)    default ''                 comment '轮播图片地址',
  banner_url        varchar(255)    default ''                 comment '跳转地址（商品ID或外链，可空）',
  sort_order        bigint(20)      default 0                  comment '排序',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                    comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                    comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (banner_id)
) engine=innodb auto_increment=1 comment = '轮播图表' default charset=utf8mb4;

-- 初始化-轮播测试数据
insert into mall_banner (banner_title, banner_image, banner_url, sort_order, status, create_by, create_time) values
('夏季新品首发', 'https://picsum.photos/seed/b1/750/350', '1',  1, '0', 'admin', sysdate()),
('数码配件专场', 'https://picsum.photos/seed/b2/750/350', '2',  2, '0', 'admin', sysdate()),
('运动健康季',   'https://picsum.photos/seed/b3/750/350', '4',  3, '0', 'admin', sysdate());


-- ----------------------------
-- 3、订单表 mall_order
-- ----------------------------
drop table if exists mall_order;
create table mall_order (
  order_id          bigint(20)      not null auto_increment    comment '订单ID',
  order_no          varchar(64)     default ''                 comment '订单编号',
  user_id           bigint(20)      default 0                  comment '下单用户ID',
  product_id        bigint(20)      default 0                  comment '商品ID',
  product_name      varchar(100)    default ''                 comment '商品名称（下单时快照）',
  quantity          int(11)         default 1                  comment '购买数量',
  total_price       decimal(10,2)   default 0.00               comment '订单总金额',
  receiver_name     varchar(50)     default ''                 comment '收货人',
  receiver_phone    varchar(20)     default ''                 comment '收货电话',
  receiver_address  varchar(255)    default ''                 comment '收货地址',
  status            char(1)         default '0'                comment '订单状态（0待付款 1已付款 2已发货 3已完成 4已取消）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                    comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                    comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (order_id)
) engine=innodb auto_increment=1 comment = '订单表' default charset=utf8mb4;

-- 初始化-订单测试数据（示例，阶段2登录后由App下单产生）
insert into mall_order (order_no, user_id, product_id, product_name, quantity, total_price, receiver_name, receiver_phone, receiver_address, status, create_by, create_time) values
('NO20260707001', 1, 1, '无线蓝牙耳机', 1, 99.00,  '张三', '13800000001', '广东省深圳市南山区', '1', 'admin', sysdate()),
('NO20260707002', 1, 3, '纯棉短袖T恤', 2, 98.00,  '张三', '13800000001', '广东省深圳市南山区', '2', 'admin', sysdate());


-- ----------------------------
-- 4、新闻表 mall_news
-- ----------------------------
drop table if exists mall_news;
create table mall_news (
  news_id           bigint(20)      not null auto_increment    comment '新闻ID',
  news_title        varchar(200)    default ''                 comment '新闻标题',
  news_image        varchar(255)    default ''                 comment '封面图片',
  news_summary      varchar(300)    default ''                 comment '新闻摘要',
  news_content      text                                        comment '新闻内容',
  author            varchar(50)     default ''                 comment '作者',
  sort_order        bigint(20)      default 0                  comment '排序',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                    comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                    comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (news_id)
) engine=innodb auto_increment=1 comment = '新闻表' default charset=utf8mb4;

-- 初始化-新闻测试数据
insert into mall_news (news_title, news_image, news_summary, news_content, author, sort_order, status, create_by, create_time) values
('聚商盈商城正式上线', 'https://picsum.photos/seed/n1/400/240', '一站式购物平台，商品丰富优惠多多', '历经数月打磨，聚商盈一体化电商系统正式上线，欢迎体验！', '官方', 1, '0', 'admin', sysdate()),
('夏季大促倒计时',   'https://picsum.photos/seed/n2/400/240', '数码、服饰、家居全场低至5折',     '夏季购物狂欢即将开启，敬请期待更多惊喜优惠。',     '运营', 2, '0', 'admin', sysdate());


-- 5、商品分类表
CREATE TABLE `mall_category` (
  `category_id`   BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(50)   NOT NULL COMMENT '分类名称',
  `parent_id`     BIGINT(20)   DEFAULT 0 COMMENT '父分类ID（0=一级分类）',
  `sort_order`    INT(11)       DEFAULT 0 COMMENT '排序',
  `icon`          VARCHAR(255)  DEFAULT '' COMMENT '图标地址',
  `status`        CHAR(1)       DEFAULT '0' COMMENT '状态（0=正常 1=停用）',
  `create_by`     VARCHAR(64)   DEFAULT '',
  `create_time`   DATETIME      DEFAULT NULL,
  `update_by`     VARCHAR(64)   DEFAULT '',
  `update_time`   DATETIME      DEFAULT NULL,
  `remark`        VARCHAR(500)  DEFAULT NULL,
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

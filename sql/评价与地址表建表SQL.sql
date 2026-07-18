-- =============================================================
-- 《聚商盈一体化电商系统》— 评价表 & 地址表 建表 SQL
-- 引擎: InnoDB | 字符集: utf8mb4 | 兼容: MySQL 5.7
-- 数据来源: 《聚商盈一体化电商系统》数据库设计说明书
-- 说明:
--   * `允许空` 列有 √ 的字段 → 设为 NULL，可空
--   * 其余字段 → NOT NULL，并补充文档给出的默认值
--   * eb_store_product_reply 中的 `unique` 为 MySQL 保留字，已用反引号包裹
-- =============================================================


-- -------------------------------------------------------------
-- 1) eb_store_product_reply  商品评价（评论）表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `eb_store_product_reply`;
CREATE TABLE `eb_store_product_reply` (
  `id`                      int(11)       NOT NULL AUTO_INCREMENT                       COMMENT '评论ID',
  `product_id`              int(11)       NULL     DEFAULT NULL                          COMMENT '商品ID',
  `user_id`                 int(11)       NULL     DEFAULT NULL                          COMMENT '用户ID',
  `product_score`           tinyint(1)    NOT NULL DEFAULT '0'                          COMMENT '商品分数',
  `service_score`           tinyint(1)    NOT NULL DEFAULT '0'                          COMMENT '服务分数',
  `conformity_score`        tinyint(1)    NULL     DEFAULT '0'                           COMMENT '商品符合度评分',
  `service_attitude_score`  tinyint(1)    NULL     DEFAULT '0'                           COMMENT '店家服务态度评分',
  `delivery_speed_score`    tinyint(1)    NULL     DEFAULT '0'                           COMMENT '快递配送速度评分',
  `comment`                 varchar(512)  NOT NULL DEFAULT ''                           COMMENT '评论内容',
  `images`                  varchar(1024) NULL     DEFAULT NULL                          COMMENT '评价图片URL',
  `create_time`             timestamp     NULL     DEFAULT CURRENT_TIMESTAMP             COMMENT '创建时间',
  `update_time`             timestamp     NULL     DEFAULT CURRENT_TIMESTAMP             COMMENT '更新时间',
  `sku`                     varchar(128)  NOT NULL DEFAULT ''                           COMMENT '商品规格属性值,多个,号隔开',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价（评论）表';



-- -------------------------------------------------------------
-- 2) eb_user_address  用户地址表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `eb_user_address`;
CREATE TABLE `eb_user_address` (
  `id`          mediumint(9)   NOT NULL AUTO_INCREMENT                       COMMENT '用户地址id',
  `uid`         int(11)        NULL     DEFAULT NULL                          COMMENT '用户id',
  `real_name`   varchar(32)    NULL     DEFAULT NULL                          COMMENT '收货人姓名',
  `phone`       varchar(16)    NULL     DEFAULT NULL                          COMMENT '收货人电话',
  `province`    varchar(64)    NULL     DEFAULT NULL                          COMMENT '收货人所在省',
  `city`        varchar(64)    NULL     DEFAULT NULL                          COMMENT '收货人所在市',
  `city_id`     int(11)        NULL     DEFAULT NULL                          COMMENT '城市id',
  `district`    varchar(64)    NULL     DEFAULT NULL                          COMMENT '收货人所在区',
  `detail`      varchar(256)   NULL     DEFAULT NULL                          COMMENT '收货人详细地址',
  `post_code`   int(11)        NULL     DEFAULT NULL                          COMMENT '邮编',
  `longitude`   varchar(16)    NULL     DEFAULT NULL                          COMMENT '经度',
  `latitude`    varchar(16)    NULL     DEFAULT NULL                          COMMENT '纬度',
  `is_default`  tinyint(1)     NULL     DEFAULT NULL                          COMMENT '是否默认',
  `is_del`      tinyint(1)     NULL     DEFAULT NULL                          COMMENT '是否删除',
  `create_time` timestamp      NULL     DEFAULT CURRENT_TIMESTAMP            COMMENT '创建时间',
  `update_time` timestamp      NULL     DEFAULT CURRENT_TIMESTAMP            COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';


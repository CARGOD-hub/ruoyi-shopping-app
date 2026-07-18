-- App 会员用户表
DROP TABLE IF EXISTS mall_user;
CREATE TABLE mall_user (
  user_id       BIGINT(20)      NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  phone         VARCHAR(11)     NOT NULL                COMMENT '手机号',
  nickname      VARCHAR(50)     DEFAULT ''              COMMENT '昵称',
  password      VARCHAR(100)    DEFAULT ''              COMMENT '密码',
  status        CHAR(1)         DEFAULT '0'             COMMENT '状态（0正常 1停用）',
  del_flag      CHAR(1)         DEFAULT '0'             COMMENT '删除标志（0存在 2删除）',
  create_time   DATETIME                                COMMENT '注册时间',
  update_time   DATETIME                                COMMENT '更新时间',
  remark        VARCHAR(500)    DEFAULT ''              COMMENT '备注',
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_mall_user_phone (phone)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='App会员用户表';

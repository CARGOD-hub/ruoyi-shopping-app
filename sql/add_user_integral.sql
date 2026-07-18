-- 为 sys_user 表添加积分字段，支持用户详情接口展示积分
ALTER TABLE sys_user ADD COLUMN integral BIGINT NULL DEFAULT 0 COMMENT '用户积分' AFTER role_id;

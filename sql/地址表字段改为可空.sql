-- eb_user_address: make columns nullable (already applied to ryv database)
-- Usage: mysql -uroot -p ryv < this-file.sql

ALTER TABLE `eb_user_address`
  MODIFY `uid`         int(11)      NULL DEFAULT NULL,
  MODIFY `real_name`   varchar(32)  NULL DEFAULT NULL,
  MODIFY `phone`       varchar(16)  NULL DEFAULT NULL,
  MODIFY `province`    varchar(64)  NULL DEFAULT NULL,
  MODIFY `city`        varchar(64)  NULL DEFAULT NULL,
  MODIFY `city_id`     int(11)      NULL DEFAULT NULL,
  MODIFY `district`    varchar(64)  NULL DEFAULT NULL,
  MODIFY `detail`      varchar(256) NULL DEFAULT NULL,
  MODIFY `post_code`   int(11)      NULL DEFAULT NULL,
  MODIFY `longitude`   varchar(16)  NULL DEFAULT NULL,
  MODIFY `latitude`    varchar(16)  NULL DEFAULT NULL,
  MODIFY `is_default`  tinyint(1)   NULL DEFAULT NULL,
  MODIFY `is_del`      tinyint(1)   NULL DEFAULT NULL;

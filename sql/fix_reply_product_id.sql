-- 修复评价表中 product_id / user_id 为空的历史数据
-- 将未绑定商品的评价挂到商品 5（保温杯），可按实际业务改 ID

UPDATE eb_store_product_reply
SET product_id = 5,
    user_id = IFNULL(user_id, 1)
WHERE product_id IS NULL OR product_id = 0;

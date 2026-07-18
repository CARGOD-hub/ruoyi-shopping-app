package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.MallOrderItem;

public interface MallOrderItemMapper 
{
    public MallOrderItem selectMallOrderItemByOrderItemId(Long orderItemId);

    public List<MallOrderItem> selectMallOrderItemList(MallOrderItem mallOrderItem);

    public List<MallOrderItem> selectMallOrderItemListByOrderId(Long orderId);

    public int insertMallOrderItem(MallOrderItem mallOrderItem);

    public int updateMallOrderItem(MallOrderItem mallOrderItem);

    public int deleteMallOrderItemByOrderItemId(Long orderItemId);

    public int deleteMallOrderItemByOrderIds(Long[] orderIds);

    public int insertBatchMallOrderItem(List<MallOrderItem> items);
}
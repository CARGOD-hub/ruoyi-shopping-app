package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.MallOrder;

public interface MallOrderMapper 
{
    public MallOrder selectMallOrderByOrderId(Long orderId);

    public List<MallOrder> selectMallOrderList(MallOrder mallOrder);

    public List<MallOrder> selectMallOrderListByUserId(Long userId);

    public int insertMallOrder(MallOrder mallOrder);

    public int updateMallOrder(MallOrder mallOrder);

    public int deleteMallOrderByOrderId(Long orderId);

    public int deleteMallOrderByOrderIds(Long[] orderIds);

    public int updateMallOrderStatus(MallOrder mallOrder);
}
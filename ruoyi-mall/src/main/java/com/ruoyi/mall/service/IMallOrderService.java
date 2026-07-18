package com.ruoyi.mall.service;

import java.math.BigDecimal;
import java.util.List;
import com.ruoyi.mall.domain.MallOrder;

public interface IMallOrderService 
{
    public MallOrder selectMallOrderByOrderId(Long orderId);

    public List<MallOrder> selectMallOrderList(MallOrder mallOrder);

    public List<MallOrder> selectMallOrderListByUserId(Long userId);

    public MallOrder selectMallOrderWithItems(Long orderId);

    public List<MallOrder> selectMallOrderListWithItemsByUserId(Long userId);

    public int insertMallOrder(MallOrder mallOrder);

    public int updateMallOrder(MallOrder mallOrder);

    public int deleteMallOrderByOrderId(Long orderId);

    public int deleteMallOrderByOrderIds(Long[] orderIds);

    public int updateMallOrderStatus(Long orderId, String status);

    public int updateMallOrderStatus(Long orderId, String status, String payType);

    public MallOrder createOrder(Long userId, List<Long> cartIds, String receiverName, String receiverPhone, String receiverAddress);

    public MallOrder createOrderDirect(Long userId, Long productId, String productName, BigDecimal productPrice, String productImage, Integer quantity, String receiverName, String receiverPhone, String receiverAddress);
}
package com.ruoyi.mall.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.mall.mapper.MallOrderMapper;
import com.ruoyi.mall.mapper.MallOrderItemMapper;
import com.ruoyi.mall.mapper.MallCartMapper;
import com.ruoyi.mall.domain.MallOrder;
import com.ruoyi.mall.domain.MallOrderItem;
import com.ruoyi.mall.domain.MallCart;
import com.ruoyi.mall.service.IMallOrderService;

@Service
public class MallOrderServiceImpl implements IMallOrderService 
{
    @Autowired
    private MallOrderMapper mallOrderMapper;

    @Autowired
    private MallOrderItemMapper mallOrderItemMapper;

    @Autowired
    private MallCartMapper mallCartMapper;

    @Override
    public MallOrder selectMallOrderByOrderId(Long orderId)
    {
        return mallOrderMapper.selectMallOrderByOrderId(orderId);
    }

    @Override
    public List<MallOrder> selectMallOrderList(MallOrder mallOrder)
    {
        return mallOrderMapper.selectMallOrderList(mallOrder);
    }

    @Override
    public List<MallOrder> selectMallOrderListByUserId(Long userId)
    {
        return mallOrderMapper.selectMallOrderListByUserId(userId);
    }

    @Override
    public MallOrder selectMallOrderWithItems(Long orderId)
    {
        MallOrder order = mallOrderMapper.selectMallOrderByOrderId(orderId);
        if (order != null) {
            List<MallOrderItem> items = mallOrderItemMapper.selectMallOrderItemListByOrderId(orderId);
            order.setItems(items);
        }
        return order;
    }

    @Override
    public List<MallOrder> selectMallOrderListWithItemsByUserId(Long userId)
    {
        List<MallOrder> orders = mallOrderMapper.selectMallOrderListByUserId(userId);
        for (MallOrder order : orders) {
            List<MallOrderItem> items = mallOrderItemMapper.selectMallOrderItemListByOrderId(order.getOrderId());
            order.setItems(items);
        }
        return orders;
    }

    @Override
    @Transactional
    public int insertMallOrder(MallOrder mallOrder)
    {
        mallOrder.setCreateTime(DateUtils.getNowDate());
        mallOrder.setDelFlag("0");
        int result = mallOrderMapper.insertMallOrder(mallOrder);
        
        List<MallOrderItem> items = mallOrder.getItems();
        if (items != null && !items.isEmpty()) {
            for (MallOrderItem item : items) {
                item.setOrderId(mallOrder.getOrderId());
                item.setDelFlag("0");
                item.setCreateTime(DateUtils.getNowDate());
            }
            mallOrderItemMapper.insertBatchMallOrderItem(items);
        }
        
        return result;
    }

    @Override
    public int updateMallOrder(MallOrder mallOrder)
    {
        mallOrder.setUpdateTime(DateUtils.getNowDate());
        return mallOrderMapper.updateMallOrder(mallOrder);
    }

    @Override
    @Transactional
    public int deleteMallOrderByOrderId(Long orderId)
    {
        mallOrderItemMapper.deleteMallOrderItemByOrderIds(new Long[]{orderId});
        return mallOrderMapper.deleteMallOrderByOrderId(orderId);
    }

    @Override
    @Transactional
    public int deleteMallOrderByOrderIds(Long[] orderIds)
    {
        mallOrderItemMapper.deleteMallOrderItemByOrderIds(orderIds);
        return mallOrderMapper.deleteMallOrderByOrderIds(orderIds);
    }

    @Override
    public int updateMallOrderStatus(Long orderId, String status)
    {
        return updateMallOrderStatus(orderId, status, null);
    }

    @Override
    public int updateMallOrderStatus(Long orderId, String status, String payType)
    {
        MallOrder order = new MallOrder();
        order.setOrderId(orderId);
        order.setStatus(status);
        if (payType != null) {
            order.setPayType(payType);
        } else if ("1".equals(status)) {
            order.setPayType("1");
        }
        return mallOrderMapper.updateMallOrderStatus(order);
    }

    @Override
    @Transactional
    public MallOrder createOrder(Long userId, List<Long> cartIds, String receiverName, String receiverPhone, String receiverAddress)
    {
        List<Long> normalizedCartIds = normalizeCartIds(cartIds);
        List<MallCart> cartList = new ArrayList<>();
        for (Long cartId : normalizedCartIds) {
            MallCart cart = mallCartMapper.selectMallCartByCartId(cartId);
            if (cart != null && "0".equals(cart.getDelFlag())) {
                cartList.add(cart);
            }
        }

        if (cartList.isEmpty()) {
            return null;
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        for (MallCart cart : cartList) {
            BigDecimal subtotal = cart.getProductPrice().multiply(BigDecimal.valueOf(cart.getCartNum()));
            totalPrice = totalPrice.add(subtotal);
        }

        MallOrder order = new MallOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setPayType("0");
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setStatus("0");
        order.setDelFlag("0");
        order.setCreateBy(String.valueOf(userId));
        order.setCreateTime(DateUtils.getNowDate());

        mallOrderMapper.insertMallOrder(order);

        List<MallOrderItem> items = new ArrayList<>();
        for (MallCart cart : cartList) {
            MallOrderItem item = new MallOrderItem();
            item.setOrderId(order.getOrderId());
            item.setProductId(cart.getProductId());
            item.setProductName(cart.getProductName());
            item.setProductPrice(cart.getProductPrice());
            item.setProductImage(cart.getProductImage());
            item.setQuantity(cart.getCartNum());
            item.setSubtotal(cart.getProductPrice().multiply(BigDecimal.valueOf(cart.getCartNum())));
            item.setDelFlag("0");
            item.setCreateBy(String.valueOf(userId));
            item.setCreateTime(DateUtils.getNowDate());
            items.add(item);
        }

        mallOrderItemMapper.insertBatchMallOrderItem(items);

        for (Long cartId : normalizedCartIds) {
            mallCartMapper.deleteMallCartByCartId(cartId);
        }

        order.setItems(items);
        return order;
    }

    private List<Long> normalizeCartIds(List<Long> cartIds)
    {
        List<Long> normalized = new ArrayList<>();
        if (cartIds == null) {
            return normalized;
        }
        List<?> rawCartIds = cartIds;
        for (int i = 0; i < rawCartIds.size(); i++) {
            Object cartId = rawCartIds.get(i);
            if (cartId != null) {
                normalized.add(Long.valueOf(cartId.toString()));
            }
        }
        return normalized;
    }

    @Override
    @Transactional
    public MallOrder createOrderDirect(Long userId, Long productId, String productName, BigDecimal productPrice, String productImage, Integer quantity, String receiverName, String receiverPhone, String receiverAddress)
    {
        MallOrder order = new MallOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalPrice(productPrice.multiply(BigDecimal.valueOf(quantity)));
        order.setPayType("0");
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setStatus("0");
        order.setDelFlag("0");
        order.setCreateBy(String.valueOf(userId));
        order.setCreateTime(DateUtils.getNowDate());

        mallOrderMapper.insertMallOrder(order);

        MallOrderItem item = new MallOrderItem();
        item.setOrderId(order.getOrderId());
        item.setProductId(productId);
        item.setProductName(productName);
        item.setProductPrice(productPrice);
        item.setProductImage(productImage);
        item.setQuantity(quantity);
        item.setSubtotal(productPrice.multiply(BigDecimal.valueOf(quantity)));
        item.setDelFlag("0");
        item.setCreateBy(String.valueOf(userId));
        item.setCreateTime(DateUtils.getNowDate());

        mallOrderItemMapper.insertMallOrderItem(item);

        order.setItems(List.of(item));
        return order;
    }

    private String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000;
        return "NO" + dateStr + randomNum;
    }
}
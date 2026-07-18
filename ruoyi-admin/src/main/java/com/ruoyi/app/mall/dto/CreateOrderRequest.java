package com.ruoyi.app.mall.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderRequest
{
    private Long userId;
    private List<Long> cartIds = new ArrayList<>();
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public List<Long> getCartIds()
    {
        return cartIds;
    }

    @JsonSetter("cartIds")
    public void setCartIds(List<?> rawCartIds)
    {
        this.cartIds = new ArrayList<>();
        if (rawCartIds == null) {
            return;
        }
        for (Object cartId : rawCartIds) {
            if (cartId != null) {
                this.cartIds.add(Long.valueOf(cartId.toString()));
            }
        }
    }

    public String getReceiverName()
    {
        return receiverName;
    }

    public void setReceiverName(String receiverName)
    {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone()
    {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone)
    {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress()
    {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress)
    {
        this.receiverAddress = receiverAddress;
    }
}

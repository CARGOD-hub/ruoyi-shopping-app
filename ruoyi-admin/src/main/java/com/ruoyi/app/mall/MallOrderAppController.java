package com.ruoyi.app.mall;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mall.domain.MallOrder;
import com.ruoyi.mall.service.IMallOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Anonymous
@RestController
@RequestMapping("/app/order")
public class MallOrderAppController extends BaseController
{
    @Autowired
    private IMallOrderService mallOrderService;

    @GetMapping("/list")
    public AjaxResult list(@RequestParam Long userId)
    {
        List<MallOrder> list = mallOrderService.selectMallOrderListWithItemsByUserId(userId);
        return AjaxResult.success("查询成功").put("list", list);
    }

    @GetMapping("/detail")
    public AjaxResult detail(@RequestParam Long orderId)
    {
        MallOrder order = mallOrderService.selectMallOrderWithItems(orderId);
        if (order != null) {
            return AjaxResult.success("查询成功").put("order", order);
        } else {
            return AjaxResult.error("订单不存在");
        }
    }

    @PostMapping("/create")
    public AjaxResult create(@RequestBody Map<String, Object> params)
    {
        Long userId = Long.valueOf(params.get("userId").toString());
        List<Long> cartIds = parseLongList(params.get("cartIds"));
        String receiverName = params.get("receiverName").toString();
        String receiverPhone = params.get("receiverPhone").toString();
        String receiverAddress = params.get("receiverAddress").toString();

        MallOrder order = mallOrderService.createOrder(userId, cartIds, receiverName, receiverPhone, receiverAddress);
        if (order != null) {
            return AjaxResult.success("下单成功").put("order", order);
        } else {
            return AjaxResult.error("下单失败，购物车无商品");
        }
    }

    private List<Long> parseLongList(Object raw)
    {
        List<Long> result = new ArrayList<>();
        if (!(raw instanceof List<?> rawList)) {
            return result;
        }
        for (Object item : rawList) {
            if (item != null) {
                result.add(Long.valueOf(item.toString()));
            }
        }
        return result;
    }

    @PostMapping("/buyNow")
    public AjaxResult buyNow(@RequestBody Map<String, Object> params)
    {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());
        String productName = params.get("productName").toString();
        BigDecimal productPrice = new BigDecimal(params.get("productPrice").toString());
        String productImage = params.get("productImage") != null ? params.get("productImage").toString() : "";
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        
        String receiverName = params.get("receiverName").toString();
        String receiverPhone = params.get("receiverPhone").toString();
        String receiverAddress = params.get("receiverAddress").toString();

        MallOrder order = mallOrderService.createOrderDirect(userId, productId, productName, productPrice, productImage, quantity, receiverName, receiverPhone, receiverAddress);
        if (order != null) {
            return AjaxResult.success("下单成功").put("order", order);
        } else {
            return AjaxResult.error("下单失败");
        }
    }

    @PostMapping("/updateStatus")
    public AjaxResult updateStatus(@RequestBody Map<String, Object> params)
    {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        String status = params.get("status").toString();
        String payType = params.get("payType") != null ? params.get("payType").toString() : null;

        int result = mallOrderService.updateMallOrderStatus(orderId, status, payType);
        if (result > 0) {
            return AjaxResult.success("操作成功");
        } else {
            return AjaxResult.error("操作失败");
        }
    }

    @PostMapping("/delete")
    public AjaxResult delete(@RequestBody Map<String, Object> params)
    {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        int result = mallOrderService.deleteMallOrderByOrderId(orderId);
        if (result > 0) {
            return AjaxResult.success("删除成功");
        } else {
            return AjaxResult.error("删除失败");
        }
    }

    @GetMapping("/statusList")
    public AjaxResult statusList()
    {
        return AjaxResult.success("查询成功").put("statusList", List.of(
            Map.of("value", "0", "label", "待付款"),
            Map.of("value", "1", "label", "已付款"),
            Map.of("value", "2", "label", "已发货"),
            Map.of("value", "3", "label", "已完成"),
            Map.of("value", "4", "label", "已取消")
        ));
    }
}
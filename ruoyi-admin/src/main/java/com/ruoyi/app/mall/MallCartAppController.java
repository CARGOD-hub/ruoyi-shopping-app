package com.ruoyi.app.mall;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mall.domain.MallCart;
import com.ruoyi.mall.service.IMallCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车Controller
 * 
 * @author ruoyi
 * @date 2026-07-14
 */
@Anonymous
@RestController
@RequestMapping("/app/cart")
public class MallCartAppController extends BaseController
{
    @Autowired
    private IMallCartService mallCartService;

    /**
     * 查询购物车列表
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam Long userId)
    {
        List<MallCart> list = mallCartService.selectMallCartListByUserId(userId);
        return AjaxResult.success("查询成功").put("list", list);
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody Map<String, Object> params)
    {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer cartNum = params.get("cartNum") != null ? Integer.valueOf(params.get("cartNum").toString()) : 1;
        String sku = params.get("sku") != null ? params.get("sku").toString() : "";

        int result = mallCartService.addToCart(userId, productId, cartNum, sku);
        if (result > 0) {
            return AjaxResult.success("添加成功");
        } else if (result == -1) {
            return AjaxResult.error("商品不存在");
        } else {
            return AjaxResult.error("添加失败");
        }
    }

    /**
     * 修改购物车数量
     */
    @PostMapping("/updateNum")
    public AjaxResult updateNum(@RequestBody Map<String, Object> params)
    {
        Long cartId = Long.valueOf(params.get("cartId").toString());
        Integer cartNum = Integer.valueOf(params.get("cartNum").toString());

        MallCart mallCart = mallCartService.selectMallCartByCartId(cartId);
        if (mallCart == null) {
            return AjaxResult.error("购物车记录不存在");
        }

        mallCart.setCartNum(cartNum);
        int result = mallCartService.updateMallCart(mallCart);
        if (result > 0) {
            return AjaxResult.success("修改成功");
        } else {
            return AjaxResult.error("修改失败");
        }
    }

    /**
     * 删除购物车
     */
    @PostMapping("/delete")
    public AjaxResult delete(@RequestBody Map<String, Object> params)
    {
        Long cartId = Long.valueOf(params.get("cartId").toString());
        int result = mallCartService.deleteMallCartByCartId(cartId);
        if (result > 0) {
            return AjaxResult.success("删除成功");
        } else {
            return AjaxResult.error("删除失败");
        }
    }

    /**
     * 批量删除购物车
     */
    @PostMapping("/deleteBatch")
    public AjaxResult deleteBatch(@RequestBody Map<String, Object> params)
    {
        @SuppressWarnings("unchecked")
        List<Object> rawCartIds = (List<Object>) params.get("cartIds");
        Long[] ids = new Long[0];
        if (rawCartIds != null) {
            ids = rawCartIds.stream()
                .map(id -> Long.valueOf(id.toString()))
                .toArray(Long[]::new);
        }
        int result = mallCartService.deleteMallCartByCartIds(ids);
        if (result > 0) {
            return AjaxResult.success("删除成功");
        } else {
            return AjaxResult.error("删除失败");
        }
    }

    /**
     * 清空购物车
     */
    @PostMapping("/clear")
    public AjaxResult clear(@RequestParam Long userId)
    {
        int result = mallCartService.deleteMallCartByUserId(userId);
        if (result > 0) {
            return AjaxResult.success("清空成功");
        } else {
            return AjaxResult.error("清空失败");
        }
    }

    /**
     * 更新购物车选中状态
     */
    @PostMapping("/updateChecked")
    public AjaxResult updateChecked(@RequestBody Map<String, Object> params)
    {
        Long cartId = Long.valueOf(params.get("cartId").toString());
        String isChecked = params.get("isChecked").toString();

        int result = mallCartService.updateMallCartChecked(cartId, isChecked);
        if (result > 0) {
            return AjaxResult.success("操作成功");
        } else {
            return AjaxResult.error("操作失败");
        }
    }

    /**
     * 全选/取消全选
     */
    @PostMapping("/checkAll")
    public AjaxResult checkAll(@RequestBody Map<String, Object> params)
    {
        Long userId = Long.valueOf(params.get("userId").toString());
        String isChecked = params.get("isChecked").toString();

        int result = mallCartService.updateMallCartCheckedAll(userId, isChecked);
        if (result > 0) {
            return AjaxResult.success("操作成功");
        } else {
            return AjaxResult.error("操作失败");
        }
    }

    /**
     * 获取购物车数量
     */
    @GetMapping("/count")
    public AjaxResult count(@RequestParam Long userId)
    {
        int count = mallCartService.countMallCartByUserId(userId);
        return AjaxResult.success("查询成功").put("count", count);
    }

    /**
     * 获取选中商品列表
     */
    @GetMapping("/checkedList")
    public AjaxResult checkedList(@RequestParam Long userId)
    {
        List<MallCart> list = mallCartService.selectMallCartListByUserId(userId);
        List<MallCart> checkedList = list.stream()
                .filter(cart -> "1".equals(cart.getIsChecked()))
                .toList();

        double totalPrice = 0;
        int totalCount = 0;
        for (MallCart cart : checkedList) {
            totalPrice += cart.getProductPrice().doubleValue() * cart.getCartNum();
            totalCount += cart.getCartNum();
        }

        AjaxResult result = AjaxResult.success("查询成功");
        result.put("list", checkedList);
        result.put("totalPrice", totalPrice);
        result.put("totalCount", totalCount);
        return result;
    }
}
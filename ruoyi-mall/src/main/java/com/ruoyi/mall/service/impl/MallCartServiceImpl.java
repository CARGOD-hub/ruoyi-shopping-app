package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.MallCartMapper;
import com.ruoyi.mall.domain.MallCart;
import com.ruoyi.mall.service.IMallCartService;
import com.ruoyi.product.domain.MallProduct;
import com.ruoyi.product.service.IMallProductService;

/**
 * 购物车Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-07-14
 */
@Service
public class MallCartServiceImpl implements IMallCartService 
{
    @Autowired
    private MallCartMapper mallCartMapper;

    @Autowired
    private IMallProductService mallProductService;

    /**
     * 查询购物车
     * 
     * @param cartId 购物车主键
     * @return 购物车
     */
    @Override
    public MallCart selectMallCartByCartId(Long cartId)
    {
        return mallCartMapper.selectMallCartByCartId(cartId);
    }

    /**
     * 查询购物车列表
     * 
     * @param mallCart 购物车
     * @return 购物车集合
     */
    @Override
    public List<MallCart> selectMallCartList(MallCart mallCart)
    {
        return mallCartMapper.selectMallCartList(mallCart);
    }

    /**
     * 查询用户购物车列表
     * 
     * @param userId 用户ID
     * @return 购物车集合
     */
    @Override
    public List<MallCart> selectMallCartListByUserId(Long userId)
    {
        return mallCartMapper.selectMallCartListByUserId(userId);
    }

    /**
     * 新增购物车
     * 
     * @param mallCart 购物车
     * @return 结果
     */
    @Override
    public int insertMallCart(MallCart mallCart)
    {
        mallCart.setCreateTime(DateUtils.getNowDate());
        mallCart.setDelFlag("0");
        mallCart.setStatus("0");
        mallCart.setIsChecked("1");
        return mallCartMapper.insertMallCart(mallCart);
    }

    /**
     * 修改购物车
     * 
     * @param mallCart 购物车
     * @return 结果
     */
    @Override
    public int updateMallCart(MallCart mallCart)
    {
        mallCart.setUpdateTime(DateUtils.getNowDate());
        return mallCartMapper.updateMallCart(mallCart);
    }

    /**
     * 删除购物车信息
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    @Override
    public int deleteMallCartByCartId(Long cartId)
    {
        return mallCartMapper.deleteMallCartByCartId(cartId);
    }

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的购物车主键集合
     * @return 结果
     */
    @Override
    public int deleteMallCartByCartIds(Long[] cartIds)
    {
        return mallCartMapper.deleteMallCartByCartIds(cartIds);
    }

    /**
     * 清空用户购物车
     * 
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    public int deleteMallCartByUserId(Long userId)
    {
        return mallCartMapper.deleteMallCartByUserId(userId);
    }

    /**
     * 更新购物车选中状态
     * 
     * @param cartId 购物车主键
     * @param isChecked 是否选中
     * @return 结果
     */
    @Override
    public int updateMallCartChecked(Long cartId, String isChecked)
    {
        MallCart mallCart = new MallCart();
        mallCart.setCartId(cartId);
        mallCart.setIsChecked(isChecked);
        return mallCartMapper.updateMallCartChecked(mallCart);
    }

    /**
     * 全选/取消全选购物车
     * 
     * @param userId 用户ID
     * @param isChecked 是否选中
     * @return 结果
     */
    @Override
    public int updateMallCartCheckedAll(Long userId, String isChecked)
    {
        MallCart mallCart = new MallCart();
        mallCart.setUserId(userId);
        mallCart.setIsChecked(isChecked);
        return mallCartMapper.updateMallCartChecked(mallCart);
    }

    /**
     * 统计用户购物车数量
     * 
     * @param userId 用户ID
     * @return 数量
     */
    @Override
    public int countMallCartByUserId(Long userId)
    {
        Integer count = mallCartMapper.countMallCartByUserId(userId);
        return count != null ? count : 0;
    }

    /**
     * 添加商品到购物车
     * 
     * @param userId 用户ID
     * @param productId 商品ID
     * @param cartNum 数量
     * @param sku 规格
     * @return 结果
     */
    @Override
    public int addToCart(Long userId, Long productId, Integer cartNum, String sku)
    {
        MallProduct product = mallProductService.selectMallProductByProductId(productId);
        if (product == null) {
            return -1;
        }

        MallCart existingCart = new MallCart();
        existingCart.setUserId(userId);
        existingCart.setProductId(productId);
        MallCart cart = mallCartMapper.selectMallCartByUserIdAndProductId(existingCart);

        if (cart != null) {
            cart.setCartNum(cart.getCartNum() + cartNum);
            return mallCartMapper.updateMallCart(cart);
        }

        MallCart newCart = new MallCart();
        newCart.setUserId(userId);
        newCart.setProductId(productId);
        newCart.setCartNum(cartNum);
        newCart.setProductPrice(product.getProductPrice());
        newCart.setProductName(product.getProductName());
        newCart.setProductImage(product.getProductImage());
        newCart.setSku(sku != null ? sku : "");
        newCart.setIsChecked("1");
        newCart.setStatus("0");
        newCart.setDelFlag("0");
        newCart.setCreateTime(DateUtils.getNowDate());
        return mallCartMapper.insertMallCart(newCart);
    }
}
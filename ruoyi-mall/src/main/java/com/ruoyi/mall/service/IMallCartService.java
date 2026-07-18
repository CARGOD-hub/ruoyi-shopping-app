package com.ruoyi.mall.service;

import java.util.List;
import com.ruoyi.mall.domain.MallCart;

/**
 * 购物车Service接口
 * 
 * @author ruoyi
 * @date 2026-07-14
 */
public interface IMallCartService 
{
    /**
     * 查询购物车
     * 
     * @param cartId 购物车主键
     * @return 购物车
     */
    public MallCart selectMallCartByCartId(Long cartId);

    /**
     * 查询购物车列表
     * 
     * @param mallCart 购物车
     * @return 购物车集合
     */
    public List<MallCart> selectMallCartList(MallCart mallCart);

    /**
     * 查询用户购物车列表
     * 
     * @param userId 用户ID
     * @return 购物车集合
     */
    public List<MallCart> selectMallCartListByUserId(Long userId);

    /**
     * 新增购物车
     * 
     * @param mallCart 购物车
     * @return 结果
     */
    public int insertMallCart(MallCart mallCart);

    /**
     * 修改购物车
     * 
     * @param mallCart 购物车
     * @return 结果
     */
    public int updateMallCart(MallCart mallCart);

    /**
     * 删除购物车信息
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    public int deleteMallCartByCartId(Long cartId);

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的购物车主键集合
     * @return 结果
     */
    public int deleteMallCartByCartIds(Long[] cartIds);

    /**
     * 清空用户购物车
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteMallCartByUserId(Long userId);

    /**
     * 更新购物车选中状态
     * 
     * @param cartId 购物车主键
     * @param isChecked 是否选中
     * @return 结果
     */
    public int updateMallCartChecked(Long cartId, String isChecked);

    /**
     * 全选/取消全选购物车
     * 
     * @param userId 用户ID
     * @param isChecked 是否选中
     * @return 结果
     */
    public int updateMallCartCheckedAll(Long userId, String isChecked);

    /**
     * 统计用户购物车数量
     * 
     * @param userId 用户ID
     * @return 数量
     */
    public int countMallCartByUserId(Long userId);

    /**
     * 添加商品到购物车
     * 
     * @param userId 用户ID
     * @param productId 商品ID
     * @param cartNum 数量
     * @param sku 规格
     * @return 结果
     */
    public int addToCart(Long userId, Long productId, Integer cartNum, String sku);
}
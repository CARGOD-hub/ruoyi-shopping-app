package com.ruoyi.mall.service;

import java.util.List;
import com.ruoyi.mall.domain.EbStoreProductReply;

/**
 * 商品评价（评论）Service接口
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
public interface IEbStoreProductReplyService 
{
    /**
     * 查询商品评价（评论）
     * 
     * @param id 商品评价（评论）主键
     * @return 商品评价（评论）
     */
    public EbStoreProductReply selectEbStoreProductReplyById(Long id);

    /**
     * 查询商品评价（评论）列表
     * 
     * @param ebStoreProductReply 商品评价（评论）
     * @return 商品评价（评论）集合
     */
    public List<EbStoreProductReply> selectEbStoreProductReplyList(EbStoreProductReply ebStoreProductReply);

    /**
     * 新增商品评价（评论）
     * 
     * @param ebStoreProductReply 商品评价（评论）
     * @return 结果
     */
    public int insertEbStoreProductReply(EbStoreProductReply ebStoreProductReply);

    /**
     * 修改商品评价（评论）
     * 
     * @param ebStoreProductReply 商品评价（评论）
     * @return 结果
     */
    public int updateEbStoreProductReply(EbStoreProductReply ebStoreProductReply);

    /**
     * 批量删除商品评价（评论）
     * 
     * @param ids 需要删除的商品评价（评论）主键集合
     * @return 结果
     */
    public int deleteEbStoreProductReplyByIds(Long[] ids);

    /**
     * 删除商品评价（评论）信息
     * 
     * @param id 商品评价（评论）主键
     * @return 结果
     */
    public int deleteEbStoreProductReplyById(Long id);
}

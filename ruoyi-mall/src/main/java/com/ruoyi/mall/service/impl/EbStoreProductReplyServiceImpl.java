package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.EbStoreProductReplyMapper;
import com.ruoyi.mall.domain.EbStoreProductReply;
import com.ruoyi.mall.service.IEbStoreProductReplyService;

/**
 * 商品评价（评论）Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
@Service
public class EbStoreProductReplyServiceImpl implements IEbStoreProductReplyService 
{
    @Autowired
    private EbStoreProductReplyMapper ebStoreProductReplyMapper;

    /**
     * 查询商品评价（评论）
     * 
     * @param id 商品评价（评论）主键
     * @return 商品评价（评论）
     */
    @Override
    public EbStoreProductReply selectEbStoreProductReplyById(Long id)
    {
        return ebStoreProductReplyMapper.selectEbStoreProductReplyById(id);
    }

    /**
     * 查询商品评价（评论）列表
     * 
     * @param ebStoreProductReply 商品评价（评论）
     * @return 商品评价（评论）
     */
    @Override
    public List<EbStoreProductReply> selectEbStoreProductReplyList(EbStoreProductReply ebStoreProductReply)
    {
        return ebStoreProductReplyMapper.selectEbStoreProductReplyList(ebStoreProductReply);
    }

    /**
     * 新增商品评价（评论）
     * 
     * @param ebStoreProductReply 商品评价（评论）
     * @return 结果
     */
    @Override
    public int insertEbStoreProductReply(EbStoreProductReply ebStoreProductReply)
    {
        ebStoreProductReply.setCreateTime(DateUtils.getNowDate());
        return ebStoreProductReplyMapper.insertEbStoreProductReply(ebStoreProductReply);
    }

    /**
     * 修改商品评价（评论）
     * 
     * @param ebStoreProductReply 商品评价（评论）
     * @return 结果
     */
    @Override
    public int updateEbStoreProductReply(EbStoreProductReply ebStoreProductReply)
    {
        ebStoreProductReply.setUpdateTime(DateUtils.getNowDate());
        return ebStoreProductReplyMapper.updateEbStoreProductReply(ebStoreProductReply);
    }

    /**
     * 批量删除商品评价（评论）
     * 
     * @param ids 需要删除的商品评价（评论）主键
     * @return 结果
     */
    @Override
    public int deleteEbStoreProductReplyByIds(Long[] ids)
    {
        return ebStoreProductReplyMapper.deleteEbStoreProductReplyByIds(ids);
    }

    /**
     * 删除商品评价（评论）信息
     * 
     * @param id 商品评价（评论）主键
     * @return 结果
     */
    @Override
    public int deleteEbStoreProductReplyById(Long id)
    {
        return ebStoreProductReplyMapper.deleteEbStoreProductReplyById(id);
    }
}

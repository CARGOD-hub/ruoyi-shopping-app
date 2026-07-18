package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.MallBannerMapper;
import com.ruoyi.mall.domain.MallBanner;
import com.ruoyi.mall.service.IMallBannerService;

/**
 * 轮播图Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
@Service
public class MallBannerServiceImpl implements IMallBannerService 
{
    @Autowired
    private MallBannerMapper mallBannerMapper;

    /**
     * 查询轮播图
     * 
     * @param bannerId 轮播图主键
     * @return 轮播图
     */
    @Override
    public MallBanner selectMallBannerByBannerId(Long bannerId)
    {
        return mallBannerMapper.selectMallBannerByBannerId(bannerId);
    }

    /**
     * 查询轮播图列表
     * 
     * @param mallBanner 轮播图
     * @return 轮播图
     */
    @Override
    public List<MallBanner> selectMallBannerList(MallBanner mallBanner)
    {
        return mallBannerMapper.selectMallBannerList(mallBanner);
    }

    /**
     * 新增轮播图
     * 
     * @param mallBanner 轮播图
     * @return 结果
     */
    @Override
    public int insertMallBanner(MallBanner mallBanner)
    {
        mallBanner.setCreateTime(DateUtils.getNowDate());
        return mallBannerMapper.insertMallBanner(mallBanner);
    }

    /**
     * 修改轮播图
     * 
     * @param mallBanner 轮播图
     * @return 结果
     */
    @Override
    public int updateMallBanner(MallBanner mallBanner)
    {
        mallBanner.setUpdateTime(DateUtils.getNowDate());
        return mallBannerMapper.updateMallBanner(mallBanner);
    }

    /**
     * 批量删除轮播图
     * 
     * @param bannerIds 需要删除的轮播图主键
     * @return 结果
     */
    @Override
    public int deleteMallBannerByBannerIds(Long[] bannerIds)
    {
        return mallBannerMapper.deleteMallBannerByBannerIds(bannerIds);
    }

    /**
     * 删除轮播图信息
     * 
     * @param bannerId 轮播图主键
     * @return 结果
     */
    @Override
    public int deleteMallBannerByBannerId(Long bannerId)
    {
        return mallBannerMapper.deleteMallBannerByBannerId(bannerId);
    }
}

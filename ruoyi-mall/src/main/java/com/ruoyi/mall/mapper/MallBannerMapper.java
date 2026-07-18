package com.ruoyi.mall.mapper;

import java.util.List;
import com.ruoyi.mall.domain.MallBanner;

/**
 * 轮播图Mapper接口
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
public interface MallBannerMapper 
{
    /**
     * 查询轮播图
     * 
     * @param bannerId 轮播图主键
     * @return 轮播图
     */
    public MallBanner selectMallBannerByBannerId(Long bannerId);

    /**
     * 查询轮播图列表
     * 
     * @param mallBanner 轮播图
     * @return 轮播图集合
     */
    public List<MallBanner> selectMallBannerList(MallBanner mallBanner);

    /**
     * 新增轮播图
     * 
     * @param mallBanner 轮播图
     * @return 结果
     */
    public int insertMallBanner(MallBanner mallBanner);

    /**
     * 修改轮播图
     * 
     * @param mallBanner 轮播图
     * @return 结果
     */
    public int updateMallBanner(MallBanner mallBanner);

    /**
     * 删除轮播图
     * 
     * @param bannerId 轮播图主键
     * @return 结果
     */
    public int deleteMallBannerByBannerId(Long bannerId);

    /**
     * 批量删除轮播图
     * 
     * @param bannerIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMallBannerByBannerIds(Long[] bannerIds);
}

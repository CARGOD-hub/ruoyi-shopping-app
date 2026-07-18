package com.ruoyi.news.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.news.mapper.MallNewsMapper;
import com.ruoyi.news.domain.MallNews;
import com.ruoyi.news.service.IMallNewsService;

/**
 * 新闻Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
@Service
public class MallNewsServiceImpl implements IMallNewsService 
{
    @Autowired
    private MallNewsMapper mallNewsMapper;

    /**
     * 查询新闻
     * 
     * @param newsId 新闻主键
     * @return 新闻
     */
    @Override
    public MallNews selectMallNewsByNewsId(Long newsId)
    {
        return mallNewsMapper.selectMallNewsByNewsId(newsId);
    }

    /**
     * 查询新闻列表
     * 
     * @param mallNews 新闻
     * @return 新闻
     */
    @Override
    public List<MallNews> selectMallNewsList(MallNews mallNews)
    {
        return mallNewsMapper.selectMallNewsList(mallNews);
    }

    /**
     * 新增新闻
     * 
     * @param mallNews 新闻
     * @return 结果
     */
    @Override
    public int insertMallNews(MallNews mallNews)
    {
        mallNews.setCreateTime(DateUtils.getNowDate());
        return mallNewsMapper.insertMallNews(mallNews);
    }

    /**
     * 修改新闻
     * 
     * @param mallNews 新闻
     * @return 结果
     */
    @Override
    public int updateMallNews(MallNews mallNews)
    {
        mallNews.setUpdateTime(DateUtils.getNowDate());
        return mallNewsMapper.updateMallNews(mallNews);
    }

    /**
     * 批量删除新闻
     * 
     * @param newsIds 需要删除的新闻主键
     * @return 结果
     */
    @Override
    public int deleteMallNewsByNewsIds(Long[] newsIds)
    {
        return mallNewsMapper.deleteMallNewsByNewsIds(newsIds);
    }

    /**
     * 删除新闻信息
     * 
     * @param newsId 新闻主键
     * @return 结果
     */
    @Override
    public int deleteMallNewsByNewsId(Long newsId)
    {
        return mallNewsMapper.deleteMallNewsByNewsId(newsId);
    }
}

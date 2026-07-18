package com.ruoyi.news.service;

import java.util.List;
import com.ruoyi.news.domain.MallNews;

/**
 * 新闻Service接口
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
public interface IMallNewsService 
{
    /**
     * 查询新闻
     * 
     * @param newsId 新闻主键
     * @return 新闻
     */
    public MallNews selectMallNewsByNewsId(Long newsId);

    /**
     * 查询新闻列表
     * 
     * @param mallNews 新闻
     * @return 新闻集合
     */
    public List<MallNews> selectMallNewsList(MallNews mallNews);

    /**
     * 新增新闻
     * 
     * @param mallNews 新闻
     * @return 结果
     */
    public int insertMallNews(MallNews mallNews);

    /**
     * 修改新闻
     * 
     * @param mallNews 新闻
     * @return 结果
     */
    public int updateMallNews(MallNews mallNews);

    /**
     * 批量删除新闻
     * 
     * @param newsIds 需要删除的新闻主键集合
     * @return 结果
     */
    public int deleteMallNewsByNewsIds(Long[] newsIds);

    /**
     * 删除新闻信息
     * 
     * @param newsId 新闻主键
     * @return 结果
     */
    public int deleteMallNewsByNewsId(Long newsId);
}

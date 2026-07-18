package com.ruoyi.web.controller.news;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.news.domain.MallNews;
import com.ruoyi.news.service.IMallNewsService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 新闻Controller
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
@RestController
@RequestMapping("/mall_news/news")
public class MallNewsController extends BaseController
{
    @Autowired
    private IMallNewsService mallNewsService;

    /**
     * 查询新闻列表
     */
    @PreAuthorize("@ss.hasPermi('mall_news:news:list')")
    @GetMapping("/list")
    public TableDataInfo list(MallNews mallNews)
    {
        startPage();
        List<MallNews> list = mallNewsService.selectMallNewsList(mallNews);
        return getDataTable(list);
    }

    /**
     * 导出新闻列表
     */
    @PreAuthorize("@ss.hasPermi('mall_news:news:export')")
    @Log(title = "新闻", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MallNews mallNews)
    {
        List<MallNews> list = mallNewsService.selectMallNewsList(mallNews);
        ExcelUtil<MallNews> util = new ExcelUtil<MallNews>(MallNews.class);
        util.exportExcel(response, list, "新闻数据");
    }

    /**
     * 获取新闻详细信息
     */
    @PreAuthorize("@ss.hasPermi('mall_news:news:query')")
    @GetMapping(value = "/{newsId}")
    public AjaxResult getInfo(@PathVariable("newsId") Long newsId)
    {
        return success(mallNewsService.selectMallNewsByNewsId(newsId));
    }

    /**
     * 新增新闻
     */
    @PreAuthorize("@ss.hasPermi('mall_news:news:add')")
    @Log(title = "新闻", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MallNews mallNews)
    {
        return toAjax(mallNewsService.insertMallNews(mallNews));
    }

    /**
     * 修改新闻
     */
    @PreAuthorize("@ss.hasPermi('mall_news:news:edit')")
    @Log(title = "新闻", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MallNews mallNews)
    {
        return toAjax(mallNewsService.updateMallNews(mallNews));
    }

    /**
     * 删除新闻
     */
    @PreAuthorize("@ss.hasPermi('mall_news:news:remove')")
    @Log(title = "新闻", businessType = BusinessType.DELETE)
	@DeleteMapping("/{newsIds}")
    public AjaxResult remove(@PathVariable Long[] newsIds)
    {
        return toAjax(mallNewsService.deleteMallNewsByNewsIds(newsIds));
    }
}

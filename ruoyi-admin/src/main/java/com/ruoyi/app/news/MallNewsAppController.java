package com.ruoyi.app.news;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.news.domain.MallNews;
import com.ruoyi.news.service.IMallNewsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 新闻Controller
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
@Anonymous
@RestController
@RequestMapping("/app/mall_news/news")
public class MallNewsAppController extends BaseController
{
    @Autowired
    private IMallNewsService mallNewsService;

    /**
     * 查询新闻列表
     */

    @GetMapping("/list")
    public TableDataInfo list(MallNews mallNews)
    {
        startPage();
        List<MallNews> list = mallNewsService.selectMallNewsList(mallNews);
        return getDataTable(list);
    }


}

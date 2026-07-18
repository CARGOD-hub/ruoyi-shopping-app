package com.ruoyi.app.mall;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.mall.domain.MallBanner;
import com.ruoyi.mall.service.IMallBannerService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图Controller
 * 
 * @author ruoyi
 * @date 2026-07-07
 */
@Anonymous
@RestController
@RequestMapping("/app/mall/banner")
public class MallBannerAppController extends BaseController
{
    @Autowired
    private IMallBannerService mallBannerService;

    /**
     * 查询轮播图列表
     */

    @GetMapping("/list")
    public TableDataInfo list(MallBanner mallBanner)
    {
        startPage();
        List<MallBanner> list = mallBannerService.selectMallBannerList(mallBanner);
        return getDataTable(list);
    }


}

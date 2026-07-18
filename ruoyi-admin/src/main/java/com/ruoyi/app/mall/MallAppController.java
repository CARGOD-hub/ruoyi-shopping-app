package com.ruoyi.app.mall;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.mall.domain.MallCategory;
import com.ruoyi.mall.service.IMallCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类Controller
 * 
 * @author ruoyi
 * @date 2026-07-06
 */
@Anonymous
@RestController
@RequestMapping("/app/ruoyi-mall/category")
public class MallAppController extends BaseController {
    @Autowired
    private IMallCategoryService mallCategoryService;

    /**
     * 查询商品分类列表
     */

    @GetMapping("/list")
    public TableDataInfo list(MallCategory mallCategory) {
        startPage();
        List<MallCategory> list = mallCategoryService.selectMallCategoryList(mallCategory);
        return getDataTable(list);
    }

}
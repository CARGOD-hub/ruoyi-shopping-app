package com.ruoyi.web.controller.mall;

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
import com.ruoyi.mall.domain.EbStoreProductReply;
import com.ruoyi.mall.service.IEbStoreProductReplyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 商品评价（评论）Controller
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
@RestController
@RequestMapping("/ruoyi-mall/reply")
public class EbStoreProductReplyController extends BaseController
{
    @Autowired
    private IEbStoreProductReplyService ebStoreProductReplyService;

    /**
     * 查询商品评价（评论）列表
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:reply:list')")
    @GetMapping("/list")
    public TableDataInfo list(EbStoreProductReply ebStoreProductReply)
    {
        startPage();
        List<EbStoreProductReply> list = ebStoreProductReplyService.selectEbStoreProductReplyList(ebStoreProductReply);
        return getDataTable(list);
    }

    /**
     * 导出商品评价（评论）列表
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:reply:export')")
    @Log(title = "商品评价（评论）", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EbStoreProductReply ebStoreProductReply)
    {
        List<EbStoreProductReply> list = ebStoreProductReplyService.selectEbStoreProductReplyList(ebStoreProductReply);
        ExcelUtil<EbStoreProductReply> util = new ExcelUtil<EbStoreProductReply>(EbStoreProductReply.class);
        util.exportExcel(response, list, "商品评价（评论）数据");
    }

    /**
     * 获取商品评价（评论）详细信息
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:reply:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(ebStoreProductReplyService.selectEbStoreProductReplyById(id));
    }

    /**
     * 新增商品评价（评论）
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:reply:add')")
    @Log(title = "商品评价（评论）", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EbStoreProductReply ebStoreProductReply)
    {
        if (ebStoreProductReply.getProductId() == null) {
            return error("商品ID不能为空");
        }
        if (ebStoreProductReply.getUserId() == null) {
            return error("用户ID不能为空");
        }
        return toAjax(ebStoreProductReplyService.insertEbStoreProductReply(ebStoreProductReply));
    }

    /**
     * 修改商品评价（评论）
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:reply:edit')")
    @Log(title = "商品评价（评论）", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EbStoreProductReply ebStoreProductReply)
    {
        return toAjax(ebStoreProductReplyService.updateEbStoreProductReply(ebStoreProductReply));
    }

    /**
     * 删除商品评价（评论）
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:reply:remove')")
    @Log(title = "商品评价（评论）", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(ebStoreProductReplyService.deleteEbStoreProductReplyByIds(ids));
    }
}

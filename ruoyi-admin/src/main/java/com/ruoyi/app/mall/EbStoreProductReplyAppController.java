package com.ruoyi.app.mall;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.mall.domain.EbStoreProductReply;
import com.ruoyi.mall.service.IEbStoreProductReplyService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品评价（评论）Controller
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
@Anonymous
@RestController
@RequestMapping("/app/mall")
public class EbStoreProductReplyAppController extends BaseController {
    @Autowired
    private IEbStoreProductReplyService ebStoreProductReplyService;

    /**
     * 查询商品评价（评论）列表
     */
    @GetMapping("/reply/list")
    public TableDataInfo list(@RequestParam(value = "productId", required = false) Long productId,
                              @RequestParam(value = "userId", required = false) Long userId) {
        EbStoreProductReply query = new EbStoreProductReply();
        query.setProductId(productId);
        query.setUserId(userId);
        startPage();
        List<EbStoreProductReply> list = ebStoreProductReplyService.selectEbStoreProductReplyList(query);
        return getDataTable(list);
    }

    /**
     * 导出商品评价（评论）列表
     */
    @Log(title = "商品评价（评论）", businessType = BusinessType.EXPORT)
    @PostMapping("/reply/export")
    public void export(HttpServletResponse response, EbStoreProductReply ebStoreProductReply) {
        List<EbStoreProductReply> list = ebStoreProductReplyService.selectEbStoreProductReplyList(ebStoreProductReply);
        ExcelUtil<EbStoreProductReply> util = new ExcelUtil<EbStoreProductReply>(EbStoreProductReply.class);
        util.exportExcel(response, list, "商品评价（评论）数据");
    }

    /**
     * 获取商品评价（评论）详细信息
     */
    @GetMapping(value = "/reply/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(ebStoreProductReplyService.selectEbStoreProductReplyById(id));
    }

    /**
     * 新增商品评价（评论）
     */
    @Log(title = "商品评价（评论）", businessType = BusinessType.INSERT)
    @PostMapping("/reply")
    public AjaxResult add(@RequestBody EbStoreProductReply ebStoreProductReply) {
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
    @Log(title = "商品评价（评论）", businessType = BusinessType.UPDATE)
    @PutMapping("/reply")
    public AjaxResult edit(@RequestBody EbStoreProductReply ebStoreProductReply) {
        return toAjax(ebStoreProductReplyService.updateEbStoreProductReply(ebStoreProductReply));
    }

    /**
     * 删除商品评价（评论）
     */
    @Log(title = "商品评价（评论）", businessType = BusinessType.DELETE)
    @DeleteMapping("/reply/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ebStoreProductReplyService.deleteEbStoreProductReplyByIds(ids));
    }

}
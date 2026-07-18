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
import com.ruoyi.mall.domain.EbUserAddress;
import com.ruoyi.mall.service.IEbUserAddressService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户地址Controller
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
@RestController
@RequestMapping("/ruoyi-mall/address")
public class EbUserAddressController extends BaseController
{
    @Autowired
    private IEbUserAddressService ebUserAddressService;

    /**
     * 查询用户地址列表
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:address:list')")
    @GetMapping("/list")
    public TableDataInfo list(EbUserAddress ebUserAddress)
    {
        startPage();
        List<EbUserAddress> list = ebUserAddressService.selectEbUserAddressList(ebUserAddress);
        return getDataTable(list);
    }

    /**
     * 导出用户地址列表
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:address:export')")
    @Log(title = "用户地址", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EbUserAddress ebUserAddress)
    {
        List<EbUserAddress> list = ebUserAddressService.selectEbUserAddressList(ebUserAddress);
        ExcelUtil<EbUserAddress> util = new ExcelUtil<EbUserAddress>(EbUserAddress.class);
        util.exportExcel(response, list, "用户地址数据");
    }

    /**
     * 获取用户地址详细信息
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:address:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Integer id)
    {
        return success(ebUserAddressService.selectEbUserAddressById(id));
    }

    /**
     * 新增用户地址
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:address:add')")
    @Log(title = "用户地址", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EbUserAddress ebUserAddress)
    {
        return toAjax(ebUserAddressService.insertEbUserAddress(ebUserAddress));
    }

    /**
     * 修改用户地址
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:address:edit')")
    @Log(title = "用户地址", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EbUserAddress ebUserAddress)
    {
        return toAjax(ebUserAddressService.updateEbUserAddress(ebUserAddress));
    }

    /**
     * 删除用户地址
     */
    @PreAuthorize("@ss.hasPermi('ruoyi-mall:address:remove')")
    @Log(title = "用户地址", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Integer[] ids)
    {
        return toAjax(ebUserAddressService.deleteEbUserAddressByIds(ids));
    }
}

package com.ruoyi.app.mall;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.mall.domain.EbUserAddress;
import com.ruoyi.mall.service.IEbUserAddressService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * App 用户地址（基于 token 绑定当前登录用户）
 */
@RestController
@RequestMapping("/app/ruoyi-mall/address")
public class EbUserAddressAppController extends BaseController {
    @Autowired
    private IEbUserAddressService ebUserAddressService;

    /**
     * 查询当前登录用户的地址列表
     */
    @GetMapping("/list")
    public TableDataInfo list(EbUserAddress ebUserAddress, @RequestParam(required = false) Long userId) {
        if (userId != null) {
            ebUserAddress.setUid(userId);
        } else {
            ebUserAddress.setUid(SecurityUtils.getUserId());
        }
        startPage();
        List<EbUserAddress> list = ebUserAddressService.selectEbUserAddressList(ebUserAddress);
        return getDataTable(list);
    }

    /**
     * 获取用户地址详细信息（仅本人）
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Integer id) {
        EbUserAddress address = requireOwnedAddress(id);
        return success(address);
    }

    /**
     * 新增用户地址（自动绑定当前用户 uid）
     */
    @Log(title = "用户地址", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EbUserAddress ebUserAddress) {
        ebUserAddress.setUid(SecurityUtils.getUserId());
        return toAjax(ebUserAddressService.insertEbUserAddress(ebUserAddress));
    }

    /**
     * 修改用户地址（仅本人）
     */
    @Log(title = "用户地址", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EbUserAddress ebUserAddress) {
        if (ebUserAddress.getId() == null) {
            throw new ServiceException("地址ID不能为空");
        }
        requireOwnedAddress(ebUserAddress.getId());
        ebUserAddress.setUid(SecurityUtils.getUserId());
        return toAjax(ebUserAddressService.updateEbUserAddress(ebUserAddress));
    }

    @Log(title = "用户地址", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Integer[] ids) {
        Long userId = SecurityUtils.getUserId();
        for (Integer id : ids) {
            EbUserAddress address = ebUserAddressService.selectEbUserAddressById(id);
            if (address == null || !userId.equals(address.getUid())) {
                throw new ServiceException("无权删除该地址");
            }
        }
        return toAjax(ebUserAddressService.deleteEbUserAddressByIds(ids));
    }

    /**
     * 管理端导出（保留，需后台权限）
     */
    @Log(title = "用户地址", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EbUserAddress ebUserAddress) {
        ebUserAddress.setUid(SecurityUtils.getUserId());
        List<EbUserAddress> list = ebUserAddressService.selectEbUserAddressList(ebUserAddress);
        ExcelUtil<EbUserAddress> util = new ExcelUtil<EbUserAddress>(EbUserAddress.class);
        util.exportExcel(response, list, "用户地址数据");
    }

    private EbUserAddress requireOwnedAddress(Integer id) {
        EbUserAddress address = ebUserAddressService.selectEbUserAddressById(id);
        if (address == null) {
            throw new ServiceException("地址不存在");
        }
        if (!SecurityUtils.getUserId().equals(address.getUid())) {
            throw new ServiceException("无权访问该地址");
        }
        return address;
    }
}

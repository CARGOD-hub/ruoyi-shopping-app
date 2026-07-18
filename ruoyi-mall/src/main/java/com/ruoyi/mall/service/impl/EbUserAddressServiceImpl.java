package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.EbUserAddressMapper;
import com.ruoyi.mall.domain.EbUserAddress;
import com.ruoyi.mall.service.IEbUserAddressService;

/**
 * 用户地址Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
@Service
public class EbUserAddressServiceImpl implements IEbUserAddressService 
{
    @Autowired
    private EbUserAddressMapper ebUserAddressMapper;

    /**
     * 查询用户地址
     * 
     * @param id 用户地址主键
     * @return 用户地址
     */
    @Override
    public EbUserAddress selectEbUserAddressById(Integer id)
    {
        return ebUserAddressMapper.selectEbUserAddressById(id);
    }

    /**
     * 查询用户地址列表
     * 
     * @param ebUserAddress 用户地址
     * @return 用户地址
     */
    @Override
    public List<EbUserAddress> selectEbUserAddressList(EbUserAddress ebUserAddress)
    {
        return ebUserAddressMapper.selectEbUserAddressList(ebUserAddress);
    }

    /**
     * 新增用户地址
     * 
     * @param ebUserAddress 用户地址
     * @return 结果
     */
    @Override
    public int insertEbUserAddress(EbUserAddress ebUserAddress)
    {
        ebUserAddress.setCreateTime(DateUtils.getNowDate());
        return ebUserAddressMapper.insertEbUserAddress(ebUserAddress);
    }

    /**
     * 修改用户地址
     * 
     * @param ebUserAddress 用户地址
     * @return 结果
     */
    @Override
    public int updateEbUserAddress(EbUserAddress ebUserAddress)
    {
        ebUserAddress.setUpdateTime(DateUtils.getNowDate());
        return ebUserAddressMapper.updateEbUserAddress(ebUserAddress);
    }

    /**
     * 批量删除用户地址
     * 
     * @param ids 需要删除的用户地址主键
     * @return 结果
     */
    @Override
    public int deleteEbUserAddressByIds(Integer[] ids)
    {
        return ebUserAddressMapper.deleteEbUserAddressByIds(ids);
    }

    /**
     * 删除用户地址信息
     * 
     * @param id 用户地址主键
     * @return 结果
     */
    @Override
    public int deleteEbUserAddressById(Integer id)
    {
        return ebUserAddressMapper.deleteEbUserAddressById(id);
    }
}

package com.ruoyi.mall.service;

import java.util.List;
import com.ruoyi.mall.domain.EbUserAddress;

/**
 * 用户地址Service接口
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
public interface IEbUserAddressService 
{
    /**
     * 查询用户地址
     * 
     * @param id 用户地址主键
     * @return 用户地址
     */
    public EbUserAddress selectEbUserAddressById(Integer id);

    /**
     * 查询用户地址列表
     * 
     * @param ebUserAddress 用户地址
     * @return 用户地址集合
     */
    public List<EbUserAddress> selectEbUserAddressList(EbUserAddress ebUserAddress);

    /**
     * 新增用户地址
     * 
     * @param ebUserAddress 用户地址
     * @return 结果
     */
    public int insertEbUserAddress(EbUserAddress ebUserAddress);

    /**
     * 修改用户地址
     * 
     * @param ebUserAddress 用户地址
     * @return 结果
     */
    public int updateEbUserAddress(EbUserAddress ebUserAddress);

    /**
     * 批量删除用户地址
     * 
     * @param ids 需要删除的用户地址主键集合
     * @return 结果
     */
    public int deleteEbUserAddressByIds(Integer[] ids);

    /**
     * 删除用户地址信息
     * 
     * @param id 用户地址主键
     * @return 结果
     */
    public int deleteEbUserAddressById(Integer id);
}

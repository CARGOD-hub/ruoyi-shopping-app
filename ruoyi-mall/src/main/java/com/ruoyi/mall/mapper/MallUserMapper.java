package com.ruoyi.mall.mapper;

import com.ruoyi.mall.domain.MallUser;

/**
 * App会员用户Mapper接口
 */
public interface MallUserMapper
{
    MallUser selectMallUserByUserId(Long userId);

    MallUser selectMallUserByPhone(String phone);

    int insertMallUser(MallUser mallUser);
}

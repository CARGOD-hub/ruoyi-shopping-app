package com.ruoyi.mall.service;

import com.ruoyi.mall.domain.MallUser;

/**
 * App会员用户Service接口
 */
public interface IMallUserService
{
    MallUser selectMallUserByUserId(Long userId);

    MallUser selectMallUserByPhone(String phone);

    int insertMallUser(MallUser mallUser);
}

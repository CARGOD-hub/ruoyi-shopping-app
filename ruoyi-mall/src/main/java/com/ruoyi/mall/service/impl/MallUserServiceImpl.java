package com.ruoyi.mall.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.domain.MallUser;
import com.ruoyi.mall.mapper.MallUserMapper;
import com.ruoyi.mall.service.IMallUserService;

@Service
public class MallUserServiceImpl implements IMallUserService
{
    @Autowired
    private MallUserMapper mallUserMapper;

    @Override
    public MallUser selectMallUserByUserId(Long userId)
    {
        return mallUserMapper.selectMallUserByUserId(userId);
    }

    @Override
    public MallUser selectMallUserByPhone(String phone)
    {
        return mallUserMapper.selectMallUserByPhone(phone);
    }

    @Override
    public int insertMallUser(MallUser mallUser)
    {
        return mallUserMapper.insertMallUser(mallUser);
    }
}

package com.ruoyi.common.core.domain.model;

/**
 * App 会员登录（手机号+验证码）
 */
public class AppLoginBody
{
    private String phone;
    private String code;

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
    }
}

package com.ruoyi.common.core.domain.model;

/**
 * App 发送短信验证码
 */
public class AppSendSmsBody
{
    /** register / login */
    private String type;
    private String phone;

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }
}

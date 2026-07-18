package com.ruoyi.common.core.domain.model;

/**
 * App发送验证码对象
 */
public class AppSmsBody
{
    private String phone;

    /** register / login */
    private String smsType;

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getSmsType()
    {
        return smsType;
    }

    public void setSmsType(String smsType)
    {
        this.smsType = smsType;
    }
}

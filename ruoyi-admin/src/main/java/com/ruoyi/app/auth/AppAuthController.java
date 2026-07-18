package com.ruoyi.app.auth;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.AppLoginBody;
import com.ruoyi.common.core.domain.model.AppRegisterBody;
import com.ruoyi.common.core.domain.model.AppSendSmsBody;
import com.ruoyi.framework.web.service.AppAuthService;

/**
 * App 会员注册登录
 */
@RestController
@RequestMapping("/app/auth")
public class AppAuthController
{
    @Autowired
    private AppAuthService appAuthService;

    @Anonymous
    @PostMapping("/sendCode")
    public AjaxResult sendCode(@RequestBody AppSendSmsBody body)
    {
        Map<String, Object> data = appAuthService.sendSmsCode(body);
        return AjaxResult.success("验证码发送成功", data);
    }

    @Anonymous
    @PostMapping("/register")
    public AjaxResult register(@RequestBody AppRegisterBody body)
    {
        Map<String, Object> data = appAuthService.register(body);
        return AjaxResult.success("注册成功", data);
    }

    @Anonymous
    @PostMapping("/login")
    public AjaxResult login(@RequestBody AppLoginBody body)
    {
        Map<String, Object> data = appAuthService.login(body);
        AjaxResult ajax = AjaxResult.success("登录成功");
        ajax.putAll(data);
        return ajax;
    }

    @Anonymous
    @GetMapping("/checkPhone")
    public AjaxResult checkPhone(@RequestParam("phone") String phone)
    {
        boolean registered = appAuthService.checkPhoneRegistered(phone);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("registered", registered);
        return ajax;
    }

    /**
     * 获取当前登录用户详情（需携带 token）
     */
    @GetMapping("/getInfo")
    public AjaxResult getInfo()
    {
        Map<String, Object> data = appAuthService.getUserInfo();
        return AjaxResult.success(data);
    }
}

package com.ruoyi.framework.web.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.AppLoginBody;
import com.ruoyi.common.core.domain.model.AppRegisterBody;
import com.ruoyi.common.core.domain.model.AppSendSmsBody;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.system.service.ISysUserService;

/**
 * App 会员认证
 */
@Service
public class AppAuthService
{
    private static final String DEMO_SMS_CODE = "123456";
    private static final int SMS_EXPIRE_MINUTES = 5;
    /** App 会员默认角色：普通角色 */
    private static final Long APP_MEMBER_ROLE_ID = 2L;
    private static final Long APP_MEMBER_DEPT_ID = 105L;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysLoginService loginService;

    public Map<String, Object> sendSmsCode(AppSendSmsBody body)
    {
        String phone = normalizePhone(body.getPhone());
        validatePhone(phone);
        String type = StringUtils.isEmpty(body.getType()) ? "login" : body.getType();
        SysUser existUser = userService.selectUserByUserName(phone);
        if ("register".equals(type))
        {
            if (existUser != null)
            {
                throw new ServiceException("该手机号已注册");
            }
        }
        else if ("login".equals(type))
        {
            if (existUser == null)
            {
                throw new ServiceException("账号不存在，请先注册");
            }
        }
        String code = DEMO_SMS_CODE;
        redisCache.setCacheObject(getSmsCacheKey(phone), code, SMS_EXPIRE_MINUTES, TimeUnit.MINUTES);
        Map<String, Object> data = new HashMap<>();
        data.put("phone", phone);
        data.put("expireMinutes", SMS_EXPIRE_MINUTES);
        data.put("demoCode", code);
        return data;
    }

    public Map<String, Object> register(AppRegisterBody body)
    {
        String phone = normalizePhone(body.getPhone());
        validatePhone(phone);
        validateSmsCode(phone, body.getCode());
        if (StringUtils.isEmpty(body.getNickname()) || body.getNickname().trim().length() < 2
                || body.getNickname().trim().length() > 12)
        {
            throw new ServiceException("昵称需为2-12个字符");
        }
        if (StringUtils.isEmpty(body.getPassword()) || body.getPassword().length() < 6
                || body.getPassword().length() > 20)
        {
            throw new ServiceException("密码需为6-20位");
        }
        SysUser check = new SysUser();
        check.setPhonenumber(phone);
        if (!userService.checkPhoneUnique(check))
        {
            throw new ServiceException("该手机号已注册");
        }
        if (userService.selectUserByUserName(phone) != null)
        {
            throw new ServiceException("该手机号已注册");
        }
        SysUser user = new SysUser();
        user.setUserName(phone);
        user.setNickName(body.getNickname().trim());
        user.setPhonenumber(phone);
        user.setPassword(SecurityUtils.encryptPassword(body.getPassword()));
        user.setDeptId(APP_MEMBER_DEPT_ID);
        user.setRoleIds(new Long[] { APP_MEMBER_ROLE_ID });
        user.setStatus("0");
        user.setCreateBy("app");
        userService.insertUser(user);
        redisCache.deleteObject(getSmsCacheKey(phone));
        Map<String, Object> data = new HashMap<>();
        data.put("phone", phone);
        data.put("nickname", user.getNickName());
        return data;
    }

    public Map<String, Object> login(AppLoginBody body)
    {
        String phone = normalizePhone(body.getPhone());
        validatePhone(phone);
        validateSmsCode(phone, body.getCode());
        SysUser user = userService.selectUserByUserName(phone);
        if (user == null)
        {
            throw new ServiceException("账号不存在，请先注册");
        }
        LoginUser loginUser = (LoginUser) userDetailsService.createLoginUser(user);
        loginService.recordLoginInfo(loginUser.getUserId());
        String token = tokenService.createToken(loginUser);
        redisCache.deleteObject(getSmsCacheKey(phone));
        Map<String, Object> data = new HashMap<>();
        data.put(Constants.TOKEN, token);
        data.put("userId", user.getUserId());
        data.put("nickname", user.getNickName());
        data.put("phone", user.getPhonenumber());
        data.put("avatar", user.getAvatar());
        return data;
    }

    public boolean checkPhoneRegistered(String phone)
    {
        phone = normalizePhone(phone);
        if (StringUtils.isEmpty(phone))
        {
            return false;
        }
        return userService.selectUserByUserName(phone) != null;
    }

    /**
     * 根据当前登录 token 获取 App 会员详情
     */
    public Map<String, Object> getUserInfo()
    {
        SysUser user = SecurityUtils.getLoginUser().getUser();
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("nickname", user.getNickName());
        data.put("phone", user.getPhonenumber());
        data.put("avatar", user.getAvatar());
        data.put("userName", user.getUserName());
        data.put("email", user.getEmail());
        data.put("sex", user.getSex());
        data.put("integral", user.getIntegral() != null ? user.getIntegral() : 0L);
        return data;
    }

    private void validateSmsCode(String phone, String code)
    {
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("验证码不能为空");
        }
        String cacheKey = getSmsCacheKey(phone);
        String cacheCode = redisCache.getCacheObject(cacheKey);
        if (StringUtils.isEmpty(cacheCode))
        {
            throw new ServiceException("验证码已过期，请重新获取");
        }
        if (!code.equals(cacheCode))
        {
            throw new ServiceException("验证码错误");
        }
    }

    private void validatePhone(String phone)
    {
        if (StringUtils.isEmpty(phone) || !phone.matches("^1[3-9]\\d{9}$"))
        {
            throw new ServiceException("请输入正确的11位手机号码");
        }
    }

    private String normalizePhone(String phone)
    {
        return StringUtils.trim(phone);
    }

    private String getSmsCacheKey(String phone)
    {
        return CacheConstants.APP_SMS_CODE_KEY + phone;
    }
}

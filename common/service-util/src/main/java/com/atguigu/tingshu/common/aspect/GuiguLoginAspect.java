package com.atguigu.tingshu.common.aspect;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.result.ResultCodeEnum;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * ClassName:GuiguLoginAspect
 * Package:com.atguigu.tingshu.common.aspect
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/17 14:44
 * @Version 1.0
 */
@Slf4j
@Aspect
@Component
public class GuiguLoginAspect {

    @Autowired
    private RedisTemplate redisTemplate;

    @Around("execution(* com.atguigu.tingshu.*.api.*.*(..)) && @annotation(guiguLogin)")
    public Object around(ProceedingJoinPoint joinPoint, GuiguLogin guiguLogin) throws Throwable {
        log.info("前置增强执行");
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) requestAttributes;
        //先获取请求对象
        HttpServletRequest request = servletRequestAttributes.getRequest();

        //从请求对象中获取请求头，从请求头里获取令牌token
        String token = request.getHeader("token");

        //拿着令牌token访问redis来获取用户信息
        String tokenKey = RedisConstant.USER_LOGIN_KEY_PREFIX + token;
        Object userValue = redisTemplate.opsForValue().get(tokenKey);
        //若查询到redis中不存在用户信息（为空）
        //响应code=208，前端提示需要进行登录
        if (userValue == null && guiguLogin.required()) {
            throw new GuiguException(ResultCodeEnum.LOGIN_AUTH);
        }
        UserInfoVo userInfoVo = (UserInfoVo) userValue;
        //获取到用户信息，将用户信息存入至threadLocal当中
        if (userInfoVo != null) {
            AuthContextHolder.setUserId(userInfoVo.getId());
        }

        Object result = joinPoint.proceed();
        log.info("后置增强执行");
        //释放threadLocal当中的数据，防止内存泄露
        AuthContextHolder.removeUserId();
        return result;

    }
}

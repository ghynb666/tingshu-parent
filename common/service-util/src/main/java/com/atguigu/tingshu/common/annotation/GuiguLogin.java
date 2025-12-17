package com.atguigu.tingshu.common.annotation;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;

import java.lang.annotation.*;

/**
 * ClassName:GuiguLogin
 * Package:com.atguigu.tingshu.common.annotation
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/17 13:59
 * @Version 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface GuiguLogin {

    /**
     * 该注解修饰方法是否必须登录，默认为必须登录
     * @return
     */
    boolean required() default true;
}

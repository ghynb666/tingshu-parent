package com.atguigu.tingshu.common.annotation;

import java.lang.annotation.*;

/**
 * ClassName:GuiguCache
 * Package:com.atguigu.tingshu.common.annotation
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/29 14:55
 * @Version 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface GuiguCache {

    /**
     * 缓存key的前缀
     * 例如：prefix = "album:info:"
     * 最终生成的key = "album:info:123" (123是方法参数)
     */
    String prefix() default "data:";
}

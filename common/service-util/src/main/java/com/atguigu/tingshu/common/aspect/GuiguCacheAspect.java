package com.atguigu.tingshu.common.aspect;

import cn.hutool.core.util.RandomUtil;
import com.atguigu.tingshu.common.annotation.GuiguCache;
import com.atguigu.tingshu.common.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * ClassName:GuiguCacheAspect
 * Package:com.atguigu.tingshu.common.aspect
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/29 14:56
 * @Version 1.0
 */
@Slf4j
@Aspect
@Component
public class GuiguCacheAspect {
    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Around("@annotation(guiGuCache)")
    public Object doBasicProfiling(
            ProceedingJoinPoint pjp,    // 被拦截的方法
            GuiguCache guiGuCache        // 方法上的注解
    ) throws Throwable{
        try {
            //获取guiGuCache注解上传来的前缀
            String prefix = guiGuCache.prefix();
            //获取被增强方法上传入的参数列表
            Object[] args = pjp.getArgs();
            String params = "none";
            if (args.length > 0 && args != null) {
                 params = Arrays.stream(args)
                        .map(Object::toString)
                        .collect(Collectors.joining("_"));
            }

            //得到当前业务要查询缓存时的key值
            String dataKey = prefix + params;
            //查询缓存
            Object cacheResult = redisTemplate.opsForValue().get(dataKey);
            if (cacheResult != null) {
                log.info("缓存命中,{}",cacheResult);
                return cacheResult;
            }

            //否则尝试获取分布式锁，从DB中查询数据
            String lockKey = dataKey + RedisConstant.CACHE_LOCK_SUFFIX;
            RLock lock = redissonClient.getLock(lockKey);
            boolean isFlag = lock.tryLock();
            if (isFlag) {
                try {
                    //查DB
                    Object dbResult = pjp.proceed();
                    //将数据写入缓存
                    int ttl = RandomUtil.randomInt(100, 600);
                    redisTemplate.opsForValue().set(dataKey, dbResult,RedisConstant.ALBUM_TIMEOUT + ttl, TimeUnit.SECONDS);
                    //log.info("查库成功，已写入缓存：{}", dataKey);
                    return dbResult;
                } finally {
                    //释放锁
                    lock.unlock();
                    log.info("释放锁成功,{}",lockKey);
                }
            }else {
                log.info("获取锁失败,{},需要自旋",lockKey);
                Thread.sleep(50);
                return this.doBasicProfiling(pjp,guiGuCache);
            }
        } catch (Throwable e) {
            log.error("兜底策略，直接查询数据库,{}",e);
            return pjp.proceed();
        }
    }
}

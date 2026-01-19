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

    private static final int MAX_RETRY_COUNT = 50;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Around("@annotation(guiGuCache)")
    public Object doBasicProfiling(
            ProceedingJoinPoint pjp,
            GuiguCache guiGuCache
    ) throws Throwable{
        try {
            String prefix = guiGuCache.prefix();
            boolean evict = guiGuCache.evict();
            Object[] args = pjp.getArgs();
            String params = "none";
            if (args.length > 0 && args != null) {
                 params = Arrays.stream(args)
                        .map(Object::toString)
                        .collect(Collectors.joining("_"));
            }

            String dataKey = prefix + params;

            if (evict) {
                Boolean deleteResult = redisTemplate.delete(dataKey);
                log.info("清除缓存,key={},result={}", dataKey, deleteResult);
                return pjp.proceed();
            }

            Object cacheResult = redisTemplate.opsForValue().get(dataKey);
            if (cacheResult != null) {
                log.info("缓存命中,{}",cacheResult);
                return cacheResult;
            }

            String lockKey = dataKey + RedisConstant.CACHE_LOCK_SUFFIX;
            int retryCount = 0;
            while (retryCount < MAX_RETRY_COUNT) {
                RLock lock = redissonClient.getLock(lockKey);
                boolean isFlag = lock.tryLock();
                if (isFlag) {
                    try {
                        Object dbResult = pjp.proceed();
                        int ttl = RandomUtil.randomInt(100, 600);
                        redisTemplate.opsForValue().set(dataKey, dbResult,RedisConstant.ALBUM_TIMEOUT + ttl, TimeUnit.SECONDS);
                        return dbResult;
                    } finally {
                        lock.unlock();
                        log.info("释放锁成功,{}",lockKey);
                    }
                }
                retryCount++;
                if (retryCount < MAX_RETRY_COUNT) {
                    log.info("获取锁失败,{},第{}次重试", lockKey, retryCount);
                    Thread.sleep(50);
                }
            }

            log.warn("获取锁重试次数超过上限,{},直接查询数据库", lockKey);
            return pjp.proceed();
        } catch (Throwable e) {
            log.error("兜底策略，直接查询数据库,{}",e);
            return pjp.proceed();
        }
    }
}

# 听书项目 GuiguCache 自定义缓存注解实现分析

## 一、概述

GuiguCache 是项目中实现的一套基于 AOP 的自定义缓存注解方案，通过注解驱动的方式为业务方法提供缓存能力。该方案集成了 Redis 缓存和 Redisson 分布式锁，有效解决了缓存击穿、缓存雪崩等常见问题。

**核心设计思路：**
- 使用自定义注解标记需要缓存的方法
- 通过 AOP 切面统一处理缓存逻辑
- 采用分布式锁防止缓存击穿
- 使用随机过期时间防止缓存雪崩

## 二、注解定义

### 2.1 源码位置
[GuiguCache.java](file:///d:/develop/code/202512_project/tingshu/tingshu-parent/common/service-util/src/main/java/com/atguigu/tingshu/common/annotation/GuiguCache.java)

### 2.2 注解设计

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface GuiguCache {
    String prefix() default "data:";
}
```

**设计特点：**
- `@Target(ElementType.METHOD)`：注解只能用于方法级别
- `@Retention(RetentionPolicy.RUNTIME)`：注解在运行时通过反射可获取
- `@Inherited`：子类可继承父类的注解
- `prefix` 属性：定义缓存 key 的前缀，支持自定义

**Key 生成规则：**
- 格式：`prefix + 参数值`
- 例如：`@GuiguCache(prefix = "user:")` 作用于 `getUserInfo(Long userId)` 方法
- 最终 key：`user:123`（假设 userId=123）

## 三、AOP 切面实现

### 3.1 源码位置
[GuiguCacheAspect.java](file:///d:/develop/code/202512_project/tingshu/tingshu-parent/common/service-util/src/main/java/com/atguigu/tingshu/common/aspect/GuiguCacheAspect.java)

### 3.2 完整流程图

```
方法调用
    ↓
生成缓存 Key（prefix + 参数）
    ↓
查询 Redis 缓存
    ↓
    ├─→ 命中 → 直接返回缓存数据
    │
    └─→ 未命中 → 获取分布式锁
                    ↓
            ├─→ 获取锁成功 → 查询数据库
            │                     ↓
            │               写入 Redis（随机 TTL）
            │                     ↓
            │               释放锁，返回数据
            │
            └─→ 获取锁失败 → 自旋等待（50ms）→ 重试
```

### 3.3 核心代码解析

```java
@Around("@annotation(guiGuCache)")
public Object doBasicProfiling(ProceedingJoinPoint pjp, GuiguCache guiGuCache) {
    // 1. 获取注解参数构建缓存 key
    String prefix = guiGuCache.prefix();
    Object[] args = pjp.getArgs();
    String params = Arrays.stream(args)
            .map(Object::toString)
            .collect(Collectors.joining("_"));
    String dataKey = prefix + params;
    
    // 2. 查询 Redis 缓存
    Object cacheResult = redisTemplate.opsForValue().get(dataKey);
    if (cacheResult != null) {
        return cacheResult;
    }
    
    // 3. 获取 Redisson 分布式锁（防止缓存击穿）
    String lockKey = dataKey + ":lock";
    RLock lock = redissonClient.getLock(lockKey);
    boolean isFlag = lock.tryLock();
    
    if (isFlag) {
        try {
            // 4. 查询数据库
            Object dbResult = pjp.proceed();
            
            // 5. 写入缓存（随机 TTL 防止雪崩）
            int ttl = RandomUtil.randomInt(100, 600);
            redisTemplate.opsForValue().set(dataKey, dbResult, 
                    RedisConstant.ALBUM_TIMEOUT + ttl, TimeUnit.SECONDS);
            return dbResult;
        } finally {
            lock.unlock();
        }
    } else {
        // 6. 锁获取失败，自旋重试
        Thread.sleep(50);
        return this.doBasicProfiling(pjp, guiGuCache);
    }
}
```

### 3.4 关键技术点

**（1）缓存击穿防护**
- 使用 Redisson 分布式锁，确保同一时间只有一个请求能查库
- 锁 key：`dataKey + ":lock"`
- 防止热点数据过期时，大量并发请求同时穿透到数据库

**（2）缓存雪崩防护**
- 随机过期时间：`RandomUtil.randomInt(100, 600)`
- 在基础过期时间上增加 100-600 秒的随机偏移
- 避免大量缓存同时过期

**（3）自旋重试机制**
- 获取锁失败时，睡眠 50ms 后递归重试
- 保证最终一致性
- 注意：可能存在栈溢出风险，建议改用循环实现

**（4）兜底策略**
- try-catch 捕获所有异常
- 异常时直接调用 `pjp.proceed()` 查询数据库
- 确保系统可用性

## 四、使用示例

### 4.1 用户服务示例

```java
@GuiguCache(prefix = "user:")
public UserInfoVo getUserInfo(Long userId) {
    UserInfo userInfo = userInfoMapper.selectById(userId);
    return BeanUtil.copyProperties(userInfo, UserInfoVo.class);
}
```

### 4.2 分类服务示例

```java
@GuiguCache(prefix = "category:categoryview:")
public BaseCategoryView getCategoryView(Long category3Id) {
    return baseCategoryViewMapper.selectById(category3Id);
}

@GuiguCache(prefix = "category:topcategory3:")
public List<BaseCategory3> findTopBaseCategory3(Long category1Id) {
    // 业务逻辑
}

@GuiguCache(prefix = "category:categoryby1Id:")
public JSONObject getBaseCategoryList(Long category1Id) {
    // 业务逻辑
}
```

### 4.3 缓存 Key 示例

| 方法调用 | 注解配置 | 生成的 Key |
|---------|---------|-----------|
| `getUserInfo(123)` | `@GuiguCache(prefix = "user:")` | `user:123` |
| `getCategoryView(456)` | `@GuiguCache(prefix = "category:categoryview:")` | `category:categoryview:456` |
| `findTopBaseCategory3(789)` | `@GuiguCache(prefix = "category:topcategory3:")` | `category:topcategory3:789` |

## 五、方案优缺点分析

### 5.1 优点

**（1）解耦性好**
- 缓存逻辑与业务逻辑完全分离
- 开发者只需关注业务实现

**（2）配置简单**
- 只需一行注解即可启用缓存
- 无需编写额外缓存代码

**（3）安全性高**
- 分布式锁防止缓存击穿
- 随机 TTL 防止缓存雪崩

**（4）容错性强**
- 完善的异常处理
- 异常时降级到数据库查询

### 5.2 缺点与局限

**（1）缓存更新问题**
- 当前设计为只读缓存，无主动更新机制
- 数据更新时需要手动删除缓存
- 建议：扩展注解支持 `evict` 参数实现缓存清除

**（2）多参数处理**
- 多参数时使用 `_` 连接，可能产生冲突
- 建议：支持 SpEL 表达式自定义 key

**（3）自旋风险**
- 递归自旋可能导致栈溢出
- 建议：改写为 while 循环实现

**（4）类型安全**
- 返回类型统一为 `Object`
- 需要开发者确保类型正确性

**（5）锁粒度**
- 锁粒度为单个数据项
- 高并发场景下可能仍有性能瓶颈

## 六、与其他方案的对比

### 6.1 与 Spring Cache 对比

| 特性 | GuiguCache | Spring Cache |
|-----|------------|--------------|
| 注解复杂度 | 简单（1个属性） | 复杂（多个属性） |
| 分布式锁 | 内置 Redisson | 需额外配置 |
| 随机 TTL | 内置 | 需自定义 |
| 自旋重试 | 内置 | 需自定义 |
| 扩展性 | 一般 | 强 |
| 社区支持 | 无 | 成熟 |

### 6.2 与 Caffeine 本地缓存对比

| 特性 | GuiguCache | Caffeine |
|-----|------------|----------|
| 存储位置 | Redis（分布式） | 本地内存 |
| 适用场景 | 多实例共享 | 单实例高性能 |
| 内存占用 | 低 | 高 |
| 访问速度 | 较快（网络） | 极快（本地） |
| 一致性 | 强 | 弱 |

## 七、改进建议

### 7.1 短期改进

**（1）支持缓存更新**
```java
public @interface GuiguCache {
    String prefix() default "data:";
    boolean update() default false;  // 是否支持更新
    String updatePrefix() default "";  // 更新时的 key 前缀
}
```

**（2）优化自旋实现**
```java
// 改递归为循环
int retryCount = 0;
while (!isFlag && retryCount < 10) {
    Thread.sleep(50);
    isFlag = lock.tryLock();
    retryCount++;
}
```

**（3）支持条件缓存**
```java
public @interface GuiguCache {
    String prefix() default "data:";
    String condition() default "";  // SpEL 条件表达式
}
```

### 7.2 长期改进

**（1）引入二级缓存**
- 第一层：Caffeine 本地缓存
- 第二层：Redis 分布式缓存
- 降低 Redis 访问压力

**（2）监控与告警**
- 缓存命中率统计
- 慢查询告警
- 异常监控

**（3）预热机制**
- 支持启动时预加载热点数据
- 定时任务刷新热点缓存

## 八、总结

GuiguCache 缓存方案是听书项目中一个设计简洁、功能实用的自定义缓存实现。它通过 AOP 切面技术，将缓存逻辑与业务逻辑解耦，有效解决了分布式环境下的缓存击穿和缓存雪崩问题。

**核心价值：**
1. 一行注解实现缓存，降低开发成本
2. 内置分布式锁，保障数据一致性
3. 完善的容错机制，保证系统可用性
4. 随机 TTL 设计，防止缓存雪崩

**适用场景：**
- 读多写少的数据查询
- 热点数据的缓存加速
- 分布式环境下的缓存管理

**注意事项：**
- 数据更新时需手动清除缓存
- 高并发场景需评估锁竞争
- 建议配合监控体系使用

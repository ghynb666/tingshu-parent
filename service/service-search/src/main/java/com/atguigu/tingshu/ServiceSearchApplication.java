package com.atguigu.tingshu;

import com.atguigu.tingshu.common.constant.RedisConstant;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)//取消数据源自动配置
@EnableDiscoveryClient
@EnableFeignClients
@EnableAsync
public class ServiceSearchApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(ServiceSearchApplication.class, args);
    }

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 应用启动成功后执行
     */
    @Override
    public void run(String... args) throws Exception {
        // 1. 获取布隆过滤器对象
        RBloomFilter<Long> bloomFilter =
                redissonClient.getBloomFilter(RedisConstant.ALBUM_BLOOM_FILTER);

        // 2. 判断是否已经初始化
        if (!bloomFilter.isExists()) {
            // 3. 初始化：参数1=预期数据量，参数2=误判率
            bloomFilter.tryInit(100000, 0.03);
            //              ↑         ↑
            //          10万条数据  3%误判率
        }
    }

}

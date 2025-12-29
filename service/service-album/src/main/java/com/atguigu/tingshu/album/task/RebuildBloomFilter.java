package com.atguigu.tingshu.album.task;

import cn.hutool.core.collection.CollUtil;
import com.atguigu.tingshu.album.mapper.AlbumInfoMapper;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ClassName:RebuildBloomFilter
 * Package:com.atguigu.tingshu.album.task
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/29 20:45
 * @Version 1.0
 */
@Component
@Slf4j
public class RebuildBloomFilter {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private AlbumInfoMapper albumInfoMapper;

    @Scheduled(cron = "0 0 3 * * ?")
    public void rebuildBloomFilter() {
        log.info("布隆过滤器扩容重建开启");
        RBloomFilter<Long> oldBloomFilter = redissonClient.getBloomFilter(RedisConstant.ALBUM_BLOOM_FILTER);

        if (oldBloomFilter.count() >= oldBloomFilter.getExpectedInsertions()){
            //超出容量，创建新过滤器
            RBloomFilter<Long> newBloomFilter = redissonClient.getBloomFilter(RedisConstant.ALBUM_BLOOM_FILTER + ":new");

            //新的布隆过滤器的大小为旧的2倍
            newBloomFilter.tryInit(oldBloomFilter.getExpectedInsertions(),oldBloomFilter.getFalseProbability());

            //删除旧的布隆过滤器
            oldBloomFilter.delete();

            //新的改名称
            newBloomFilter.rename(RedisConstant.ALBUM_BLOOM_FILTER);

            //将当前正在上架的专辑重新同步到布隆过滤器当中
            List<AlbumInfo> albumInfos = albumInfoMapper.selectList(new LambdaQueryWrapper<AlbumInfo>()
                    .eq(AlbumInfo::getStatus, SystemConstant.ALBUM_STATUS_PASS)
                    .select(AlbumInfo::getId));
            if (CollUtil.isNotEmpty(albumInfos)){
                albumInfos.forEach(albumInfo -> {
                    newBloomFilter.add(albumInfo.getId());
                });
            }

        }
    }

}

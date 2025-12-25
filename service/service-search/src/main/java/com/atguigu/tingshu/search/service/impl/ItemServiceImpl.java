package com.atguigu.tingshu.search.service.impl;

import cn.hutool.core.lang.Assert;
import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.common.config.threadPool.ThreadPoolConfig;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.atguigu.tingshu.search.service.ItemService;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class ItemServiceImpl implements ItemService {

    @Autowired
    private AlbumFeignClient albumFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private Executor threadPoolTaskExecutor;

    /**
     * 专辑详情页面渲染所需要数据
     * @param albumId
     * @return
     */
    @Override
    public Map<String, Object> getItemData(Long albumId) {
        Map<String, Object> itemMap = new ConcurrentHashMap<>();
        //1. 根据专辑id获取专辑数据
        CompletableFuture<AlbumInfo> albumInfoCompletableFuture = CompletableFuture.supplyAsync(() -> {
            AlbumInfo albumInfo = albumFeignClient.getAlbumInfo(albumId).getData();
            Assert.notNull(albumInfo, "{},专辑不存在", albumId);
            itemMap.put("albumInfo", albumInfo);
            return albumInfo;
        }, threadPoolTaskExecutor);


        //2. 根据三级分类id获取分类信息
        CompletableFuture<Void> baseCategoryViewCompletableFuture = albumInfoCompletableFuture.thenAcceptAsync(albumInfo -> {
            BaseCategoryView baseCategoryView = albumFeignClient.getCategoryView(albumInfo.getCategory3Id()).getData();
            Assert.notNull(baseCategoryView, "{},分类不存在", albumInfo.getCategory3Id());
            itemMap.put("baseCategoryView", baseCategoryView);
        }, threadPoolTaskExecutor);


        //3. 根据用户id获取主播信息
        CompletableFuture<Void> announcerCompletableFuture = albumInfoCompletableFuture.thenAcceptAsync(albumInfo -> {
            UserInfoVo userInfoVo = userFeignClient.getUserInfoVo(albumInfo.getUserId()).getData();
            Assert.notNull(userInfoVo, "{},用户不存在", albumInfo.getUserId());
            itemMap.put("announcer", userInfoVo);
        }, threadPoolTaskExecutor);

        //4. 根据专辑id获取统计信息
        CompletableFuture<Void> albumStatVoCompletableFuture = CompletableFuture.runAsync(() -> {
            AlbumStatVo albumStatVo = albumFeignClient.getAlbumStatVo(albumId).getData();
            Assert.notNull(albumStatVo, "{},专辑统计信息不存在", albumId);
            itemMap.put("albumStatVo", albumStatVo);
        }, threadPoolTaskExecutor);

        //5. 等待所有任务都完成
        CompletableFuture.allOf(
                albumInfoCompletableFuture,
                baseCategoryViewCompletableFuture,
                announcerCompletableFuture,
                albumStatVoCompletableFuture).join();

        return itemMap;
    }
}

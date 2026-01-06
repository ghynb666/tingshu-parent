package com.atguigu.tingshu.dispatch.job;

import com.atguigu.tingshu.search.client.SearchFeignClient;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DispatchHandler {

    @Autowired
    private SearchFeignClient searchFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @XxlJob("firstJobHandler")
    public void firstJobHandler(){
        String jobParam = XxlJobHelper.getJobParam();
        if (jobParam.equals("success")){
            log.info("测试通过");
        }
        int i = 1/0;
    }

    @XxlJob("updateAlbumRanking")
    public void updateAlbumRanking(){
        log.info("远程调用搜索服务更新排行榜");
        searchFeignClient.updateLatelyAlbumRanking();
    }

    @XxlJob("updateVipExpireStatus")
    public void updateVipExpireStatus(){
        log.info("远程调用用户服务更新过期的vip用户");
        userFeignClient.updateVipExpireStatus();
    }



}
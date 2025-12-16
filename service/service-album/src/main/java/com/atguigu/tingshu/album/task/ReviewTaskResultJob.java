package com.atguigu.tingshu.album.task;

import cn.hutool.core.collection.CollUtil;
import com.atguigu.tingshu.album.mapper.TrackInfoMapper;
import com.atguigu.tingshu.album.service.AuditService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.apache.bcel.classfile.Code;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ClassName:ReviewTaskResultJob
 * Package:com.atguigu.tingshu.album.task
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/16 20:04
 * @Version 1.0
 */
@Slf4j
@Component
public class ReviewTaskResultJob {

    @Autowired
    private AuditService auditService;

    @Autowired
    private TrackInfoMapper trackInfoMapper;

    @Scheduled(cron = "0/5 * * * * ?")
    public void reviewTaskResult() {
        List<TrackInfo> trackInfoList = trackInfoMapper.selectList(new LambdaQueryWrapper<TrackInfo>()
                .eq(TrackInfo::getStatus,SystemConstant.TRACK_STATUS_REVIEWING)
                .select(TrackInfo::getReviewTaskId,TrackInfo::getId)
                .last("limit 100"));
        if (CollUtil.isNotEmpty(trackInfoList)) {
            for (TrackInfo trackInfo : trackInfoList) {
                String suggestion = auditService.getMediaModerationResult(trackInfo.getReviewTaskId());
                if ("pass".equals(suggestion)) {
                    trackInfo.setStatus(SystemConstant.TRACK_STATUS_PASS);
                } else if ("review".equals(suggestion)) {
                    trackInfo.setStatus(SystemConstant.TRACK_STATUS_NEED_REVIEW);
                } else if ("block".equals(suggestion)) {
                    trackInfo.setStatus(SystemConstant.TRACK_STATUS_PASS);
                }
                trackInfoMapper.updateById(trackInfo);
            }
        }
    }
}

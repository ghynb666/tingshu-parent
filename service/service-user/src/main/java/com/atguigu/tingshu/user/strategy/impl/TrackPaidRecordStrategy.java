package com.atguigu.tingshu.user.strategy.impl;

import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.user.UserPaidTrack;
import com.atguigu.tingshu.user.mapper.UserPaidTrackMapper;
import com.atguigu.tingshu.user.strategy.PaidRecordStrategy;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ClassName:TrackPaidRecordStrategy
 * Package:com.atguigu.tingshu.user.strategy.impl
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/2 22:09
 * @Version 1.0
 */
@Component("1002")
public class TrackPaidRecordStrategy implements PaidRecordStrategy {

    @Autowired
    private UserPaidTrackMapper userPaidTrackMapper;

    @Autowired
    private AlbumFeignClient albumFeignClient;


    @Override
    public void handlerPaidRecord(UserPaidRecordVo userPaidRecordVo) {
        //通过订单号来进行幂等性校验
        Long count = userPaidTrackMapper.selectCount(new LambdaQueryWrapper<UserPaidTrack>()
                .eq(UserPaidTrack::getUserId, userPaidRecordVo.getUserId()));
        if (count > 0) {
            return;
        }
        //获取要购买的声音列表
        List<Long> itemIdList = userPaidRecordVo.getItemIdList();

        //获取当前要购买的声音隶属于哪个专辑
        TrackInfo trackInfo = albumFeignClient.getTrackInfo(itemIdList.get(0)).getData();
        Long albumId = trackInfo.getAlbumId();

        //批量插入user_paid_track表
        itemIdList.stream().forEach(itemId -> {
            UserPaidTrack userPaidTrack = new UserPaidTrack();
            userPaidTrack.setUserId(userPaidRecordVo.getUserId());
            userPaidTrack.setTrackId(itemId);
            userPaidTrack.setAlbumId(albumId);
            userPaidTrack.setOrderNo(userPaidRecordVo.getOrderNo());
            userPaidTrackMapper.insert(userPaidTrack);
        });
    }
}

package com.atguigu.tingshu.user.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.atguigu.tingshu.model.user.UserPaidAlbum;
import com.atguigu.tingshu.user.mapper.UserPaidAlbumMapper;
import com.atguigu.tingshu.user.strategy.PaidRecordStrategy;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * ClassName:AlbumPaidRecordStrategy
 * Package:com.atguigu.tingshu.user.strategy.impl
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/2 22:13
 * @Version 1.0
 */
@Component("1001")
public class AlbumPaidRecordStrategy implements PaidRecordStrategy {
    @Autowired
    private UserPaidAlbumMapper userPaidAlbumMapper;

    @Override
    public void handlerPaidRecord(UserPaidRecordVo userPaidRecordVo) {
        //根据订单号进行幂等性校验
        Long count = userPaidAlbumMapper.selectCount(new LambdaQueryWrapper<UserPaidAlbum>()
                .eq(UserPaidAlbum::getUserId, userPaidRecordVo.getUserId()));
        if (count > 0) {
            return;
        }

        //插入专辑购买记录
        if (CollUtil.isNotEmpty(userPaidRecordVo.getItemIdList())){
            Long albumId = userPaidRecordVo.getItemIdList().get(0);
            UserPaidAlbum userPaidAlbum = new UserPaidAlbum();
            userPaidAlbum.setUserId(userPaidRecordVo.getUserId());
            userPaidAlbum.setAlbumId(albumId);
            userPaidAlbum.setOrderNo(userPaidRecordVo.getOrderNo());
            userPaidAlbumMapper.insert(userPaidAlbum);
        }
    }
}

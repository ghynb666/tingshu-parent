package com.atguigu.tingshu.user.client.impl;


import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.user.VipServiceConfig;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class UserDegradeFeignClient implements UserFeignClient {
    /**
     * 获取用户信息降级策略
     * @param userId
     * @return
     */
    @Override
    public Result<UserInfoVo> getUserInfoVo(Long userId) {
        log.info("远程调用用户服务获取用户信息失败");
        return null;
    }

    /**
     * 获取用户声音列表付费情况
     * @param userId
     * @param albumId
     * @param needCheckBuyStateTrackIds
     * @return
     */
    @Override
    public Result<Map<Long, Integer>> userIsPaidTrack(Long userId, Long albumId, List<Long> needCheckBuyStateTrackIds) {
        log.error("获取用户声音列表付费情况失败");
        return null;
    }

    /**
     * 根据套餐ID查询套餐详情
     * @param id
     * @return
     */
    @Override
    public Result<VipServiceConfig> getVipServiceConfig(Long id) {
        log.error("根据套餐ID查询套餐详情失败,套餐id为：{}",id);
        return null;
    }

    /**
     * 判断用户是否购买过指定专辑
     * @param albumId
     * @return
     */
    @Override
    public Result<Boolean> isPaidAlbum(Long albumId) {
        log.error("判断用户是否购买过指定专辑失败,{}",albumId);
        return null;
    }

    /**
     * 根据专辑id+用户ID获取用户已购买声音id列表
     * @param albumId
     * @return
     */
    @Override
    public Result<List<Long>> findUserPaidTrackList(Long albumId) {
        log.error("根据专辑id+用户ID获取用户已购买声音id列表失败,{}",albumId);
        return null;
    }

    /**
     * 新增用户购买记录（声音、专辑、VIP）
     * @param userPaidRecordVo
     * @return
     */
    @Override
    public Result savePaidRecord(UserPaidRecordVo userPaidRecordVo) {
        log.error("新增用户购买记录（声音、专辑、VIP）失败");
        return null;
    }

    /**
     * 更新VIP状态：处理过期会员
     * @return
     */
    @Override
    public Result updateVipExpireStatus() {
        log.error("更新VIP状态：处理过期会员失败");
        return null;
    }
}

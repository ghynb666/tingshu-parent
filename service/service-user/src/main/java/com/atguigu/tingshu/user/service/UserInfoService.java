package com.atguigu.tingshu.user.service;

import com.atguigu.tingshu.model.user.UserInfo;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface UserInfoService extends IService<UserInfo> {
    /**
     * w微信授权登录
     * @param code
     * @return
     */
    Map<String, String> wxLogin(String code);

    /**
     * 跟新用户信息
     * @param userInfoVo
     */
    void updateUser(UserInfoVo userInfoVo,Long userId);

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    UserInfoVo getUserInfo(Long userId);

    /**
     * 获取用户声音列表付费情况
     * @param userId
     * @param albumId
     * @param needCheckBuyStateTrackIds
     * @return
     */
    Map<Long, Integer> userIsPaidTrack(Long userId, Long albumId, List<Long> needCheckBuyStateTrackIds);

    /**
     * 判断用户是否购买过指定专辑
     * @param albumId
     * @return
     */
    Boolean isPaidAlbum(Long albumId);

    /**
     * 根据专辑id+用户ID获取用户已购买声音id列表
     * @param albumId
     * @param userId
     * @return
     */
    List<Long> findUserPaidTrackList(Long albumId, Long userId);

    /**
     * 新增用户购买记录
     * @param userPaidRecordVo
     */
    void savePaidRecord(UserPaidRecordVo userPaidRecordVo);

    /**
     * 更新VIP状态：处理过期会员
     * @param date
     */
    void updateVipExpireStatus(Date date);
}

package com.atguigu.tingshu.user.service;

import com.atguigu.tingshu.vo.user.UserListenProcessVo;

import java.math.BigDecimal;
import java.util.Map;

public interface UserListenProcessService {
    /**
     * 查询当前用户指定声音播放进度
     * @param trackId
     * @param userId
     * @return
     */
    BigDecimal getTrackBreakSecond(String trackId,Long userId);

    /**
     * 更新音频播放进度
     * @param userId
     * @param userListenProcessVo
     */
    void updateListenProcess(Long userId, UserListenProcessVo userListenProcessVo);

    /**
     * 获取用户最近一次播放记录
     * @param userId
     * @return
     */
    Map<String, Long> getLatelyTrack(Long userId);
}

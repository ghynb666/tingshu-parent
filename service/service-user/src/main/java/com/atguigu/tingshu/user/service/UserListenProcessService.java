package com.atguigu.tingshu.user.service;

import java.math.BigDecimal;

public interface UserListenProcessService {
    /**
     * 查询当前用户指定声音播放进度
     * @param trackId
     * @param userId
     * @return
     */
    BigDecimal getTrackBreakSecond(String trackId,Long userId);
}

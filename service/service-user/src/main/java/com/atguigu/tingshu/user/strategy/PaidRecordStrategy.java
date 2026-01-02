package com.atguigu.tingshu.user.strategy;

import com.atguigu.tingshu.vo.user.UserPaidRecordVo;

/**
 * ClassName:PaidRecordStrategy
 * Package:com.atguigu.tingshu.user.strategy
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/2 21:35
 * @Version 1.0
 */

public interface PaidRecordStrategy {

    void handlerPaidRecord(UserPaidRecordVo paidRecordVo);
}

package com.atguigu.tingshu.user.strategy.factory;

import com.atguigu.tingshu.user.strategy.PaidRecordStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * ClassName:StrategyFactory
 * Package:com.atguigu.tingshu.user.strategy.factory
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/2 21:56
 * @Version 1.0
 */
@Component
@Slf4j
public class StrategyFactory {
    /**
     *
   * 通过Spring注入机制将PaidRecordStrategy接口下所有实现类对象自动注入到Map
   * Map中Key 为策略类型-策略实现类Bean名称(1001,1002,1003)
   * Map中Value 具体策略实现类对象
     */
    @Autowired
    private Map<String, PaidRecordStrategy> strategyMap;

    /**
     * 根据策略类型获取对应策略实现类对象
     * @param strategyName
     * @return
     */
    public PaidRecordStrategy getStrategy(String strategyName) {
        if (strategyMap.containsKey(strategyName)) {
            return strategyMap.get(strategyName);
        }
        throw new RuntimeException("当前策略不存在");
    }
}

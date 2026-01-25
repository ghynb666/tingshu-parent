package com.atguigu.tingshu.point.service;

import com.atguigu.tingshu.model.point.PointsRecord;
import com.atguigu.tingshu.vo.point.PointsRecordQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface PointsRecordService extends IService<PointsRecord> {

    /**
     * 积分变动记录分页查询
     * @param pageParam 分页参数
     * @param pointsRecordQueryVo 查询条件
     * @return 分页结果
     */
    IPage<PointsRecord> findPointsRecordPage(Page<PointsRecord> pageParam, PointsRecordQueryVo pointsRecordQueryVo);
}

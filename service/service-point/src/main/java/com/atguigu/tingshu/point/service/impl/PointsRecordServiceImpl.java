package com.atguigu.tingshu.point.service.impl;

import com.atguigu.tingshu.model.point.PointsRecord;
import com.atguigu.tingshu.point.mapper.PointsRecordMapper;
import com.atguigu.tingshu.point.service.PointsRecordService;
import com.atguigu.tingshu.vo.point.PointsRecordQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class PointsRecordServiceImpl extends ServiceImpl<PointsRecordMapper, PointsRecord> implements PointsRecordService {

    /**
     * 积分变动记录分页查询
     * @param pageParam 分页参数
     * @param pointsRecordQueryVo 查询条件
     * @return 分页结果
     */
    @Override
    public Page<PointsRecord> findPointsRecordPage(Page<PointsRecord> pageParam, PointsRecordQueryVo pointsRecordQueryVo) {
        LambdaQueryWrapper<PointsRecord> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(pointsRecordQueryVo.getUserId() != null,
                PointsRecord::getUserId, pointsRecordQueryVo.getUserId());
        queryWrapper.eq(pointsRecordQueryVo.getPointsType() != null,
                PointsRecord::getPointsType, pointsRecordQueryVo.getPointsType());
        queryWrapper.eq(pointsRecordQueryVo.getBusinessType() != null,
                PointsRecord::getBusinessType, pointsRecordQueryVo.getBusinessType());

        if (pointsRecordQueryVo.getStartTime() != null && !pointsRecordQueryVo.getStartTime().isEmpty()) {
            queryWrapper.ge(PointsRecord::getCreateTime, pointsRecordQueryVo.getStartTime());
        }
        if (pointsRecordQueryVo.getEndTime() != null && !pointsRecordQueryVo.getEndTime().isEmpty()) {
            queryWrapper.le(PointsRecord::getCreateTime, pointsRecordQueryVo.getEndTime());
        }

        queryWrapper.orderByDesc(PointsRecord::getCreateTime);

        return baseMapper.selectPage(pageParam, queryWrapper);
    }
}

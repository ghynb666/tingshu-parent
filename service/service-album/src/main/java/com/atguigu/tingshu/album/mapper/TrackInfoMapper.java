package com.atguigu.tingshu.album.mapper;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TrackInfoMapper extends BaseMapper<TrackInfo> {

    /**
     * 查询专辑声音分页列表
     * @param trackInfoQuery
     * @param trackListVoPage
     * @return
     */
    Page<TrackListVo> findAlbumTrackPage(@Param("vo") TrackInfoQuery trackInfoQuery, Page<TrackListVo> trackListVoPage);
}

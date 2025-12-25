package com.atguigu.tingshu.album.service.impl;

import com.atguigu.tingshu.album.config.VodConstantProperties;
import com.atguigu.tingshu.album.mapper.AlbumInfoMapper;
import com.atguigu.tingshu.album.mapper.TrackInfoMapper;
import com.atguigu.tingshu.album.mapper.TrackStatMapper;
import com.atguigu.tingshu.album.service.AuditService;
import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.album.TrackStat;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumTrackListVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class TrackInfoServiceImpl extends ServiceImpl<TrackInfoMapper, TrackInfo> implements TrackInfoService {

	@Autowired
	private TrackInfoMapper trackInfoMapper;

	@Autowired
	private AlbumInfoMapper albumInfoMapper;

	@Autowired
	private TrackStatMapper trackStatMapper;

	@Autowired
	private VodService vodService;

	@Autowired
	private AuditService auditService;

	/**
	 * 保存声音
	 * @param trackInfo
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveTrackInfo(TrackInfo trackInfo) {
		//根据专辑的id查询
		AlbumInfo albumInfo = albumInfoMapper.selectById(trackInfo.getAlbumId());
		// 用户id
		Long userId = AuthContextHolder.getUserId();
		trackInfo.setUserId(userId);
		// orderNum
		trackInfo.setOrderNum(albumInfo.getIncludeTrackCount()+1);
		//  media_duration;media_size
		TrackMediaInfoVo  trackMediaInfoVo = vodService.getTrackMediaInfoVo(trackInfo.getMediaFileId());
		trackInfo.setMediaDuration(new BigDecimal(trackMediaInfoVo.getDuration()));
		trackInfo.setMediaSize(trackMediaInfoVo.getSize());
		trackInfo.setMediaType(trackMediaInfoVo.getType());

		trackInfo.setSource(SystemConstant.TRACK_SOURCE_USER);
		trackInfo.setStatus(SystemConstant.TRACK_STATUS_NO_PASS);
		//5. 文本审核
		String text = trackInfo.getTrackTitle() + trackInfo.getTrackIntro();
		String suggestion = auditService.textModeration(text);
		if ("pass".equals(suggestion)) {
			trackInfo.setStatus(SystemConstant.TRACK_STATUS_PASS);
			//调用点播平台发起音频文件审核任务（异步审核）
			String taskId = auditService.enableMediaModeration(trackInfo.getMediaFileId());
			trackInfo.setReviewTaskId(taskId);
			//设置为审核中
			trackInfo.setStatus(SystemConstant.TRACK_STATUS_REVIEWING);
			trackInfoMapper.insert(trackInfo);
			//TODO es的新增，通过mq异步
		}else if ("review".equals(suggestion)) {
			trackInfo.setStatus(SystemConstant.TRACK_STATUS_NEED_REVIEW);
		}else if ("block".equals(suggestion)){
			trackInfo.setStatus(SystemConstant.TRACK_STATUS_NO_PASS);
		}

		Long trackId = trackInfo.getId();
		//track_stat声音统计表
		this.saveTrackStat(trackId,SystemConstant.TRACK_STAT_PLAY,0);;
		this.saveTrackStat(trackId,SystemConstant.TRACK_STAT_COLLECT,0);;
		this.saveTrackStat(trackId,SystemConstant.TRACK_STAT_PRAISE,0);;
		this.saveTrackStat(trackId,SystemConstant.TRACK_STAT_COMMENT,0);;
		//专辑表
		//更新专辑下所包含的声音数量
		albumInfo.setIncludeTrackCount(albumInfo.getIncludeTrackCount()+1);
		albumInfoMapper.updateById(albumInfo);
	}

	public void saveTrackStat(Long trackId,String statType,Integer statNum) {
		TrackStat trackStat = new TrackStat();
		trackStat.setTrackId(trackId);
		trackStat.setStatType(statType);
		trackStat.setStatNum(statNum);
		trackStatMapper.insert(trackStat);
	}

	/**
	 * 查询当前用户专辑声音分页列表
	 * @param userId
	 * @param trackInfoQuery
	 * @param trackListVoPage
	 * @return
	 */
	@Override
	public Page<TrackListVo> findUserTrackPage(Long userId, TrackInfoQuery trackInfoQuery, Page<TrackListVo> trackListVoPage) {
		trackInfoQuery.setUserId(userId);
		return trackInfoMapper.findUserTrackPage(trackInfoQuery,trackListVoPage);
	}

	/**
	 * 修改声音信息
	 * @param id
	 */
	@Override
	public void updateTrackInfo(Long id,TrackInfo trackInfo) {
		//获取数据库中的旧数据和新数据进行比对
		TrackInfo trackInfoOld = trackInfoMapper.selectById(id);
		//比对新提交的文本内容是否发生变动
		if (!trackInfoOld.getTrackTitle().equals(trackInfo.getTrackTitle()) ||
				!trackInfoOld.getTrackIntro().equals(trackInfo.getTrackIntro())) {
			String text = trackInfo.getTrackTitle() + trackInfo.getTrackIntro();
			String suggestion = auditService.textModeration(text);
			if ("pass".equals(suggestion)) {
				trackInfo.setStatus(SystemConstant.TRACK_STATUS_PASS);
				//TODO es的新增，通过mq异步
			}else if ("review".equals(suggestion)) {
				trackInfo.setStatus(SystemConstant.TRACK_STATUS_NEED_REVIEW);
			}else if ("block".equals(suggestion)){
				trackInfo.setStatus(SystemConstant.TRACK_STATUS_NO_PASS);
			}
		}
		//比对文件是否被替换
		if (trackInfoOld != null) {
			if (!trackInfoOld.getMediaFileId().equals(trackInfo.getMediaFileId())) {
				TrackMediaInfoVo trackMediaInfoVo = vodService.getTrackMediaInfoVo(trackInfo.getMediaFileId());
				if (trackMediaInfoVo != null) {
					trackInfo.setMediaDuration(new BigDecimal(trackMediaInfoVo.getDuration()));
					trackInfo.setMediaSize(trackMediaInfoVo.getSize());
					trackInfo.setMediaType(trackMediaInfoVo.getType());
					trackInfo.setStatus(SystemConstant.TRACK_STATUS_NO_PASS);
					trackInfo.setMediaUrl(trackMediaInfoVo.getMediaUrl());
					// 发起音频安全审核
					String taskId = auditService.enableMediaModeration(trackInfo.getMediaFileId());
					trackInfo.setReviewTaskId(taskId);
					trackInfo.setStatus(SystemConstant.TRACK_STATUS_REVIEWING);
				}
				vodService.deleteMedia(trackInfoOld.getMediaFileId());
			}
		}
		trackInfoMapper.updateById(trackInfo);
	}

	/**
	 * 删除声音信息
	 * @param id
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void removeTrackInfo(Long id) {

		//找出当前声音所属的专辑
		TrackInfo trackInfo = trackInfoMapper.selectById(id);
		Integer orderNum = trackInfo.getOrderNum();
		Long albumId = trackInfo.getAlbumId();
		//确保trackInfo表的连续性
		trackInfoMapper.update(null,new LambdaUpdateWrapper<TrackInfo>()
				.eq(TrackInfo::getAlbumId,albumId)
				.gt(TrackInfo::getOrderNum,orderNum)
				.setSql("order_num = order_num -1"));


		//更新album_info表中数据
		AlbumInfo albumInfo = albumInfoMapper.selectOne(new LambdaQueryWrapper<AlbumInfo>()
				.eq(AlbumInfo::getId, albumId)
				.select(AlbumInfo::getIncludeTrackCount,AlbumInfo::getId));
		albumInfo.setIncludeTrackCount(albumInfo.getIncludeTrackCount()-1);
		albumInfoMapper.updateById(albumInfo);
		//删除声音所对应的统计数据
		trackStatMapper.delete(new LambdaQueryWrapper<TrackStat>()
				.eq(TrackStat::getTrackId,id));
		//删除点播平台的音频
		vodService.deleteMedia(trackInfo.getMediaFileId());

		//删除track_info表中记录
		trackInfoMapper.deleteById(id);
	}

	/**
	 * 查询专辑声音分页列表
	 * @param userId
	 * @param albumId
	 * @param albumTrackListVoPage
	 * @return
	 */
	@Override
	public Page<AlbumTrackListVo> findAlbumTrackPage(Long userId, Long albumId, Page<AlbumTrackListVo> albumTrackListVoPage) {

		return null;
	}

}

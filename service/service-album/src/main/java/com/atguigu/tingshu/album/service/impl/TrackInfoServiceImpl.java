package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.atguigu.tingshu.album.config.VodConstantProperties;
import com.atguigu.tingshu.album.mapper.AlbumInfoMapper;
import com.atguigu.tingshu.album.mapper.AlbumStatMapper;
import com.atguigu.tingshu.album.mapper.TrackInfoMapper;
import com.atguigu.tingshu.album.mapper.TrackStatMapper;
import com.atguigu.tingshu.album.service.AuditService;
import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.AlbumStat;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.album.TrackStat;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.album.*;
import com.atguigu.tingshu.vo.user.UserInfoVo;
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
import java.util.*;
import java.util.stream.Collectors;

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

	@Autowired
	private UserFeignClient userFeignClient;
    @Autowired
    private AlbumStatMapper albumStatMapper;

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

		//1. 查询专辑下的所有声音
		albumTrackListVoPage = trackInfoMapper.getAlbumTrackInfo(albumTrackListVoPage,albumId);

		//2. 获取专辑的基础信息
		AlbumInfo albumInfo = albumInfoMapper.selectById(albumId);
			//当前专辑的付费类型
				String payType = albumInfo.getPayType();
		//
		Integer tracksForFree = albumInfo.getTracksForFree();

		//3. 判断用户登录状态
		if (userId == null){ //用户未登录
			//3.1 未登录，判断专辑付费类型
			if (SystemConstant.ALBUM_PAY_TYPE_VIPFREE.equals(payType)
					||SystemConstant.ALBUM_PAY_TYPE_REQUIRE.equals(payType)){  //VIP免费/专辑付费
				//过滤掉免费的拼音，将其余音频锁订
				albumTrackListVoPage.getRecords()
						.stream()
						.filter(albumTrackListVo -> albumTrackListVo.getOrderNum() > tracksForFree)
						.forEach(albumTrackListVo -> albumTrackListVo.setIsShowPaidMark(true));
			}else if (SystemConstant.ALBUM_PAY_TYPE_FREE.equals(payType)){
				//专辑免费
				albumTrackListVoPage.getRecords()
						.stream()
						.filter(albumTrackListVo -> albumTrackListVo.getOrderNum() > tracksForFree)
						.forEach(albumTrackListVo -> albumTrackListVo.setIsShowPaidMark(false));
			}
		}else {
			//3.4 登录，
			//3.4.1 远程调用获取用户信息，判断是否为VIP
			UserInfoVo userInfoVo = userFeignClient.getUserInfoVo(userId).getData();
			Assert.notNull(userInfoVo,"当前{}号用户信息不存在",userId);
			//判断VIP状态
			Boolean isVIP = false;
			if (userInfoVo.getIsVip().intValue() == 1 && userInfoVo.getVipExpireTime().after(new Date())){ //当前用户是VIP且VIP未过期
				isVIP = true;
			}
			Boolean needCheck = false;
			//3.4.2 判断是否需要检查购买情况
			//3.4.2.1 专辑=VIP免费并且用户为普通用户
			if (SystemConstant.ALBUM_PAY_TYPE_VIPFREE.equals(payType) && !isVIP){
				needCheck = true;
			}
			//3.4.2.2 专辑=付费并且用户为任何人
			if (SystemConstant.ALBUM_PAY_TYPE_REQUIRE.equals(payType)){
				needCheck = true;
			}

			//3.4.3 如需检查
			//3.4.3.1 提取本页中需要检查的声音ID（排除试听的）
			if (needCheck){
				List<Long> needCheckTrackIds = albumTrackListVoPage.getRecords()
						.stream()
						.filter(albumTrackListVo -> albumTrackListVo.getOrderNum() > tracksForFree)
						.map(AlbumTrackListVo::getTrackId)
						.collect(Collectors.toList());
				//3.4.3.2 远程调用用户服务检查购买情况
				Map<Long, Integer> map = userFeignClient.userIsPaidTrack(userId, albumId, needCheckTrackIds).getData();
				Assert.notNull(map,"用户服务检查购买情况失败，用户id:{},专辑id:{}",userId,albumId);

				albumTrackListVoPage.getRecords().stream()
						.filter(albumTrackListVo -> albumTrackListVo.getOrderNum() > tracksForFree)
						.forEach(albumTrackListVo -> {
							if (map.get(albumTrackListVo.getTrackId()).intValue() == 0){
								albumTrackListVo.setIsShowPaidMark(true);
							}
						});
			}

		}

		return albumTrackListVoPage;
	}

	/**
	 * 更新声音统计数值
	 * 注意：如果声音被播放，被评论 所属专辑也需要更新统计数值
	 * @param trackStatMqVo
	 */
    @Override
	@Transactional(rollbackFor = Exception.class)
    public void updateStat(TrackStatMqVo trackStatMqVo) {
		//更新音频的统计数据
		trackStatMapper.update(null,new LambdaUpdateWrapper<TrackStat>()
				.eq(TrackStat::getTrackId,trackStatMqVo.getTrackId())
				.eq(TrackStat::getStatType,trackStatMqVo.getStatType())
				.setSql("stat_num = stat_num + " + trackStatMqVo.getCount()));

		//音频对应专辑的统计数据也需要进行更新
		//判断当前音频是统计的播放量还是评价量
		if (SystemConstant.TRACK_STAT_PLAY.equals(trackStatMqVo.getStatType())){
			//音频所属专辑需要更新播放量
			albumStatMapper.update(null,new LambdaUpdateWrapper<AlbumStat>()
					.eq(AlbumStat::getAlbumId,trackStatMqVo.getAlbumId())
					.eq(AlbumStat::getStatType,SystemConstant.ALBUM_STAT_PLAY)
					.setSql("stat_num = stat_num + " + trackStatMqVo.getCount()));
		}

		if (SystemConstant.TRACK_STAT_COMMENT.equals(trackStatMqVo.getStatType())){
			albumStatMapper.update(null,new LambdaUpdateWrapper<AlbumStat>()
					.eq(AlbumStat::getAlbumId,trackStatMqVo.getAlbumId())
					.eq(AlbumStat::getStatType,SystemConstant.ALBUM_STAT_COMMENT)
					.setSql("stat_num = stat_num + " + trackStatMqVo.getCount()));
		}


    }

	/**
	 * 获取声音统计信息
	 * @param trackId
	 * @return
	 */
    @Override
    public TrackStatVo getTrackStatVo(Long trackId) {
		 TrackStatVo trackStatVo = trackStatMapper.getTrackStatVo(trackId);
        return trackStatVo;
    }

	/**
	 * 基于当前选择购买起始声音得到分集购买列表
	 * @param trackId
	 * @param userId
	 * @return
	 */
    @Override
    public List<Map<String, Object>> findUserTrackPaidList(Long trackId, Long userId) {
		//数据准备
		List<Map<String,Object>> list = new ArrayList<>();

        //1. 通过trackId查询TrackInfo记录，获取该声音在专辑中的序号(orderNum)和所属的ALbumId
		TrackInfo trackInfo = trackInfoMapper.selectById(trackId);
		Integer orderNum = trackInfo.getOrderNum();
		Long albumId = trackInfo.getAlbumId();

		//初筛出理论上可能购买的音频列表
		List<TrackInfo> trackInfoList = trackInfoMapper.selectList(new LambdaQueryWrapper<TrackInfo>()
				.ge(TrackInfo::getOrderNum, orderNum)
				.eq(TrackInfo::getAlbumId, albumId)
				.select(TrackInfo::getId));

		//远程调用获取用户已经购买的音频列表
		List<Long> PaidTrackIds = userFeignClient.findUserPaidTrackList(albumId).getData();

		//再筛选掉已经购买的音频列表
		if (CollUtil.isNotEmpty(PaidTrackIds)){
			 trackInfoList = trackInfoList.stream()
					.filter(track -> !PaidTrackIds.contains(track.getId()))
					.collect(Collectors.toList());
		}

		BigDecimal price = albumInfoMapper.selectById(albumId).getPrice();
		//构建本集选项，
		Map<String,Object> currMap = new HashMap<>();
		currMap.put("price",price);
		currMap.put("name","本集");
		currMap.put("trackCount",1);
		list.add(currMap);

		//获取当前可供购买的专辑下的所有音频的数量
		int size = trackInfoList.size();
		//可供选择的分集总数最多为6个，本集购买，后10集，后20集，后30集 。。。
		//每10集作为一个阶梯
		for (int i = 10; i <= 50 ; i += 10) {
			if (size > i){
				Map<String ,Object> map = new HashMap<>();
				map.put("price",price.multiply(BigDecimal.valueOf(i)));
				map.put("name","后" + i + "集");
				map.put("trackCount",i);
				list.add(map);
			}else {
				Map<String, Object> map = new HashMap<>();
				map.put("name", "全集(" + size + "集）");
				map.put("price", price.multiply(BigDecimal.valueOf(size)));
				map.put("trackCount", size);
				list.add(map);
				break;
			}
		}

		return list;
    }

	/**
	 * 根据声音ID+声音数量获取下单付费声音列表
	 * @param userId
	 * @param trackId
	 * @param trackCount
	 * @return
	 */
	@Override
	public List<TrackInfo> findPaidTrackInfoList(Long userId, Long trackId, Integer trackCount) {
		//通过trackId查询声音所属专辑和在专辑中的顺序
		TrackInfo trackInfo = trackInfoMapper.selectById(trackId);
		Integer orderNum = trackInfo.getOrderNum();
		Long albumId = trackInfo.getAlbumId();

		//通过远程调用获取当前用户所有已经支付的声音ID集合，
		List<Long> PaidTrackIds = userFeignClient.findUserPaidTrackList(albumId).getData();


			List<TrackInfo> trackInfoList = trackInfoMapper.selectList(new LambdaQueryWrapper<TrackInfo>()
					.eq(TrackInfo::getAlbumId, albumId)
					.ge(TrackInfo::getOrderNum, orderNum)
					.notIn(CollUtil.isNotEmpty(PaidTrackIds),TrackInfo::getId, PaidTrackIds)
					.orderByAsc(TrackInfo::getOrderNum)
					.last("limit" + " " + trackCount)
					.select(TrackInfo::getId,
							TrackInfo::getTrackTitle,
							TrackInfo::getCoverUrl,
							TrackInfo::getAlbumId));

		return trackInfoList;
	}

}

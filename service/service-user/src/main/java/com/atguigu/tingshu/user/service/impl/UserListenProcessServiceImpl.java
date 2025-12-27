package com.atguigu.tingshu.user.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.atguigu.tingshu.common.rabbit.service.RabbitService;
import com.atguigu.tingshu.common.util.MongoUtil;
import com.atguigu.tingshu.model.user.UserListenProcess;
import com.atguigu.tingshu.user.service.UserListenProcessService;
import com.atguigu.tingshu.vo.album.TrackStatMqVo;
import com.atguigu.tingshu.vo.user.UserListenProcessVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@SuppressWarnings({"all"})
public class UserListenProcessServiceImpl implements UserListenProcessService {

	@Autowired
	private MongoTemplate mongoTemplate;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RabbitService rabbitService;

    /**
     * 查询当前用户指定声音播放进度
     * @param trackId
     * @param userId
     * @return
     */
    @Override
    public BigDecimal getTrackBreakSecond(String trackId,Long userId) {
        //构建查询条件
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId).and("trackId").is(trackId));
        //获取要查询的集合
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.USER_LISTEN_PROCESS, userId);
        //执行查询
        UserListenProcess userListenProcess = mongoTemplate.findOne(query, UserListenProcess.class, collectionName);
        if (userListenProcess != null) {
            return userListenProcess.getBreakSecond();
        }
        return new BigDecimal(0.00);
    }

    /**
     * 更新音频播放进度
     * @param userId
     * @param userListenProcessVo
     */
    @Override
    public void updateListenProcess(Long userId, UserListenProcessVo userListenProcessVo) {
        Long albumId = userListenProcessVo.getAlbumId();
        BigDecimal breakSecond = userListenProcessVo.getBreakSecond().setScale(0, RoundingMode.HALF_UP);
        Long trackId = userListenProcessVo.getTrackId();
        //先从mongo中查询是否有这个用户对应音频的播放记录
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId).and("trackId").is(trackId));
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.USER_LISTEN_PROCESS, userId);
        UserListenProcess listenProcess = mongoTemplate.findOne(query, UserListenProcess.class, collectionName);

        //若为空则插入，反之更新
        if (listenProcess == null){
            listenProcess = new UserListenProcess();
            listenProcess.setUserId(userId);
            listenProcess.setTrackId(trackId);
            listenProcess.setBreakSecond(breakSecond);
            listenProcess.setAlbumId(albumId);
            listenProcess.setCreateTime(new Date());
            listenProcess.setUpdateTime(new Date());
        }else {
            listenProcess.setBreakSecond(breakSecond);
            listenProcess.setUpdateTime(new Date());
        }

        //更新mongo中的数据
        mongoTemplate.save(listenProcess,collectionName);

        //通过mq异步更新音频的播放次数
        //为确保幂等：若一个用户在单日内连续播放单个音频，在一天内只记录一次播放量
        //这个情况只能通过redis的setNX命令确保幂等
        String playStatNumKey = RedisConstant.USER_TRACK_REPEAT_STAT_PREFIX
                + userId + "_" + albumId + "_" + trackId;
        //每日首次播放时到当日24是的时间差作为过期时间
        long ttl = DateUtil.endOfDay(new Date()).getTime() - System.currentTimeMillis();
        Boolean ifAbsent = redisTemplate.opsForValue().setIfAbsent(playStatNumKey, "", ttl, TimeUnit.MICROSECONDS);

        //若是首次播放，则通过mq异步方式为当前音频加一次播放量
        if (ifAbsent){
            TrackStatMqVo trackStatMqVo = new TrackStatMqVo();
            trackStatMqVo.setBusinessNo(IdUtil.randomUUID());
            trackStatMqVo.setAlbumId(albumId);
            trackStatMqVo.setTrackId(trackId);
            trackStatMqVo.setStatType(SystemConstant.TRACK_STAT_PLAY);
            trackStatMqVo.setCount(1);

            //mq发送消息
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_TRACK,
                    MqConst.ROUTING_TRACK_STAT_UPDATE,
                    trackStatMqVo);
        }
    }

    /**
     * 获取用户最近一次播放记录
     * @param userId
     * @return
     */
    @Override
    public Map<String, Long> getLatelyTrack(Long userId) {
        Map<String,Long> map = new HashMap<>();
        //构建查询条件
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId));
        query.with(PageRequest.of(0,1, Sort.Direction.DESC,"updateTime"));
        //查询的集合
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.USER_LISTEN_PROCESS, userId);
        UserListenProcess listenProcess = mongoTemplate.findOne(query, UserListenProcess.class, collectionName);
        if (listenProcess != null) {
            map.put("trackId", listenProcess.getTrackId());
            map.put("albumId", listenProcess.getAlbumId());
            return map;
        }
        return null;
    }
}

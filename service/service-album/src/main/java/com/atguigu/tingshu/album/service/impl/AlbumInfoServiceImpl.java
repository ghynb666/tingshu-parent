package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.mapper.*;
import com.atguigu.tingshu.album.service.AlbumInfoService;
import com.atguigu.tingshu.album.service.AuditService;
import com.atguigu.tingshu.common.annotation.GuiguCache;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.atguigu.tingshu.common.rabbit.service.RabbitService;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.*;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumAttributeValueVo;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.atguigu.tingshu.common.constant.SystemConstant.ALBUM_PAY_TYPE_REQUIRE;
import static com.atguigu.tingshu.common.constant.SystemConstant.ALBUM_PAY_TYPE_VIPFREE;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class AlbumInfoServiceImpl extends ServiceImpl<AlbumInfoMapper, AlbumInfo> implements AlbumInfoService {

	@Autowired
	private AlbumInfoMapper albumInfoMapper;

    @Autowired
    private BaseCategory1Mapper baseCategory1Mapper;

    @Autowired
    private BaseCategory2Mapper baseCategory2Mapper;

    @Autowired
    private BaseCategory3Mapper baseCategory3Mapper;

    @Autowired
    private BaseCategoryViewMapper baseCategoryViewMapper;

    @Autowired
    private BaseAttributeMapper baseAttributeMapper;

    @Autowired
    private AlbumAttributeValueMapper albumAttributeValueMapper;

    @Autowired
    private AlbumStatMapper albumStatMapper;

    @Autowired
    private TrackInfoMapper trackInfoMapper;

    @Autowired
    private AuditService auditService;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 获取
     * @return
     */
    @Override
    public List<JSONObject> getBaseCategoryList() {
        // 先获取已经封装好的分类总列表，该视图包含了所有层级的分类信息
        List<BaseCategoryView> baseCategoryViews = baseCategoryViewMapper.selectList(null);

        // 创建用于存储一级分类的集合
        List<JSONObject> list = new ArrayList<>();

        // 根据一级分类ID进行分组，将数据组织成Map结构：key为一级分类ID，value为该一级分类下的所有记录
        Map<Long, List<BaseCategoryView>> map1 = baseCategoryViews.stream()
                .collect(Collectors.groupingBy(BaseCategoryView::getCategory1Id));

        // 遍历一级分类分组结果，构建JSON对象表示每个一级分类及其子类
        for (Map.Entry<Long, List<BaseCategoryView>> entry1 : map1.entrySet()) {
            // 构建一级分类对应的JSON对象
            JSONObject jsonObject1 = new JSONObject();
            Long category1Id = entry1.getKey(); // 获取一级分类ID
            jsonObject1.put("categoryId", category1Id); // 存入一级分类ID
            // 由于同一组内所有记录的一级分类名称相同，取第一条即可
            String category1Name = entry1.getValue().get(0).getCategory1Name();
            jsonObject1.put("categoryName", category1Name); // 存入一级分类名称

            // 处理二级分类：对当前一级分类下的所有记录按二级分类ID再次分组
            Map<Long, List<BaseCategoryView>> map2 = entry1.getValue().stream()
                    .collect(Collectors.groupingBy(BaseCategoryView::getCategory2Id));
            List<JSONObject> list2 = new ArrayList<>(); // 用于保存当前一级分类的所有二级分类

            // 遍历二级分类分组结果，构建JSON对象表示每个二级分类及其子类
            for (Map.Entry<Long, List<BaseCategoryView>> entry2 : map2.entrySet()) {
                JSONObject jsonObject2 = new JSONObject();
                Long category2Id = entry2.getKey(); // 获取二级分类ID
                jsonObject2.put("categoryId", category2Id); // 存入二级分类ID
                // 同一组内所有记录的二级分类名称相同，取第一条即可
                String category2Name = entry2.getValue().get(0).getCategory2Name();
                jsonObject2.put("categoryName", category2Name); // 存入二级分类名称

                // 处理三级分类：对当前二级分类下的所有记录按三级分类ID再次分组
                Map<Long, List<BaseCategoryView>> map3 = entry2.getValue().stream()
                        .collect(Collectors.groupingBy(BaseCategoryView::getCategory3Id));
                List<JSONObject> list3 = new ArrayList<>(); // 用于保存当前二级分类的所有三级分类

                // 遍历三级分类分组结果，构建JSON对象表示每个三级分类
                for (Map.Entry<Long, List<BaseCategoryView>> entry3 : map3.entrySet()) {
                    JSONObject jsonObject3 = new JSONObject();
                    Long category3Id = entry3.getKey(); // 获取三级分类ID
                    jsonObject3.put("categoryId", category3Id); // 存入三级分类ID
                    // 同一组内所有记录的三级分类名称相同，取第一条即可
                    String category3Name = entry3.getValue().get(0).getCategory3Name();
                    jsonObject3.put("categoryName", category3Name); // 存入三级分类名称
                    list3.add(jsonObject3); // 将三级分类加入其父级的子类列表中
                }

                jsonObject2.put("categoryChild", list3); // 将三级分类列表放入二级分类对象中
                list2.add(jsonObject2); // 将二级分类加入其父级的子类列表中
            }

            jsonObject1.put("categoryChild", list2); // 将二级分类列表放入一级分类对象中
            list.add(jsonObject1); // 将一级分类加入最终返回的结果集中
        }

        return list; // 返回完整的分类树形结构列表
    }

    /**
     * 根据一级分类Id获取分类属性以及属性值（标签名，标签值）
     * @param category1Id
     * @return
     */
    @Override
    @GuiguCache(prefix="category:baseAttribute:") //将该方法执行查库结果放入缓存，采用分布式锁杜绝缓存击穿
    public List<BaseAttribute> findAttribute(Long category1Id) {
       List<BaseAttribute> baseAttributeList = baseAttributeMapper.selectAttributesWithValues(category1Id);
        return baseAttributeList;
    }

    /**
     * 新增专辑
     * @param albumInfo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAlbumInfo(AlbumInfoVo albumInfoVo, Long userId) {
        AlbumInfo albumInfo = BeanUtil.copyProperties(albumInfoVo, AlbumInfo.class);
        albumInfo.setUserId(userId);
        //当时VIP免费或者付费专辑时，存在专辑试听数量
        if (ALBUM_PAY_TYPE_VIPFREE.equals(albumInfoVo.getPayType())||ALBUM_PAY_TYPE_REQUIRE.equals(albumInfoVo.getPayType())) {
            albumInfo.setTracksForFree(5);
        }
        albumInfo.setStatus(SystemConstant.ALBUM_STATUS_NO_PASS);

        albumInfoMapper.insert(albumInfo);
        //保存专辑与专辑属性关系表
        List<AlbumAttributeValueVo> albumAttributeValueVoList = albumInfoVo.getAlbumAttributeValueVoList();
        if (CollUtil.isNotEmpty(albumAttributeValueVoList)){
            for (AlbumAttributeValueVo albumAttributeValueVo : albumAttributeValueVoList) {
                AlbumAttributeValue albumAttributeValue = BeanUtil.copyProperties(albumAttributeValueVo, AlbumAttributeValue.class);
                albumAttributeValue.setAlbumId(albumInfo.getId());
                albumAttributeValueMapper.insert(albumAttributeValue);
            }
        }

        //初始化专辑的数据
        this.saveAlbumStat(albumInfo.getId(), SystemConstant.ALBUM_STAT_PLAY,0);
        this.saveAlbumStat(albumInfo.getId(),SystemConstant.ALBUM_STAT_SUBSCRIBE,0);
        this.saveAlbumStat(albumInfo.getId(),SystemConstant.ALBUM_STAT_BUY,0);
        this.saveAlbumStat(albumInfo.getId(),SystemConstant.ALBUM_STAT_COMMENT,0);

        //对提交的专辑的标题，简介进行文本审核
        String text = albumInfoVo.getAlbumTitle() + albumInfoVo.getAlbumIntro();
        String suggestion = auditService.textModeration(text);
        if ("pass".equals(suggestion)) {
            albumInfo.setStatus(SystemConstant.ALBUM_STATUS_PASS);
            // es的新增，通过mq异步
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_ALBUM,
                    MqConst.ROUTING_ALBUM_UPPER,
                    albumInfo.getId());
        }else if ("review".equals(suggestion)) {
            albumInfo.setStatus(SystemConstant.ALBUM_STATUS_NEED_REVIEW);
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_ALBUM,
                    MqConst.ROUTING_ALBUM_LOWER,
                    albumInfo.getId());
        }else if ("block".equals(suggestion)){
            albumInfo.setStatus(SystemConstant.ALBUM_STATUS_NO_PASS);
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_ALBUM,
                    MqConst.ROUTING_ALBUM_LOWER,
                    albumInfo.getId());
        }
        albumInfoMapper.updateById(albumInfo);
    }

    /**
     * 当前用户专辑分页查询
     * @param albumInfoVoPage
     * @param userId
     * @param albumInfoQuery
     * @return
     */
    @Override
    public Page<AlbumListVo> findUserAlbumPage(Page<AlbumListVo> albumInfoVoPage, Long userId, AlbumInfoQuery albumInfoQuery) {
        albumInfoQuery.setUserId(userId);
        return albumInfoMapper.findUserAlbumPage(albumInfoVoPage,albumInfoQuery);
    }

    /**
     * 根据ID删除专辑
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeAlbumInfo(Long id) {
        //需要判断专辑下是否存在声音，若存在声音，无法删除专辑
        Long count = trackInfoMapper.selectCount(new LambdaQueryWrapper<TrackInfo>()
                .eq(TrackInfo::getAlbumId, id));
        if (count > 0) {
            throw new GuiguException(500,"当前专辑下存在音频，无法删除");
        }
        //逻辑删除专辑信息
        albumInfoMapper.deleteById(id);
        //逻辑删除专辑与属性值关系表中数据
        albumAttributeValueMapper.delete(new LambdaQueryWrapper<AlbumAttributeValue>()
                .eq(AlbumAttributeValue::getAlbumId, id));
        //逻辑删除专辑的数量统计表中数据
        albumStatMapper.delete(new LambdaQueryWrapper<AlbumStat>()
                .eq(AlbumStat::getAlbumId, id));
        // 通过mq异步将专辑从es中删除
        rabbitService.sendMessage(
                MqConst.EXCHANGE_ALBUM,
                MqConst.ROUTING_ALBUM_LOWER,
                id
        );
    }

    /**
     * 修改专辑
     * @param id
     * @param albumInfoVo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAlbumInfo(Long id, AlbumInfo albumInfo) {
        albumInfo.setUserId(AuthContextHolder.getUserId());
        //修改专辑与专辑属性关系表中的数据
        //先删除对应专辑属性值集合数据
        albumAttributeValueMapper.delete(new LambdaQueryWrapper<AlbumAttributeValue>()
                .eq(AlbumAttributeValue::getAlbumId, id));
        //再插入对应专辑属性值集合数据
        List<AlbumAttributeValue> albumAttributeValueVoList = albumInfo.getAlbumAttributeValueVoList();
        albumAttributeValueVoList.forEach(albumAttributeValueVo -> {
            albumAttributeValueVo.setAlbumId(id);
            albumAttributeValueMapper.insert(albumAttributeValueVo);
        });

        //对提交的专辑的标题，简介进行文本审核
        String text = albumInfo.getAlbumTitle() + albumInfo.getAlbumIntro();
        String suggestion = auditService.textModeration(text);
        if ("pass".equals(suggestion)) {
            albumInfo.setStatus(SystemConstant.ALBUM_STATUS_PASS);
            // es的新增，通过mq异步
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_ALBUM,
                    MqConst.ROUTING_ALBUM_UPPER,
                    albumInfo.getId()
            );
        }else if ("review".equals(suggestion)) {
            albumInfo.setStatus(SystemConstant.ALBUM_STATUS_NEED_REVIEW);
            // 通过mq从es中删除
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_ALBUM,
                    MqConst.ROUTING_ALBUM_LOWER,
                    albumInfo.getId()
            );
        }else if ("block".equals(suggestion)){
            albumInfo.setStatus(SystemConstant.ALBUM_STATUS_NO_PASS);
            // 通过mq从es中删除
            rabbitService.sendMessage(
                    MqConst.EXCHANGE_ALBUM,
                    MqConst.ROUTING_ALBUM_LOWER,
                    albumInfo.getId()
            );
        }
        albumInfoMapper.updateById(albumInfo);
    }

    /**
     * 根据ID查询专辑信息
     * @param id
     * @return
     */
    @Override
    public AlbumInfo getAlbumInfo(Long id) {
        try {
            //1. 先查缓存
            //1.1 缓存命中直接返回，
            String dataKey = RedisConstant.ALBUM_INFO_PREFIX + id;
            AlbumInfo albumInfoCache = (AlbumInfo) redisTemplate.opsForValue().get(dataKey);
            if (albumInfoCache != null) {
                return albumInfoCache;
            }
            //2.未命中，请求尝试获取分布式锁
            String redissonKey = dataKey + RedisConstant.CACHE_LOCK_SUFFIX;
            RLock lock = redissonClient.getLock(redissonKey);
            boolean isFlag = lock.tryLock();
            //2.1 获取锁成功，查询数据库，随后将数据写入缓存当中，执行完成之后释放锁，返回数据
            if (isFlag){
                try {
                    AlbumInfo albumInfoFromDB = this.getAlbumInfoFromDB(id);

                    //将取到的结果写入缓存
                    //为了防止缓存雪崩，给新增至缓存的数据的过期时间增加随机值
                    int ttl = RandomUtil.randomInt(100, 600);
                    redisTemplate.opsForValue().set(
                            dataKey,
                            albumInfoFromDB,
                            RedisConstant.ALBUM_TIMEOUT + ttl,
                            TimeUnit.SECONDS);

                    return albumInfoFromDB;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }finally {
                    //释放锁
                    lock.unlock();
                }
            }else {
                return this.getAlbumInfo(id);
            }
        } catch (Exception e) {
            log.error("专辑服务获取专辑信息失败，发生异常,{}",e);
            return this.getAlbumInfo(id);
        }
    }


    /**
     * 根据ID查询专辑信息
     * @param id
     * @return
     */
    @Override
    @GuiguCache(prefix = RedisConstant.ALBUM_INFO_PREFIX)
    public AlbumInfo getAlbumInfoFromDB(Long id) {
        AlbumInfo albumInfo = albumInfoMapper.selectById(id);
        if (albumInfo == null) {
            throw new GuiguException(500,"当前专辑不存在");
        }
        //查询专辑属性值集合
        List<AlbumAttributeValue> albumAttributeValueList = albumAttributeValueMapper.selectList(new LambdaQueryWrapper<AlbumAttributeValue>()
                .eq(AlbumAttributeValue::getAlbumId, id));
        if (CollUtil.isNotEmpty(albumAttributeValueList)) {
            albumInfo.setAlbumAttributeValueVoList(albumAttributeValueList);
        }
        return albumInfo;
    }

    /**
     * 获取用户专辑列表
     * @param userId
     * @return
     */
    @Override
    public List<AlbumInfo> findUserAllAlbumList(Long userId) {
        List<AlbumInfo> albumInfos = albumInfoMapper.selectList(new LambdaQueryWrapper<AlbumInfo>()
                .eq(AlbumInfo::getUserId, userId)
                .eq(AlbumInfo::getStatus, SystemConstant.ALBUM_STATUS_PASS)
                .select(AlbumInfo::getId, AlbumInfo::getAlbumTitle)
                .orderByAsc(AlbumInfo::getId)
                .last("limit 200"));

        return albumInfos;
    }

    /**
     * 根据专辑ID获取专辑统计信息
     * @param albumId
     * @return
     */
    @Override
    public AlbumStatVo getAlbumStatVo(Long albumId) {
        return albumInfoMapper.getAlbumStatVo(albumId);
    }

    /**
     *
     * 保存专辑对应的统计数据
     * @param albumId
     * @param statType
     * @param statNum
     */
    public void saveAlbumStat(Long albumId, String statType, Integer statNum) {
        AlbumStat albumStat = new AlbumStat();
        albumStat.setAlbumId(albumId);
        albumStat.setStatType(statType);
        albumStat.setStatNum(statNum);
        albumStatMapper.insert(albumStat);
    }
}

package com.atguigu.tingshu.search.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.LongTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.LongTermsBucket;
import co.elastic.clients.elasticsearch._types.aggregations.TopHitsAggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggest;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import co.elastic.clients.json.JsonData;
import com.alibaba.fastjson.JSON;
import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.album.impl.AlbumDegradeFeignClient;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.model.album.*;
import com.atguigu.tingshu.model.search.AlbumInfoIndex;
import com.atguigu.tingshu.model.search.AttributeValueIndex;
import com.atguigu.tingshu.model.search.SuggestIndex;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.query.search.AlbumIndexQuery;
import com.atguigu.tingshu.search.repository.AlbumInfoIndexRepository;
import com.atguigu.tingshu.search.repository.SuggestIndexRepository;
import com.atguigu.tingshu.search.service.SearchService;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.search.AlbumInfoIndexVo;
import com.atguigu.tingshu.vo.search.AlbumSearchResponseVo;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.suggest.Completion;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Slf4j
@Service
@SuppressWarnings({"all"})
public class SearchServiceImpl implements SearchService {

    @Autowired
    private AlbumInfoIndexRepository albumInfoIndexRepository;

    @Autowired
    private SuggestIndexRepository suggestIndexRepository;

    @Autowired
    private AlbumFeignClient albumFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private Executor threadPoolTaskExecutor;

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Autowired
    private RedissonClient redissonClient;


    @Autowired
    private RedisTemplate redisTemplate;

    private static final String INDEX_NAME = "albuminfo";
    private static final String SUGGEST_INDEX = "suggestinfo";
    /**
     * 下架专辑
     * @param albumId
     */
    @Override
    public void lowerAlbum(Long albumId) {
        albumInfoIndexRepository.deleteById(albumId);
    }

    /**
     * 上架专辑
     * @param albumId
     */
    @Override
    public void upperAlbum(Long albumId) {
        AlbumInfoIndex albumInfoIndex = new AlbumInfoIndex();
        //远程调用专辑服务获取专辑的基本信息
        CompletableFuture<AlbumInfo> albumInfoCompletableFuture = CompletableFuture.supplyAsync(() -> {
            AlbumInfo albumInfo = albumFeignClient.getAlbumInfo(albumId).getData();
            Assert.notNull(albumInfo, "专辑:{}不存在", albumId);
            BeanUtil.copyProperties(albumInfo, albumInfoIndex);

            List<AlbumAttributeValue> albumAttributeValueVoList = albumInfo.getAlbumAttributeValueVoList();

            if (CollUtil.isNotEmpty(albumAttributeValueVoList)) {
                List<AttributeValueIndex> attributeValueIndexList = albumAttributeValueVoList.stream()
                        .map(albumAttributeValue -> BeanUtil.copyProperties(albumAttributeValue, AttributeValueIndex.class))
                        .collect(Collectors.toList());
                albumInfoIndex.setAttributeValueIndexList(attributeValueIndexList);
            }
            return albumInfo;
        }, threadPoolTaskExecutor);


        //远程调用专辑服务，根据三级分类获取分类视图
        CompletableFuture<Void> thenAcceptAsyncSetCategoryView = albumInfoCompletableFuture.thenAcceptAsync(albumInfo -> {
            BaseCategoryView baseCategoryView = albumFeignClient.getCategoryView(albumInfo.getCategory3Id()).getData();
            Assert.notNull(baseCategoryView, "分类：{}不存在", albumInfoIndex.getCategory3Id());
            albumInfoIndex.setCategory2Id(baseCategoryView.getCategory2Id());
            albumInfoIndex.setCategory1Id(baseCategoryView.getCategory1Id());
        }, threadPoolTaskExecutor);


        //远程调用用户服务，获取用户的基本信息
        CompletableFuture<Void> thenAcceptAsyncSetUserInfo = albumInfoCompletableFuture.thenAcceptAsync(albumInfo -> {
            UserInfoVo userInfoVo = userFeignClient.getUserInfoVo(albumInfo.getUserId()).getData();
            Assert.notNull(userInfoVo, "用户基本信息,{}不存在", userInfoVo.getId());
            albumInfoIndex.setAnnouncerName(userInfoVo.getNickname());
        }, threadPoolTaskExecutor);


        //统计的数值随机生成
        CompletableFuture<Void> runAsyncSetStat = CompletableFuture.runAsync(() -> {
            int playStatNum = RandomUtil.randomInt(1000, 2000);
            albumInfoIndex.setPlayStatNum(playStatNum);

            int subscribeStatNum = RandomUtil.randomInt(800, 1000);
            albumInfoIndex.setSubscribeStatNum(subscribeStatNum);

            int buyStatNum = RandomUtil.randomInt(100, 500);
            albumInfoIndex.setBuyStatNum(buyStatNum);

            int commentStatNum = RandomUtil.randomInt(500, 1000);
            albumInfoIndex.setCommentStatNum(commentStatNum);

            //计算热度
            BigDecimal bigDecimal1 = new BigDecimal("0.1").multiply(new BigDecimal(playStatNum));
            BigDecimal bigDecimal2 = new BigDecimal("0.2").multiply(new BigDecimal(subscribeStatNum));
            BigDecimal bigDecimal3 = new BigDecimal("0.3").multiply(new BigDecimal(buyStatNum));
            BigDecimal bigDecimal4 = new BigDecimal("0.4").multiply(new BigDecimal(commentStatNum));
            albumInfoIndex.setHotScore(bigDecimal1.add(bigDecimal2).add(bigDecimal3).add(bigDecimal4).doubleValue());
        }, threadPoolTaskExecutor);

        CompletableFuture.allOf(
                albumInfoCompletableFuture,
                thenAcceptAsyncSetCategoryView,
                thenAcceptAsyncSetUserInfo,
                runAsyncSetStat
        ).orTimeout(1, TimeUnit.SECONDS).join();

        albumInfoIndexRepository.save(albumInfoIndex);

        //向关键词索引库中添加数据
        this.saveSuggestIndex(albumInfoIndex);

        //讲新增的专辑加入到布隆过滤器中
        RBloomFilter<Long> bloomFilter = redissonClient.getBloomFilter(RedisConstant.ALBUM_BLOOM_FILTER);
        bloomFilter.add(albumId);
    }

    /**
     * 站内搜索
     * @param albumIndexQuery
     * @return
     */
    @Override
    public AlbumSearchResponseVo search(AlbumIndexQuery albumIndexQuery) {
        try {
            //1.构建DSL语句，基于查询条件构建检索请求对象
            SearchRequest searchRequest = this.buildDSL(albumIndexQuery);
            System.err.println("本地检索DSL:");
            System.out.println(searchRequest);
            //2. 执行索引库的检索
            SearchResponse<AlbumInfoIndex> searchResponse = elasticsearchClient.search(searchRequest, AlbumInfoIndex.class);
            //3.解析ES检索结果
            return this.parseResult(searchResponse,albumIndexQuery);
        } catch (IOException e) {
            log.error("站内搜索异常:{}",e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 构建DSL语句请求对象
     * @param albumIndexQuery
     * @return
     */
    @Override
    public SearchRequest buildDSL(AlbumIndexQuery albumIndexQuery) {
        //1. 创建检索请求构建器对象
        SearchRequest.Builder builder = new SearchRequest.Builder();
        //2. 分别给DSL语句设置查询条件，分页，高亮，排序，过滤，请求参数
        //  2.1 设置请求路径中检索:索引库名称
        builder.index(INDEX_NAME);
        //2.2 设置请求体参数中"query"查询条件
        String keyword = albumIndexQuery.getKeyword();
        //2.2.1 创建组合三大查询条件bool查询对象
        BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
        //2.2.2 设置查询条件-关键字(全文查询专辑标题)
        if (StrUtil.isNotBlank(keyword)){
            boolQueryBuilder.must(m->m.match(m1->m1.field("albumTitle").query(keyword)));
        }
        //2.2.3 设置查询条件-专辑分类
        Long category3Id = albumIndexQuery.getCategory3Id();
        if (category3Id != null) {
            boolQueryBuilder.filter(f -> f.term(t -> t.field("category3Id").value(category3Id)));
        }
        Long category2Id = albumIndexQuery.getCategory2Id();
        if (category2Id != null) {
            boolQueryBuilder.filter(f -> f.term(t -> t.field("category2Id").value(category2Id)));
        }
        Long category1Id = albumIndexQuery.getCategory1Id();
        if (category1Id != null) {
            boolQueryBuilder.filter(f -> f.term(t -> t.field("category1Id").value(category1Id)));
        }
        //2.2.4 设置过滤条件-标签 可能提交多个标签 （一组标签条件形式=标签ID:标签值ID）
        List<String> attributeList = albumIndexQuery.getAttributeList();
        if (attributeList != null && attributeList.size() > 0) {
            for (String attribute : attributeList) {
                //2.2.4.1 每循环一次设置一组标签条件
                String[] split = attribute.split(":");
                if (split.length == 2) {
                    boolQueryBuilder.filter(f -> f.nested(
                            n -> n.path("attributeValueIndexList")
                                    .query(q -> q.bool(
                                            b -> b.must(m -> m.term(t -> t.field("attributeValueIndexList.attributeId").value(split[0])))
                                                    .must(m -> m.term(t -> t.field("attributeValueIndexList.valueId").value(split[1])))
                                    ))
                    ));
                }
            }
        }
        builder.query(boolQueryBuilder.build()._toQuery());
        //2.3 设置请求体中的分页数据from和size
        Integer pageNo = albumIndexQuery.getPageNo();
        Integer pageSize = albumIndexQuery.getPageSize();
        int from = (pageNo - 1) * pageSize;
        builder.from(from).size(pageSize);
        //2.4 设置请求体参数中的排序sort
        String order = albumIndexQuery.getOrder();
        //2.4.1 获取前端提交的排序参数取值 形式[1,2,3]:[desc,asc]
        if (StrUtil.isNotBlank(order)) {
            String[] split = order.split(":");
            if (split.length == 2&&split != null) {
                //2.4.2 获取排序字段
                String sortField = "";
                switch (split[0]) {
                    case "1":
                        sortField = "hotScore";
                        break;
                    case "2":
                        sortField = "playStatNum";
                        break;
                    case "3":
                        sortField = "createTime";
                        break;
                }
                //2.4.3 获取排序方式
                String orderDes = split[1];
                String finalSortField = sortField;
                builder.sort(s -> s.field(f -> f.field(finalSortField).order("asc".equals(orderDes) ? SortOrder.Asc : SortOrder.Desc)));
            }
        }
        //2.5 设置请求体参数中的高亮highlight
        if (StrUtil.isNotBlank(keyword)){
            builder.highlight(h->h.fields("albumTitle",h1->h1.preTags("<font style='color:red'>").postTags("</font>")));
        }
        //2.6 设置请求体参数中的_source指定要查询的字段
        builder.source(s -> s.filter(f -> f.includes("id", "albumTitle", "albumIntro", "coverUrl", "includeTrackCount", "playStatNum", "createTime", "payType")));

        //3. 返回构建好的请求对象
        return builder.build();
    }

    /**
     * 解析ES检索结果
     * @param searchResponse
     * @param albumIndexQuery
     * @return
     */
    @Override
    public AlbumSearchResponseVo parseResult(SearchResponse<AlbumInfoIndex> searchResponse, AlbumIndexQuery albumIndexQuery) {
        AlbumSearchResponseVo albumSearchResponseVo = new AlbumSearchResponseVo();
        Integer pageSize = albumIndexQuery.getPageSize();
        albumSearchResponseVo.setPageNo(albumIndexQuery.getPageNo());
        albumSearchResponseVo.setPageSize(pageSize);
        albumIndexQuery.getPageNo();
        albumSearchResponseVo.setPageNo(albumIndexQuery.getPageNo());
        //1. 获取总记录数
        Long total = searchResponse.hits().total().value();
        albumSearchResponseVo.setTotal(total);
        //1.1 根据总记录数计算总页数
        albumSearchResponseVo.setTotalPages(total % pageSize == 0 ? total / pageSize : total / pageSize + 1);

        //2. 封装检索到的数据
        List<Hit<AlbumInfoIndex>> hits = searchResponse.hits().hits();
        if (CollUtil.isNotEmpty(hits)){
            //2.1 遍历命中记录对象得到hit对象中 _source数据
            List<AlbumInfoIndexVo> list = hits.stream()
                    .map(hit -> {
                        AlbumInfoIndex albumInfoIndex = hit.source();
                        //处理高亮
                        if (CollUtil.isNotEmpty(hit.highlight())) {
                            Map<String, List<String>> highlightMap = hit.highlight();
                            albumInfoIndex.setAlbumTitle(highlightMap.get("albumTitle").get(0));
                        }
                        return BeanUtil.copyProperties(albumInfoIndex, AlbumInfoIndexVo.class);
                    }).collect(Collectors.toList());
            albumSearchResponseVo.setList(list);
        }
        return albumSearchResponseVo;
    }

    /**
     * 查询指定一级分类下热门排行专辑
     * @param category1Id
     * @return
     */
    @Override
    public List<Map<String, Object>> getHotAlbumsTop6(Long category1Id) {
        try {
            //先通过远程调用获取一级分类下的三级分类的总的集合
            List<BaseCategory3> baseCategory3List = albumFeignClient.findTopBaseCategory3(category1Id).getData();
            Assert.notNull(baseCategory3List, "没有查询到数据");

            //三级分类集合先转换为FieldValue对象
            //进行es查询时需要创建FieldValue对象
            List<FieldValue> fieldValueList = baseCategory3List
                    .stream()
                    .map(baseCategory3 -> FieldValue.of(baseCategory3.getId()))
                    .collect(Collectors.toList());

            //构建映射表: category3Id -> basecategory3
            //后续根据分类id快速获取分类对象
            Map<Long, BaseCategory3> baseCategory3Map = baseCategory3List
                    .stream()
                    .collect(Collectors
                            .toMap(BaseCategory3::getId, baseCategory3 -> baseCategory3));

            //2. 执行es查询
            //2.1 构建DSL语句
            SearchRequest searchRequest = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q.terms(t -> t
                            .field("category3Id")
                            .terms(t1 -> t1.value(fieldValueList))
                    ))
                    .aggregations("categoryId3_agg", a -> a
                            .terms(t -> t
                                    .field("category3Id")
                                    .size(10)
                            )
                            //  在 terms 聚合内部添加子聚合 top_hits
                            .aggregations("top6", subAgg -> subAgg
                                    .topHits(t -> t
                                            .size(6)
                                            .sort(sort -> sort
                                                    .field(f -> f
                                                            .field("hotScore")
                                                            .order(SortOrder.Desc)
                                                    )
                                            )
                                    )
                            )
                    )
                    .size(0)
            );
            //发起es查询请求
            SearchResponse<AlbumInfoIndex> searchResponse = elasticsearchClient.search(searchRequest, AlbumInfoIndex.class);

            //3. 解析结果并封装结果
            //3.1 获取外层聚合结果
            LongTermsAggregate categoryId3Agg = searchResponse
                    .aggregations()
                    .get("categoryId3_agg")
                    .lterms();

            //3.2 获取所有分组（桶）
            List<LongTermsBucket> buckets = categoryId3Agg
                    .buckets()
                    .array();

            //3.3 遍历每个分组，封装结果
            if (CollUtil.isNotEmpty(buckets)){
                List<Map<String, Object>> resultList = new ArrayList<>();
                for (LongTermsBucket categoryId3bucket : buckets) {
                    //处理每个分类
                    //获取分类id
                    long category3Id = categoryId3bucket.key();
                    System.out.println("category3Id:" + category3Id);
                    //获取子聚合对象
                    TopHitsAggregate topHitsAggregate = categoryId3bucket
                            .aggregations()
                            .get("top6")
                            .topHits();

                    //获取命中的文档列表
                    List<Hit<JsonData>> hitsList = topHitsAggregate
                            .hits()
                            .hits();

                    //检查当前命中的子聚合是否含有专辑
                    if (CollUtil.isNotEmpty(hitsList)){
                        //创建Top6集合
                        List<AlbumInfoIndex> top6List = new ArrayList<>();

                        //遍历每个命中的文档
                        for (Hit<JsonData> hit : hitsList) {
                            String sourceStr = hit.source().toString();
                            AlbumInfoIndex albumInfoIndex = JSON.parseObject(sourceStr, AlbumInfoIndex.class);
                            top6List.add(albumInfoIndex);
                        }

                        //封装map
                        Map<String, Object> map = new HashMap<>();
                        map.put("baseCategory3", baseCategory3Map.get(category3Id));
                        //封装专辑集合
                        map.put("list", top6List);
                        resultList.add(map);
                    }

                }
                return resultList;
            }
            return null;
        } catch (IOException e) {
            log.error("查询失败：{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 将专辑标题存入提词索引库
     * @param albumInfoIndex
     */
    @Override
    public void saveSuggestIndex(AlbumInfoIndex albumInfoIndex) {
        //1. 构建提词索引对象
        SuggestIndex suggestIndex = new SuggestIndex();
        suggestIndex.setId(albumInfoIndex.getId().toString());

        //专辑标题
        suggestIndex.setTitle(albumInfoIndex.getAlbumTitle());

        //设置汉字补全字段
        suggestIndex.setKeyword(new Completion(new String[]{albumInfoIndex.getAlbumTitle()}));

        //设置拼音补全字段
        String albumTitlePinyin = PinyinUtil.getPinyin(albumInfoIndex.getAlbumTitle(), "");
        suggestIndex.setKeywordPinyin(new Completion(new String[]{albumTitlePinyin}));

        //设置拼音首字母补全字段
        String albumTitlefirstLetter = PinyinUtil.getFirstLetter(albumInfoIndex.getAlbumTitle(), "");
        suggestIndex.setKeywordSequence(new Completion(new String[]{albumTitlefirstLetter}));

        //保存至es
        suggestIndexRepository.save(suggestIndex);
    }

    /**
     * 关键字自动补全
     * @param keyword
     * @return
     */
    @Override
    public List<String> completeSuggest(String keyword) {
//
        try {

            SearchResponse<SuggestIndex> searchResponse = elasticsearchClient.search(s ->
                            s.index(SUGGEST_INDEX)  // 指定索引库
                                    .suggest(
                                            s1 -> s1
                                                    // 建议器1：首字母匹配
                                                    .suggesters("letter-suggest", fs -> fs
                                                            .prefix(keyword)  // 用户输入的前缀
                                                            .completion(c -> c
                                                                    .field("keywordSequence")  // 匹配字段
                                                                    .size(10)                  // 返回数量
                                                                    .skipDuplicates(true)      // 跳过重复
                                                            )
                                                    )
                                                    // 建议器2：拼音匹配
                                                    .suggesters("pinyin-suggest", s2 -> s2
                                                            .prefix(keyword)
                                                            .completion(c -> c
                                                                    .field("keywordPinyin")
                                                                    .size(10)
                                                                    .skipDuplicates(true)
                                                            )
                                                    )
                                                    // 建议器3：汉字匹配
                                                    .suggesters("keyword-suggest", s2 -> s2
                                                            .prefix(keyword)
                                                            .completion(c -> c
                                                                    .field("keyword")
                                                                    .size(10)
                                                                    .skipDuplicates(true)
                                                            )
                                                    )
                                    ),
                    SuggestIndex.class
            );

            //2. 解析结果并且去重
            Set<String> set = new HashSet<>();
            //解析 suggest结果
            set.addAll(this.parseSuggestResult(searchResponse, "letter_suggest"));
            set.addAll(this.parseSuggestResult(searchResponse, "pinyin_suggest"));
            set.addAll(this.parseSuggestResult(searchResponse, "keyword_suggest"));

           //返回结果前判断当前包含德的建议词是否含有10个
            //若不足十个，则需要通过全文检索进行补充
            if (set.size() < 10){
                SearchResponse<AlbumInfoIndex> albumInfoIndexSearchResponse = elasticsearchClient.search(
                        s -> s.index(INDEX_NAME)
                                .query(q -> q
                                        .match(m -> m
                                                .field("albumTitle")
                                                .query(keyword)
                                        )
                                )
                        , AlbumInfoIndex.class
                );
                List<Hit<AlbumInfoIndex>> hits = albumInfoIndexSearchResponse.hits().hits();
                if (CollUtil.isNotEmpty( hits)){
                    for (Hit<AlbumInfoIndex> hit : hits) {
                        AlbumInfoIndex source = hit.source();
                        set.add(source.getAlbumTitle());
                        //超出10个直接截断
                        if (set.size() >= 10){
                            break;
                        }
                    }
                }
            }
            if (set.size() >= 10 ){
                return new ArrayList<>(set).subList(0, 10);
            }else {
                return new ArrayList<>(set);
            }
        } catch (Exception e) {
            log.error("查询失败：{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析建议结果
     * @param searchResponse
     * @param suggestName
     */
    @Override
    public List<String> parseSuggestResult(SearchResponse<SuggestIndex> searchResponse, String suggestName) {
        //1. 根据建议器德名称获取建议结果列表
        List<Suggestion<SuggestIndex>> suggestionList = searchResponse.suggest().get(suggestName);
        List<String> list = new ArrayList<>();
        //2. 遍历建议结果列表,取出标题
        if (CollUtil.isNotEmpty(suggestionList)){
            for (Suggestion<SuggestIndex> suggestion : suggestionList) {
                for (CompletionSuggestOption<SuggestIndex> option : suggestion.completion().options()) {
                    String title = option.source().getTitle();
                    list.add(title);
                }
            }
        }
        return list;
    }

    /**
     * 更新所有分类下排行榜-手动调用
     */
    @Override
    public void updateLatelyAlbumRanking() {
        try {
            List<BaseCategory1> baseCategory1List = albumFeignClient.findAllCategory1().getData();
            if (CollectionUtil.isNotEmpty(baseCategory1List)){
                //获取一级分类id集合
                List<Long> category1Ids = baseCategory1List
                        .stream()
                        .map(BaseCategory1::getId)
                        .collect(Collectors.toList());

                //针对每个分类,挨个遍历5种排序维度
                for (Long category1Id : category1Ids) {
                    //5种排序维度
                    String[] rankingDimensionArray = new String[]{"hotScore",
                            "playStatNum", "subscribeStatNum", "buyStatNum", "commentStatNum"};
                    //排行榜redis对应的key
                    String key = RedisConstant.RANKING_KEY_PREFIX + category1Id;
                    for (String rankingDimension : rankingDimensionArray) {
                        SearchResponse<AlbumInfoIndex> searchResponse = elasticsearchClient.search(s -> s.index(INDEX_NAME)
                                        .query(q -> q.term(t -> t.field("category1Id").value(category1Id)))
                                        .sort(sort -> sort.field(f -> f.field(rankingDimension).order(SortOrder.Desc)))
                                        .size(20)
                                        .source(source -> source.filter(f -> f.includes(
                                                "id", "albumTitle", "albumIntro",
                                                "coverUrl", "includeTrackCount", "playStatNum",
                                                "createTime", "payType"))),
                                AlbumInfoIndex.class);


                        //解析响应结果
                        List<Hit<AlbumInfoIndex>> hits = searchResponse.hits().hits();
                        if (CollUtil.isNotEmpty(hits)){
                            List<AlbumInfoIndexVo> albumInfoIndexVoTop20List = hits.stream()
                                    .map(hit -> {
                                        AlbumInfoIndex albumInfoIndex = hit.source();
                                        //处理高亮
                                        Map<String, List<String>> highlightMap = hit.highlight();
                                        String albumTitle = null;
                                        if (highlightMap != null && highlightMap.get("albumTitle") != null && !highlightMap.get("albumTitle").isEmpty()) {
                                            albumTitle = highlightMap.get("albumTitle").get(0);
                                            albumInfoIndex.setAlbumTitle(albumTitle);
                                        }
                                        AlbumInfoIndexVo albumInfoIndexVo = BeanUtil.copyProperties(albumInfoIndex, AlbumInfoIndexVo.class);
                                        return albumInfoIndexVo;
                                    })
                                    .collect(Collectors.toList());
                            //将不同分类下的不同维度的top20存入redis
                            redisTemplate.opsForHash().put(key,rankingDimension,albumInfoIndexVoTop20List);
                        }
                    }
                }
            }


        } catch (Exception e) {
            log.error("更新所有分类下排行榜-手动调用失败，{}", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取排行榜
     * @param category1Id
     * @param dimension
     * @return
     */
    @Override
    public List<AlbumInfoIndexVo> findRankingList(Long category1Id, String dimension) {
        //从redis中获取排行榜
        String key = RedisConstant.RANKING_KEY_PREFIX + category1Id;
        List<AlbumInfoIndexVo> albumInfoIndexVoList = (List<AlbumInfoIndexVo>)redisTemplate.opsForHash().get(key, dimension);
        return albumInfoIndexVoList;
    }
}

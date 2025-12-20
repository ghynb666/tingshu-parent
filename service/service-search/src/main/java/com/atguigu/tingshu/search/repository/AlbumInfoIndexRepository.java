package com.atguigu.tingshu.search.repository;

import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.search.AlbumInfoIndex;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * ClassName:AlbumInfoIndexRepository
 * Package:com.atguigu.tingshu.search.repository
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/20 22:39
 * @Version 1.0
 */
public interface AlbumInfoIndexRepository extends ElasticsearchRepository<AlbumInfoIndex, Long> {
}

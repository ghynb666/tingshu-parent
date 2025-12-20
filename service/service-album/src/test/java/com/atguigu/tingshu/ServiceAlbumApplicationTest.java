package com.atguigu.tingshu;

import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.album.mapper.BaseCategoryViewMapper;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
* ClassName:ServiceAlbumApplicationTest
* Package:com.atguigu.tingshu
* Description:
* @Author 郭浩宇
* @Create 2025/12/13 14:23
* @Version 1.0
*/
@SpringBootTest
class ServiceAlbumApplicationTest {
  @Autowired
    private BaseCategoryViewMapper baseCategoryViewMapper;

  @Autowired
  private AlbumFeignClient albumFeignClient;

  @Test
  public void test(){
      List<BaseCategoryView> baseCategoryViews = baseCategoryViewMapper.selectList(null);
      System.out.println(baseCategoryViews);
  }

  @Test
  public void test2(){
      Result<AlbumInfo> albumInfo = albumFeignClient.getAlbumInfo(1l);
      System.out.println(albumInfo);
  }


}
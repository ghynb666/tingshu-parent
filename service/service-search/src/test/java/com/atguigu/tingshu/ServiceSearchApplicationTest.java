package com.atguigu.tingshu;

import com.atguigu.tingshu.search.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
/**
* ClassName:ServiceSearchApplicationTest
* Package:com.atguigu.tingshu
* Description:
* @Author 郭浩宇
* @Create 2025/12/21 14:23
* @Version 1.0
 *
 *
 *
*/
@SpringBootTest

class ServiceSearchApplicationTest {

    @Autowired
    private SearchService searchService;

    @Test
    public void testBatchSave(){
        for (long i = 0; i < 1606; i++) {
            try {
                searchService.upperAlbum(i);
            } catch (Exception e) {
                e.printStackTrace();
                continue;
            }
        }
    }
}
package com.atguigu.tingshu.search.api;

import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.query.search.AlbumIndexQuery;
import com.atguigu.tingshu.search.service.SearchService;
import com.atguigu.tingshu.vo.search.AlbumInfoIndexVo;
import com.atguigu.tingshu.vo.search.AlbumSearchResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "搜索专辑管理")
@RestController
@RequestMapping("api/search")
@SuppressWarnings({"all"})
public class SearchApiController {

    @Autowired
    private SearchService searchService;

    @GetMapping("/albumInfo/upperAlbum/{albumId}")
    @Operation(summary = "上架专辑")
    public Result upperAlbum(@PathVariable("albumId")Long albumId) {
        searchService.upperAlbum(albumId);
        return Result.ok();
    }

    @GetMapping("/albumInfo/lowerAlbum/{albumId}")
    public Result lowerAlbum(@PathVariable("albumId")Long albumId) {
        searchService.lowerAlbum(albumId);
        return Result.ok();
    }

    @PostMapping("/albumInfo")
    @Operation(summary = "站内搜素")
    public Result<AlbumSearchResponseVo> search(@RequestBody AlbumIndexQuery albumIndexQuery){
        AlbumSearchResponseVo albumSearchResponseVo = searchService.search(albumIndexQuery);
        return Result.ok(albumSearchResponseVo);
    }

    @GetMapping("/albumInfo/channel/{category1Id}")
    @Operation(summary = "查询指定一级分类下热门排行专辑")
    public Result<List<Map<String, Object>>> getHotAlbumsTop6(@PathVariable("category1Id")Long category1Id){
        List<Map<String, Object>> hotAlbums = searchService.getHotAlbumsTop6(category1Id);
        return Result.ok(hotAlbums);
    }

    @GetMapping("/albumInfo/completeSuggest/{keyword}")
    @Operation(summary = "关键字自动补全")
    public Result<List<String>> completeSuggest(@PathVariable("keyword")String keyword){
        List<String> suggest = searchService.completeSuggest(keyword);
        return Result.ok(suggest);
    }

    @GetMapping("/albumInfo/updateLatelyAlbumRanking")
    @Operation(summary = "更新所有分类下排行榜-手动调用")
    public Result updateLatelyAlbumRanking(){
        searchService.updateLatelyAlbumRanking();
        return Result.ok();
    }

    @GetMapping("/albumInfo/findRankingList/{category1Id}/{dimension}")
    @Operation(summary = "获取排行榜")
    public Result<List<AlbumInfoIndexVo>> findRankingList(@PathVariable("category1Id")Long category1Id,
                                                          @PathVariable("dimension")Integer dimension){
        List<AlbumInfoIndexVo> albumInfoIndexVoList = searchService.findRankingList(category1Id,dimension);
        return Result.ok(albumInfoIndexVoList);
    }


}


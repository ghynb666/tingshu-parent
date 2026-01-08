package com.atguigu.tingshu.album.service;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.BaseAttribute;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.lang.Long;
import java.util.List;

public interface AlbumInfoService extends IService<AlbumInfo> {

    /**
     * 获取1，2，3级分类列表
     * @return
     */
    List<JSONObject> getBaseCategoryList();

    /**
     * 根据一级分类Id获取分类属性以及属性值（标签名，标签值）
     * @param category1Id
     * @return
     */
    List<BaseAttribute> findAttribute(Long category1Id);

    /**
     * 新增专辑
     * @param albumInfoVo
     */
    void saveAlbumInfo(AlbumInfoVo albumInfoVo, Long userId);

    /**
     * 专辑分页查询
     * @param albumInfoVoPage
     * @param userId
     * @param albumInfoQuery
     * @return
     */
    Page<AlbumListVo> findUserAlbumPage(Page<AlbumListVo> albumInfoVoPage, Long userId, AlbumInfoQuery albumInfoQuery);

    /**
     * 根据ID删除专辑
     * @param id
     */
    void removeAlbumInfo(Long id);

    /**
     * 修改专辑
     * @param id
     * @param albumInfo
     */
    void updateAlbumInfo(Long id, AlbumInfo albumInfo);

    /**
     * 根据ID查询专辑信息
     * @param id
     * @return
     */
    AlbumInfo getAlbumInfo(Long id);

    /**
     *获取用户专辑列表
     * @param userId
     * @return
     */
    List<AlbumInfo> findUserAllAlbumList(Long userId);

    /**
     * 根据专辑ID获取专辑统计信息
     * @param albumId
     * @return
     */
    AlbumStatVo getAlbumStatVo(Long albumId);

    /**
     * 抽取单独查询专辑数据业务方法
     * @param id
     * @return
     */
    AlbumInfo getAlbumInfoFromDB(Long id);
}

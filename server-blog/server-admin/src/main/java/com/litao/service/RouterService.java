package com.litao.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.dto.BlogRoutesDto;
import com.litao.entity.BlogRoutes;

import java.util.List;

/**
 * 路由管理 Service 接口
 */
public interface RouterService {

    /**
     * 新增路由
     * @param blogRoutesDto 路由信息
     * @return 是否成功
     */
    boolean addRouter(BlogRoutesDto blogRoutesDto);

    /**
     * 删除路由
     * @param id 路由 ID
     * @return 是否成功
     */
    boolean deleteRouter(Integer id);

    /**
     * 批量删除路由
     * @param ids 路由 ID 列表
     * @return 是否成功
     */
    boolean batchDeleteRouters(List<Integer> ids);

    /**
     * 更新路由
     * @param blogRoutesDto 路由信息
     * @return 是否成功
     */
    boolean updateRouter(BlogRoutesDto blogRoutesDto);

    /**
     * 获取路由详情
     * @param id 路由 ID
     * @return 路由信息
     */
    BlogRoutes getRouterById(Integer id);

    /**
     * 分页查询路由列表
     * @param page 分页参数
     * @return 分页结果
     */
    IPage<BlogRoutes> getRouterList(Page<BlogRoutes> page);

    /**
     * 查询所有路由列表
     * @param path 路由地址关键字
     * @param pathName 路由名称关键字
     * @return 路由列表
     */
    List<BlogRoutes> getAllRouters(String path, String pathName);
}

package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.dto.BlogRoutesDto;
import com.litao.entity.BlogRoutes;
import com.litao.mapper.RouterMapper;
import com.litao.service.RouterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 路由管理 Service 实现类
 */
@Service
@Slf4j
public class RouterServiceImpl extends ServiceImpl<RouterMapper, BlogRoutes> implements RouterService {

    @Autowired
    private RouterMapper routerMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addRouter(BlogRoutesDto blogRoutesDto) {
        log.info("新增路由：path={}, pathName={}, bgImage={}", 
                blogRoutesDto.getPath(), 
                blogRoutesDto.getPathName(), 
                blogRoutesDto.getBgImage());

        // 参数校验
        if (!StringUtils.hasText(blogRoutesDto.getPath())) {
            log.error("新增路由失败：路径不能为空");
            return false;
        }
        if (!StringUtils.hasText(blogRoutesDto.getPathName())) {
            log.error("新增路由失败：路由名称不能为空");
            return false;
        }
        if (!StringUtils.hasText(blogRoutesDto.getBgImage())) {
            log.error("新增路由失败：背景图片不能为空");
            return false;
        }

        try {
            // 检查路径是否已存在
            LambdaQueryWrapper<BlogRoutes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BlogRoutes::getPath, blogRoutesDto.getPath());
            Long count = Long.valueOf(routerMapper.selectCount(queryWrapper));
            
            if (count > 0) {
                log.error("新增路由失败：路径已存在，path={}", blogRoutesDto.getPath());
                return false;
            }

            // 创建路由对象
            BlogRoutes blogRoutes = new BlogRoutes();
            blogRoutes.setId(generateNextRouteId());
            blogRoutes.setPath(blogRoutesDto.getPath());
            blogRoutes.setPathName(blogRoutesDto.getPathName());
            blogRoutes.setBgImage(blogRoutesDto.getBgImage());

            int result = routerMapper.insert(blogRoutes);
            log.info("新增路由，id={}", blogRoutes.toString());
            if (result > 0) {
                log.info("新增路由成功，id={}", blogRoutes.getId());
                return true;
            } else {
                log.error("新增路由失败：数据库插入失败");
                return false;
            }
        } catch (Exception e) {
            log.error("新增路由失败", e);
            throw new RuntimeException("新增路由失败：" + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRouter(Integer id) {
        log.info("删除路由：id={}", id);

        if (id == null) {
            log.error("删除路由失败：ID 不能为空");
            return false;
        }

        try {
            // 先查询路由是否存在
            BlogRoutes blogRoutes = routerMapper.selectById(id);
            if (blogRoutes == null) {
                log.error("删除路由失败：路由不存在，id={}", id);
                return false;
            }

            // 删除路由
            int result = routerMapper.deleteById(id);
            
            if (result > 0) {
                log.info("删除路由成功，id={}", id);
                return true;
            } else {
                log.error("删除路由失败：数据库删除失败");
                return false;
            }
        } catch (Exception e) {
            log.error("删除路由失败", e);
            throw new RuntimeException("删除路由失败：" + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteRouters(List<Integer> ids) {
        log.info("批量删除路由：ids={}", ids);

        if (ids == null || ids.isEmpty()) {
            log.error("批量删除路由失败：ID 列表为空");
            return false;
        }

        try {
            int successCount = 0;
            for (Integer id : ids) {
                if (id != null) {
                    BlogRoutes blogRoutes = routerMapper.selectById(id);
                    if (blogRoutes != null) {
                        routerMapper.deleteById(id);
                        successCount++;
                    }
                }
            }
            
            log.info("批量删除路由完成，成功：{}个，总计：{}个", successCount, ids.size());
            return successCount > 0;
        } catch (Exception e) {
            log.error("批量删除路由失败", e);
            throw new RuntimeException("批量删除路由失败：" + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRouter(BlogRoutesDto blogRoutesDto) {
        log.info("更新路由：id={}, path={}, pathName={}", 
                blogRoutesDto.getPath(), 
                blogRoutesDto.getPathName(), 
                blogRoutesDto.getBgImage());

        // 参数校验
        if (!StringUtils.hasText(blogRoutesDto.getPath())) {
            log.error("更新路由失败：路径不能为空");
            return false;
        }
        if (!StringUtils.hasText(blogRoutesDto.getPathName())) {
            log.error("更新路由失败：路由名称不能为空");
            return false;
        }

        try {
            // 查询路由是否存在
            LambdaQueryWrapper<BlogRoutes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BlogRoutes::getPath, blogRoutesDto.getPath());
            List<BlogRoutes> existingRouters = routerMapper.selectList(queryWrapper);
            
            BlogRoutes existingRouter = null;
            if (!existingRouters.isEmpty()) {
                existingRouter = existingRouters.get(0);
            }
            
            if (existingRouter == null) {
                log.error("更新路由失败：路由不存在");
                return false;
            }

            // 更新路由信息
            BlogRoutes blogRoutes = new BlogRoutes();
            blogRoutes.setId(existingRouter.getId());
            blogRoutes.setPath(blogRoutesDto.getPath());
            blogRoutes.setPathName(blogRoutesDto.getPathName());
            
            // 如果有新的背景图片，则更新
            if (StringUtils.hasText(blogRoutesDto.getBgImage())) {
                blogRoutes.setBgImage(blogRoutesDto.getBgImage());
            }

            int result = routerMapper.updateById(blogRoutes);
            
            if (result > 0) {
                log.info("更新路由成功，id={}", blogRoutes.getId());
                return true;
            } else {
                log.error("更新路由失败：数据库更新失败");
                return false;
            }
        } catch (Exception e) {
            log.error("更新路由失败", e);
            throw new RuntimeException("更新路由失败：" + e.getMessage(), e);
        }
    }

    @Override
    public BlogRoutes getRouterById(Integer id) {
        log.info("获取路由详情：id={}", id);

        if (id == null) {
            log.error("获取路由详情失败：ID 不能为空");
            return null;
        }

        try {
            BlogRoutes blogRoutes = routerMapper.selectById(id);
            if (blogRoutes != null) {
                log.info("获取路由详情成功，id={}, path={}", id, blogRoutes.getPath());
            } else {
                log.warn("路由不存在，id={}", id);
            }
            return blogRoutes;
        } catch (Exception e) {
            log.error("获取路由详情失败", e);
            throw new RuntimeException("获取路由详情失败：" + e.getMessage(), e);
        }
    }

    @Override
    public IPage<BlogRoutes> getRouterList(Page<BlogRoutes> page) {
        log.info("分页查询路由列表：pageNum={}, pageSize={}", 
                page.getCurrent(), page.getSize());

        try {
            // 按 ID 倒序排列
            LambdaQueryWrapper<BlogRoutes> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(BlogRoutes::getId);

            IPage<BlogRoutes> result = routerMapper.selectPage(page, queryWrapper);
            
            log.info("分页查询路由列表成功，总数：{}", result.getTotal());
            return result;
        } catch (Exception e) {
            log.error("分页查询路由列表失败", e);
            throw new RuntimeException("分页查询路由列表失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<BlogRoutes> getAllRouters(String path, String pathName) {
        log.info("查询所有路由列表：path={}, pathName={}", path, pathName);

        try {
            LambdaQueryWrapper<BlogRoutes> queryWrapper = new LambdaQueryWrapper<>();
            if (StringUtils.hasText(path)) {
                queryWrapper.like(BlogRoutes::getPath, path);
            }
            if (StringUtils.hasText(pathName)) {
                queryWrapper.like(BlogRoutes::getPathName, pathName);
            }
            queryWrapper.orderByDesc(BlogRoutes::getId);

            List<BlogRoutes> result = routerMapper.selectList(queryWrapper);
            
            log.info("查询所有路由列表成功，总数：{}", result.size());
            return result;
        } catch (Exception e) {
            log.error("查询所有路由列表失败", e);
            throw new RuntimeException("查询所有路由列表失败：" + e.getMessage(), e);
        }
    }

    private Integer generateNextRouteId() {
        LambdaQueryWrapper<BlogRoutes> maxIdQuery = new LambdaQueryWrapper<>();
        maxIdQuery.orderByDesc(BlogRoutes::getId).last("LIMIT 1");
        BlogRoutes latestRoute = routerMapper.selectOne(maxIdQuery);
        if (latestRoute == null || latestRoute.getId() == null) {
            return 1;
        }
        return latestRoute.getId() + 1;
    }
}

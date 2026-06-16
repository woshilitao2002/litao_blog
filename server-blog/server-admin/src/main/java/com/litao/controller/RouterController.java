package com.litao.controller;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.Result;
import org.springframework.web.bind.annotation.*;
import com.litao.dto.BlogRoutesDto;
import org.springframework.web.bind.annotation.*;

import com.litao.service.RouterService;
import lombok.extern.slf4j.Slf4j;

import cn.dev33.satoken.annotation.SaCheckRole;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;

/**
 * 路由背景
 * */
@RestController
@SaCheckRole("admin")
@RequestMapping("/route")
@Slf4j
public class RouterController {
    @Autowired
    private UploadFileController uploadFileController;
    
    @Autowired
    private RouterService routerService;
    
    /**
     * 新增路由
     */
    @PostMapping("/add")
    public Result routerAdd(@RequestParam("path") String path, 
                            @RequestParam("name") String name, 
                            @RequestParam("file") MultipartFile file) {
        log.info("新增路由:{},{},{}", path, name, file.getOriginalFilename());

        // 参数校验
        if (file == null || file.isEmpty()) {
            return Result.error("请上传路由背景图片");
        }

        String fileName = null;

        try {
            // 调用专门的图片上传方法，默认最大 5MB
            Result result = uploadFileController.uploadImage(file, 5);
            
            // 检查上传结果
//            if (!"200".equals(result.get("code").toString())) {
//                return Result.error(result.get("msg").toString());
//            }
            log.info("图片上传结果：{}", "200".equals(result.get("code").toString()));


            Map<String, String> data = (Map<String, String>) result.get("data");
            fileName = data.get("filePath");
            
            log.info("图片上传成功，路径：{}", fileName);
        } catch (Exception ex) {
            log.error("文件上传失败", ex);
            throw new RuntimeException("文件上传失败:" + ex.getMessage());
        }
        
        BlogRoutesDto blogRoutesDto = new BlogRoutesDto();
        blogRoutesDto.setPath(path);
        blogRoutesDto.setPathName(name);
        blogRoutesDto.setBgImage(fileName);

        // 调用 service 层保存路由
        boolean success = routerService.addRouter(blogRoutesDto);
        
        if (success) {
            return Result.sccuess("路由添加成功");
        } else {
            return Result.error("路由添加失败");
        }
    }
    
    /**
     * 删除路由
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteRouter(@PathVariable Integer id) {
        log.info("删除路由：id={}", id);
        
        boolean success = routerService.deleteRouter(id);
        
        if (success) {
            return Result.sccuess("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
    
    /**
     * 批量删除路由
     */
    @DeleteMapping("/batchDelete")
    public Result batchDeleteRouters(@RequestBody Integer[] ids) {
        log.info("批量删除路由：ids={}", ids);
        
        boolean success = routerService.batchDeleteRouters(java.util.Arrays.asList(ids));
        
        if (success) {
            return Result.sccuess("批量删除成功");
        } else {
            return Result.error("批量删除失败");
        }
    }
    
    /**
     * 更新路由
     */
    @PutMapping("/update")
    public Result updateRouter(@RequestBody BlogRoutesDto blogRoutesDto) {
        log.info("更新路由：path={}, pathName={}", 
                blogRoutesDto.getPath(), blogRoutesDto.getPathName());
        
        boolean success = routerService.updateRouter(blogRoutesDto);
        
        if (success) {
            return Result.sccuess("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 获取路由详情
     */
    @GetMapping("/{id}")
    public Result getRouter(@PathVariable Integer id) {
        log.info("获取路由详情：id={}", id);
        
        try {
            var router = routerService.getRouterById(id);
            if (router != null) {
                return Result.sccuess(router);
            } else {
                return Result.error("路由不存在");
            }
        } catch (Exception e) {
            log.error("获取路由详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 分页查询路由列表
     */
    @GetMapping("/list")
    public Result getRouterList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("分页查询路由列表：pageNum={}, pageSize={}", pageNum, pageSize);
        
        try {
            var page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.litao.entity.BlogRoutes>(pageNum, pageSize);
            var result = routerService.getRouterList(page);
            
            return Result.sccuess(result);
        } catch (Exception e) {
            log.error("分页查询路由列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询所有路由列表
     */
    @GetMapping("/all")
    public Result getAllRouters(
            @RequestParam(required = false) String path,
            @RequestParam(required = false) String name) {
        log.info("查询所有路由列表：path={}, name={}", path, name);
        
        try {
            String routePath = StringUtils.hasText(path) ? path.trim() : null;
            String routeName = StringUtils.hasText(name) ? name.trim() : null;
            var routers = routerService.getAllRouters(routePath, routeName);
            return Result.sccuess(routers);
        } catch (Exception e) {
            log.error("查询所有路由列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}

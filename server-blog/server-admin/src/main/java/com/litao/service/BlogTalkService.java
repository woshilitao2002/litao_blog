package com.litao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.dto.BlogTalkDto;
import com.litao.entity.BlogTalk;
import com.litao.vo.BlogTalkVo;

/**
 * 说说Service
 */
public interface BlogTalkService extends IService<BlogTalk> {
    
    /**
     * 发布说说
     * @param blogTalkDto 说说数据
     * @return 是否发布成功
     */
    boolean publishTalk(BlogTalkDto blogTalkDto);
    
    /**
     * 获取说说列表
     * @param page 分页参数
     * @param status 状态：1-公开，2-私密，3-回收站
     * @return 说说列表
     */
    Page<BlogTalkVo> getTalkList(Page<BlogTalk> page, Integer status);
    
    /**
     * 更新说说状态
     * @param id 说说ID
     * @param status 状态
     * @return 是否更新成功
     */
    boolean updateTalkStatus(Integer id, Integer status);
    
    /**
     * 更新置顶状态
     * @param id 说说ID
     * @param isTop 是否置顶
     * @return 是否更新成功
     */
    boolean updateTopStatus(Integer id, Integer isTop);
    
    /**
     * 删除说说
     * @param id 说说ID
     * @return 是否删除成功
     */
    boolean deleteTalk(Integer id);
    
    /**
     * 更新说说
     * @param id 说说ID
     * @param blogTalkDto 说说数据
     * @return 是否更新成功
     */
    boolean updateTalk(Integer id, BlogTalkDto blogTalkDto);
    
    /**
     * 获取说说详情
     * @param id 说说ID
     * @return 说说详情
     */
    BlogTalkVo getTalkDetail(Integer id);
}
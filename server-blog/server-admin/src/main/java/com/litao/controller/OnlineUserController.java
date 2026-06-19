package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.stp.StpUtil;
import com.litao.Result;
import com.litao.entity.User;
import com.litao.listener.OnlineUserListener;
import com.litao.mapper.UserMapper;
import com.litao.service.MessageService;
import com.litao.vo.OnlineUserVO;
import cn.dev33.satoken.SaManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/monitor/online")
public class OnlineUserController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MessageService messageService;

    /** 在线用户列表 */
    @SaCheckPermission("monitor:online:list")
    @GetMapping("/list")
    public Result list() {
        List<OnlineUserVO> users = OnlineUserListener.getOnlineUsers();

        // 兜底：从 SaToken Redis 扫描活跃会话，补充未在内存中的用户
        try {
            SaTokenDao dao = SaManager.getSaTokenDao();
            String prefix = SaManager.getConfig().getTokenName() + ":login:token:";
            List<String> keys = dao.searchData(prefix, "", 0, -1, true);
            for (String key : keys) {
                String tokenValue = dao.get(key);
                if (tokenValue == null) continue;
                try {
                    Object loginId = StpUtil.getLoginIdByToken(tokenValue);
                    if (loginId == null) continue;
                    Long uid = Long.parseLong(loginId.toString());

                    // 已在线则跳过
                    boolean exists = users.stream().anyMatch(u -> u.getUserId() != null && u.getUserId().equals(uid));
                    if (exists) continue;

                    // 补充用户信息
                    OnlineUserVO vo = new OnlineUserVO();
                    vo.setUserId(uid);
                    vo.setToken(tokenValue);
                    User user = userMapper.selectById(uid);
                    if (user != null) vo.setUsername(user.getUsername());
                    vo.setLoginTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    users.add(vo);
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            log.warn("SaToken 会话扫描失败: {}", e.getMessage());
        }

        return Result.sccuess(users);
    }

    /** 踢出用户 */
    @SaCheckPermission("monitor:online:kick")
    @DeleteMapping("/kick/{userId}")
    public Result kick(@PathVariable Long userId) {
        // 先发 SSE 通知（连接还没断），再踢出
        try { SseController.kick(userId); } catch (Exception ignored) {}
        try { messageService.kickUser(userId); } catch (Exception ignored) {}
        StpUtil.kickout(userId);
        OnlineUserListener.removeUser(userId);
        return Result.sccuess("踢出成功");
    }
}

package com.litao.controller;

import com.litao.Result;
import com.litao.context.BaseContext;
import com.litao.entity.User;
import com.litao.service.LoginRegisterService;
import com.litao.utils.JwtUtils;
import com.litao.vo.LoginFormVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@Slf4j
public class LoginRegisterController {
    @Autowired
    private LoginRegisterService loginRegisterServices;
    @PostMapping("/login")
    public Result loginCode(@RequestBody @Valid  LoginFormVo loginFormVo){
        User user = loginRegisterServices.login(loginFormVo);
        if(user == null){
            return Result.error("登录失败");
        }
        //生成token
        Map<String,Object> map=new HashMap<>();
        map.put("userId",user.getId());
        //生成认证token
        String token = JwtUtils.generateAccessToken(map);
        //生成刷新token
        String refreshToken=JwtUtils.generateRefreshToken(map);

        return Result.sccuess("登录成功").put("token",token).put("refreshToken",refreshToken);
    }
    @GetMapping("/logout")
    public Result logout(){
        BaseContext.removeUserId();
        return Result.sccuess("退出成功");
    }
}

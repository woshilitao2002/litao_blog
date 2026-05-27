package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.entity.User;
import com.litao.exception.AccountNotFoundException;
import com.litao.exception.CodeValidaExcepition;
import com.litao.constant.HttpStatus;

import com.litao.exception.PasswordErrorException;
import com.litao.mapper.LogregisterMapper;
import com.litao.service.LoginRegisterService;
import com.litao.utils.PasswordUtil;
import com.litao.utils.RedisUtils;
import com.litao.vo.LoginFormDto;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
public class LoginRegisterServiceImpl implements LoginRegisterService {
    @Autowired
    private LogregisterMapper logregisterMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Override
    public User login(LoginFormDto loginFormDto) {

        //获取验证码并转换为大写
        Object cacheObject = redisUtils.getCacheObject(loginFormDto.getUuid());
        if(cacheObject==null){
            throw new CodeValidaExcepition("验证码已过期") ;
        }
        String upperCaseCode = cacheObject.toString().toUpperCase();
        if(!upperCaseCode.equals(loginFormDto.getCode().toUpperCase()))
        {
            throw new CodeValidaExcepition("验证码错误");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginFormDto.getUsername());

        List<User> list = logregisterMapper.selectList(queryWrapper);

        if(list.size()==0)
        {
            throw new AccountNotFoundException("账号不存在或者用户名错误!");
        }
        User user = list.get(0);
        log.info("用户输入的密码:{},数据库加密的密码:{}",loginFormDto.getPassword(),user.getPassword()) ;
        boolean matches = PasswordUtil.verifyPassword(loginFormDto.getPassword(),user.getPassword());
        log.info("校验密码:{}",matches);
        if(!matches)
        {
            throw new PasswordErrorException("密码错误");
        }
        if("1".equals(String.valueOf(user.getDelFlag())))
        {
            throw new AccountNotFoundException(HttpStatus.FORBIDDEN, "账号被删除，联系管理员恢复");
        }
        if("0".equals(String.valueOf(user.getStatus())))
        {
            throw new AccountNotFoundException(HttpStatus.FORBIDDEN, "当前账号被锁定,请联系管理员");
        }
        user.setPassword("******");


        return user;
    }

    @Override
    public User loginNoCode(User user) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        List<User> users = logregisterMapper.selectList(queryWrapper);
        if(users.size()==0)
        {
            throw new AccountNotFoundException("账号不存在或者用户名错误!");
        }
        User user1 = users.get(0);
        log.info("用户输入的密码:{},数据库加密的密码:{}",user.getPassword(),user1.getPassword()) ;
        boolean matches = PasswordUtil.verifyPassword(user.getPassword(),user1.getPassword());
        if(!matches)
        {
            throw new PasswordErrorException("密码错误");
        }
        if("1".equals(String.valueOf(user1.getDelFlag())))
        {
            throw new AccountNotFoundException(HttpStatus.FORBIDDEN, "账号被删除，联系管理员恢复");
        }
        if("0".equals(String.valueOf(user1.getStatus())))
        {
            throw new AccountNotFoundException(HttpStatus.FORBIDDEN, "当前账号被锁定,请联系管理员");
        }
        user1.setPassword("******");

        return user1;
    }
}

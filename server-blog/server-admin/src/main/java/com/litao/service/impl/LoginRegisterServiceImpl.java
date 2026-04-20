package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.entity.User;
import com.litao.exception.AccountNotFoundException;
import com.litao.exception.CodeValidaExcepition;

import com.litao.exception.PasswordErrorException;
import com.litao.mapper.LogregisterMapper;
import com.litao.service.LoginRegisterService;
import com.litao.utils.PasswordUtil;
import com.litao.utils.RedisUtils;
import com.litao.vo.LoginFormVo;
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
    public User login(LoginFormVo loginFormVo) {

        //获取验证码并转换为大写
        Object cacheObject = redisUtils.getCacheObject(loginFormVo.getUuid());
        if(cacheObject==null){
            throw new CodeValidaExcepition("验证码已过期") ;
        }
        String upperCaseCode = cacheObject.toString().toUpperCase();
        if(!upperCaseCode.equals(loginFormVo.getCode().toUpperCase()))
        {
            throw new CodeValidaExcepition("验证码错误");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginFormVo.getUsername());

        List<User> list = logregisterMapper.selectList(queryWrapper);

        if(list.size()==0)
        {
            throw new AccountNotFoundException("账号不存在或者用户名错误!");
        }
        User user = list.get(0);
        log.info("用户输入的密码:{},数据库加密的密码:{}",loginFormVo.getPassword(),user.getPassword()) ;
        boolean matches = PasswordUtil.verifyPassword(loginFormVo.getPassword(),user.getPassword());
        log.info("校验密码:{}",matches);
        if(!matches)
        {
            throw new PasswordErrorException("密码错误");
        }
        if(user.getDelFlag()=='1')
        {
            throw new AccountNotFoundException("账号被删除，联系管理员恢复");
        }
        if(user.getStatus()=='0')
        {
            throw new AccountNotFoundException("当前账号被锁定,请联系管理员");
        }
        user.setPassword("******");

        return user;
    }
}

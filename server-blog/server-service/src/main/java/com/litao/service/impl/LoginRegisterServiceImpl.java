package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.entity.User;
import com.litao.exception.AccountNotFoundException;
import com.litao.constant.HttpStatus;
import com.litao.exception.PasswordErrorException;
import com.litao.mapper.LogregisterMapper;
import com.litao.service.LoginRegisterService;
import com.litao.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class LoginRegisterServiceImpl implements LoginRegisterService {

    @Autowired
    private LogregisterMapper logregisterMapper;

    @Override
    public User loginNoCode(User user) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("username", user.getUsername());
        List<User> users = logregisterMapper.selectList(qw);
        if (users.isEmpty()) throw new AccountNotFoundException("账号不存在或用户名错误");

        User dbUser = users.get(0);
        if (!PasswordUtil.verifyPassword(user.getPassword(), dbUser.getPassword()))
            throw new PasswordErrorException("密码错误");
        if ("1".equals(String.valueOf(dbUser.getDelFlag())))
            throw new AccountNotFoundException(HttpStatus.FORBIDDEN, "账号已被删除，联系管理员恢复");
        if ("0".equals(String.valueOf(dbUser.getStatus())))
            throw new AccountNotFoundException(HttpStatus.FORBIDDEN, "账号已被锁定，联系管理员");

        dbUser.setPassword(null);
        return dbUser;
    }
}

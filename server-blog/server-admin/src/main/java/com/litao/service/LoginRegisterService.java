package com.litao.service;

import com.litao.entity.User;
import com.litao.vo.LoginFormVo;

public interface LoginRegisterService {
    User login(LoginFormVo loginFormVo);
}

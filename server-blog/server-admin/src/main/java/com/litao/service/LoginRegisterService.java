package com.litao.service;

import com.litao.entity.User;
import com.litao.vo.LoginFormDto;


public interface LoginRegisterService {
    User login(LoginFormDto loginFormDto);

    User loginNoCode(User user);
}

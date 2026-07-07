package com.sweettest2.airesumeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sweettest2.airesumeplatform.entity.User;

public interface UserService extends IService<User> {

    User register(String username, String password, String email);

    String login(String username, String password);

    User getByUsername(String username);
}

package com.campus.campuspetsys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.campuspetsys.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);
}
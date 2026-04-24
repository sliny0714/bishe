package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.common.Result;
import com.example.demo.entity.User;

public interface UserService extends IService<User> {
    Result login(String username, String password);
    Result register(User user);
    Result getUserPage(Integer pageNum, Integer pageSize);
    Result addUser(User user);
    Result updateUser(User user);
    Result deleteUser(Long id);
}
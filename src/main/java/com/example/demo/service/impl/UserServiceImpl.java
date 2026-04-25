package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.Result;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private com.example.demo.utils.JwtUtils jwtUtils;

    @Override
    public Result login(String username, String password) {
        // 1. 根据账号查用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User dbUser = getOne(wrapper);

        if (dbUser == null) return Result.fail("账号不存在");
        if (!dbUser.getPassword().equals(password)) return Result.fail("密码错误");
        if (dbUser.getStatus() == 0) return Result.fail("账号已禁用");

        // 登录成功，生成 token（包含用户角色）
        String token = jwtUtils.generateToken(dbUser.getId(), dbUser.getUsername(), dbUser.getRole());
        
        // 隐藏密码
        dbUser.setPassword(null);
        
        // 将 token 添加到用户对象中
        com.alibaba.fastjson2.JSONObject userWithToken = com.alibaba.fastjson2.JSONObject.parseObject(com.alibaba.fastjson2.JSON.toJSONString(dbUser));
        userWithToken.put("token", token);
        
        return Result.success(userWithToken);
    }

    @Override
    public Result register(User user) {
        // 1. 校验账号是否重复
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        // 修正1：去掉冒号，直接写"用户名已存在"
        if (count(wrapper) > 0) return Result.fail("用户名已存在");

        // 2. 设置默认值
        // 修正2 & 3：去掉冒号，直接传参数值
        user.setRole("USER");
        user.setStatus(1);

        // 3. 保存用户
        save(user);
        user.setPassword(null);
        return Result.success("注册成功", user);
    }

    @Override
    public Result getUserPage(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> resultPage = page(page, wrapper);

        java.util.Map<String, Object> pageData = new java.util.HashMap<>();
        pageData.put("records", resultPage.getRecords());
        pageData.put("total", resultPage.getTotal());
        pageData.put("size", resultPage.getSize());
        pageData.put("current", resultPage.getCurrent());
        return Result.success(pageData);
    }

    @Override
    public Result addUser(User user) {
        // 1. 校验账号是否重复
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (count(wrapper) > 0) return Result.fail("用户名已存在");

        // 2. 设置默认值
        if (user.getRole() == null) user.setRole("USER");
        if (user.getStatus() == null) user.setStatus(1);

        // 3. 保存用户
        save(user);
        user.setPassword(null);
        return Result.success("新增用户成功", user);
    }

    @Override
    public Result updateUser(User user) {
        // 1. 检查用户是否存在
        User dbUser = getById(user.getId());
        if (dbUser == null) return Result.fail("用户不存在");

        // 2. 如果修改了用户名，检查是否重复
        if (user.getUsername() != null && !user.getUsername().equals(dbUser.getUsername())) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getUsername, user.getUsername());
            if (count(wrapper) > 0) return Result.fail("用户名已存在");
        }

        // 3. 更新用户
        updateById(user);
        user.setPassword(null);
        return Result.success("修改用户成功", user);
    }

    @Override
    public Result deleteUser(Long id) {
        // 1. 检查用户是否存在
        User user = getById(id);
        if (user == null) return Result.fail("用户不存在");

        // 2. 删除用户
        removeById(id);
        return Result.success("删除用户成功");
    }
}
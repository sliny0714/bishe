package com.example.demo.controller; 

import com.example.demo.common.Result; 
import com.example.demo.entity.User; 
import com.example.demo.service.UserService; 
import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.web.bind.annotation.CrossOrigin; 
import org.springframework.web.bind.annotation.GetMapping; 
import org.springframework.web.bind.annotation.PostMapping; 
import org.springframework.web.bind.annotation.RequestBody; 
import org.springframework.web.bind.annotation.RequestMapping; 
import org.springframework.web.bind.annotation.RequestParam; 
import org.springframework.web.bind.annotation.RestController; 
import java.util.Map; 

@RestController 
@RequestMapping("/user") 
@CrossOrigin(origins = "*") 
public class UserController { 

    @Autowired 
    private UserService userService; 

    // 登录接口 
    @PostMapping("/login") 
    public Result login(@RequestBody Map<String, String> params) { 
        return userService.login(params.get("username"), params.get("password")); 
    } 

    // 注册接口 
    @PostMapping("/register") 
    public Result register(@RequestBody User user) { 
        return userService.register(user); 
    } 

    // 分页查询所有用户（管理员用） 
    @GetMapping("/list") 
    public Result list( 
            @RequestParam(defaultValue = "1") Integer pageNum, 
            @RequestParam(defaultValue = "10") Integer pageSize 
    ) { 
        return userService.getUserPage(pageNum, pageSize); 
    } 

    // 根据ID查询用户详情
    @GetMapping("/detail")
    public Result detail(@RequestParam Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        return Result.success(user);
    }

    // 新增用户（管理员用） 
    @PostMapping("/add") 
    public Result add(@RequestBody User user) { 
        return userService.addUser(user); 
    } 

    // 修改用户（管理员用） 
    @PostMapping("/update") 
    public Result update(@RequestBody User user) { 
        return userService.updateUser(user); 
    } 

    // 删除用户（管理员用） 
    @GetMapping("/delete") 
    public Result delete(@RequestParam Long id) { 
        return userService.deleteUser(id); 
    } 
}
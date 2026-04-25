package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.RiskAlert;
import com.example.demo.mapper.RiskAlertMapper;
import com.example.demo.service.RiskAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alert")

public class RiskAlertController {

    @Autowired
    private RiskAlertService riskAlertService;

    @Autowired
    private RiskAlertMapper riskAlertMapper;

    
    @GetMapping("/list")
    public Result list(@RequestParam Long userId) {
        return riskAlertService.getAlertList(userId);
    }

    @GetMapping("/unreadCount")
    public Result unreadCount(@RequestParam Long userId) {
        return riskAlertService.getUnreadCount(userId);
    }

    @GetMapping("/markRead")
    public Result markRead(@RequestParam Long id, @RequestParam Long userId) {
        return riskAlertService.markRead(id, userId);
    }

    @GetMapping("/page")
    public Result getAlertPage(
        @RequestParam Long userId,
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize) {
    return riskAlertService.getAlertPage(userId, pageNum, pageSize);
}
}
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


     // 查询预警列表（支持：搜索名称 + 筛选状态 + 筛选等级 + 分页）
    @GetMapping("/admin/list")
    public Result adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(required = false) String level) {

        LambdaQueryWrapper<RiskAlert> wrapper = new LambdaQueryWrapper<>();
        // 搜索供应商名称
        if (supplierName != null && !supplierName.isEmpty()) {
            wrapper.like(RiskAlert::getSupplierName, supplierName);
        }
        // 搜索已读/未读
        if (isRead != null) {
            wrapper.eq(RiskAlert::getIsRead, isRead);
        }
        // 搜索风险等级
        if (level != null && !level.isEmpty()) {
            wrapper.eq(RiskAlert::getLevel, level);
        }
        // 按时间倒序
        wrapper.orderByDesc(RiskAlert::getCreateTime);

        Page<RiskAlert> page = new Page<>(pageNum, pageSize);
        Page<RiskAlert> result = riskAlertMapper.selectPage(page, wrapper);

        return Result.success(result);
    }

    // 管理员标记预警为已读
    @PostMapping("/admin/read/{id}")
    public Result adminRead(@PathVariable Long id) {
        RiskAlert alert = new RiskAlert();
        alert.setId(id);
        alert.setIsRead(1);
        riskAlertMapper.updateById(alert);
        return Result.success("操作成功");
    }
    @GetMapping("/page")
    public Result getAlertPage(
        @RequestParam Long userId,
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize) {
    return riskAlertService.getAlertPage(userId, pageNum, pageSize);
}
}
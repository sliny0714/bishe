package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.SysOperLog;
import com.example.demo.mapper.SysOperLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/sys/log")
public class SysOperLogController {

    @Autowired
    private SysOperLogMapper operLogMapper;

    @GetMapping("/admin/list")
    public Result adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer businessType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime
    ) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(SysOperLog::getTitle, kw)
                    .or()
                    .like(SysOperLog::getOperName, kw)
                    .or()
                    .like(SysOperLog::getOperUrl, kw)
                    .or()
                    .like(SysOperLog::getMethod, kw));
        }

        if (businessType != null) {
            wrapper.eq(SysOperLog::getBusinessType, businessType);
        }

        if (status != null) {
            wrapper.eq(SysOperLog::getStatus, status);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        if (startTime != null && !startTime.trim().isEmpty()) {
            LocalDateTime startDateTime = LocalDateTime.parse(startTime.trim(), formatter);
            wrapper.ge(SysOperLog::getCreateTime, startDateTime);
        }

        if (endTime != null && !endTime.trim().isEmpty()) {
            LocalDateTime endDateTime = LocalDateTime.parse(endTime.trim(), formatter);
            wrapper.le(SysOperLog::getCreateTime, endDateTime);
        }

        wrapper.orderByDesc(SysOperLog::getCreateTime);

        Page<SysOperLog> page = new Page<>(pageNum, pageSize);
        Page<SysOperLog> result = operLogMapper.selectPage(page, wrapper);

        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Long id) {
        SysOperLog log = operLogMapper.selectById(id);
        if (log == null) {
            return Result.fail("日志记录不存在");
        }
        return Result.success(log);
    }

    @DeleteMapping("/clean")
    public Result cleanLogs(@RequestParam(required = false) Integer days) {
        if (days == null || days <= 0) {
            days = 30;
        }

        LocalDateTime beforeTime = LocalDateTime.now().minusDays(days);

        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(SysOperLog::getCreateTime, beforeTime);

        int count = operLogMapper.delete(wrapper);
        return Result.success("清理了" + count + "条日志");
    }
}

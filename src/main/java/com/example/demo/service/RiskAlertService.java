package com.example.demo.service;

import com.example.demo.common.Result;
import com.example.demo.entity.RiskAlert;
import com.baomidou.mybatisplus.extension.service.IService;

public interface RiskAlertService extends IService<RiskAlert> {
    Result getAlertList(Long userId);
    Result getUnreadCount(Long userId);
    Result markRead(Long id, Long userId);
    void createAutoAlert(Long supplierId, String supplierName, String level);
    Result getAlertPage(Long userId, Integer pageNum, Integer pageSize);
}
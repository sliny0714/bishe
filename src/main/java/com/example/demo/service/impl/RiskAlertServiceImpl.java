package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.Result;
import com.example.demo.entity.RiskAlert;
import com.example.demo.entity.Supplier;
import com.example.demo.mapper.RiskAlertMapper;
import com.example.demo.service.RiskAlertService;
import com.example.demo.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RiskAlertServiceImpl extends ServiceImpl<RiskAlertMapper, RiskAlert> implements RiskAlertService {

    @Autowired
    private SupplierService supplierService;

    // 原有：不分页列表（保留，不影响）
    @Override
    public Result getAlertList(Long userId) {
        List<Supplier> suppliers = supplierService.list(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getUserId, userId));
        
        List<Long> supplierIds = suppliers.stream()
                .map(Supplier::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<RiskAlert> wrapper = new LambdaQueryWrapper<>();
        if (!supplierIds.isEmpty()) {
            wrapper.in(RiskAlert::getSupplierId, supplierIds);
        } else {
            return Result.success(List.of());
        }
        wrapper.orderByDesc(RiskAlert::getCreateTime);
        return Result.success(list(wrapper));
    }

    // ===================== 【新增：分页列表】 =====================
    @Override
    public Result getAlertPage(Long userId, Integer pageNum, Integer pageSize) {
        // 1. 获取当前用户的供应商ID
        List<Supplier> suppliers = supplierService.list(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getUserId, userId));

        if (suppliers.isEmpty()) {
            return Result.success(new Page<>());
        }

        List<Long> supplierIds = suppliers.stream()
                .map(Supplier::getId)
                .collect(Collectors.toList());

        // 2. 拼接查询条件
        LambdaQueryWrapper<RiskAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RiskAlert::getSupplierId, supplierIds);
        wrapper.orderByDesc(RiskAlert::getCreateTime);

        // 3. 分页查询
        Page<RiskAlert> page = new Page<>(pageNum, pageSize);
        Page<RiskAlert> result = this.page(page, wrapper);

        return Result.success(result);
    }

    @Override
    public Result getUnreadCount(Long userId) {
        List<Supplier> suppliers = supplierService.list(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getUserId, userId));
        
        List<Long> supplierIds = suppliers.stream()
                .map(Supplier::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<RiskAlert> wrapper = new LambdaQueryWrapper<>();
        if (!supplierIds.isEmpty()) {
            wrapper.in(RiskAlert::getSupplierId, supplierIds);
            wrapper.eq(RiskAlert::getIsRead, 0);
            return Result.success(count(wrapper));
        } else {
            return Result.success(0L);
        }
    }

    @Override
    public Result markRead(Long id, Long userId) {
        RiskAlert alert = getById(id);
        if (alert == null) {
            return Result.fail("预警不存在");
        }
        
        Supplier supplier = supplierService.getById(alert.getSupplierId());
        if (supplier == null || !supplier.getUserId().equals(userId)) {
            return Result.fail("无权操作此预警");
        }
        
        alert.setIsRead(1);
        updateById(alert);
        return Result.success("已读");
    }

    @Override
    public void createAutoAlert(Long supplierId, String supplierName, String level) {
        if (!"中".equals(level) && !"高".equals(level)) return;

        RiskAlert alert = new RiskAlert();
        alert.setSupplierId(supplierId);
        alert.setSupplierName(supplierName);
        alert.setLevel(level);
        alert.setAlertType(level + "风险预警");
        alert.setAlertContent("供应商【" + supplierName + "】风险等级为【" + level + "】，请及时处理！");
        alert.setIsRead(0);
        alert.setCreateTime(LocalDateTime.now());
        save(alert);
    }
}
package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.Supplier;
import com.example.demo.entity.SupplierPerformance;
import com.example.demo.mapper.SupplierPerformanceMapper;
import com.example.demo.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/supplier/performance")
public class SupplierPerformanceController {

    @Autowired
    private SupplierPerformanceMapper performanceMapper;

    @Autowired
    private SupplierService supplierService;

    /**
     * 管理员评分
     */
    @PostMapping("/admin/score")
    public Result score(@RequestParam Long supplierId,
                        @RequestParam Integer qualityScore,
                        @RequestParam Integer deliveryScore,
                        @RequestParam Integer serviceScore,
                        @RequestParam(required = false) String assessor,
                        @RequestParam(required = false) String remark) {
        try {
            Supplier supplier = supplierService.getById(supplierId);
            if (supplier == null) {
                return Result.fail("供应商不存在");
            }

            if (qualityScore == null || qualityScore < 0 || qualityScore > 100
                    || deliveryScore == null || deliveryScore < 0 || deliveryScore > 100
                    || serviceScore == null || serviceScore < 0 || serviceScore > 100) {
                return Result.fail("评分范围必须在0-100之间");
            }

            int total = qualityScore + deliveryScore + serviceScore;
            int avgScore = total / 3;
            String level = avgScore >= 90 ? "A" : avgScore >= 75 ? "B" : avgScore >= 60 ? "C" : "D";

            SupplierPerformance sp = new SupplierPerformance();
            sp.setSupplierId(supplierId);
            sp.setSupplierName(supplier.getName());
            sp.setQualityScore(qualityScore);
            sp.setDeliveryScore(deliveryScore);
            sp.setServiceScore(serviceScore);
            sp.setTotalScore(avgScore);
            sp.setLevel(level);
            sp.setAssessor(assessor);
            sp.setRemark(remark);
            sp.setCreateTime(LocalDateTime.now());

            performanceMapper.insert(sp);
            return Result.success("评分成功", sp);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("评分失败：" + e.getMessage());
        }
    }

    /**
     * 用户查看当前最新绩效
     */
    @GetMapping("/my")
    public Result getMyPerformance(@RequestParam Long userId) {
        try {
            // 查询用户的所有供应商
            List<Supplier> suppliers = supplierService.list(
                    new LambdaQueryWrapper<Supplier>()
                            .eq(Supplier::getUserId, userId)
            );

            if (suppliers == null || suppliers.isEmpty()) {
                return Result.success(null);
            }

            // 获取所有供应商ID
            List<Long> supplierIds = suppliers.stream()
                    .map(Supplier::getId)
                    .collect(Collectors.toList());

            // 查询这些供应商的最新绩效
            Page<SupplierPerformance> page = new Page<>(1, 1);
            LambdaQueryWrapper<SupplierPerformance> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SupplierPerformance::getSupplierId, supplierIds)
                    .orderByDesc(SupplierPerformance::getCreateTime);

            Page<SupplierPerformance> result = performanceMapper.selectPage(page, wrapper);
            return Result.success(result.getRecords().isEmpty() ? null : result.getRecords().get(0));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取当前绩效失败");
        }
    }

    /**
     * 用户查看历史绩效
     */
    @GetMapping("/my/history")
    public Result getMyHistory(@RequestParam Long userId,
                               @RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String keyword) {
        try {
            // 查询用户的所有供应商
            List<Supplier> suppliers = supplierService.list(
                    new LambdaQueryWrapper<Supplier>()
                            .eq(Supplier::getUserId, userId)
            );

            if (suppliers == null || suppliers.isEmpty()) {
                return Result.success(new Page<>(pageNum, pageSize));
            }

            // 获取所有供应商ID
            List<Long> supplierIds = suppliers.stream()
                    .map(Supplier::getId)
                    .collect(Collectors.toList());

            LambdaQueryWrapper<SupplierPerformance> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SupplierPerformance::getSupplierId, supplierIds);

            if (keyword != null && !keyword.isEmpty()) {
                wrapper.and(w -> w
                        .like(SupplierPerformance::getLevel, keyword.trim())
                        .or()
                        .like(SupplierPerformance::getRemark, keyword.trim())
                );
            }

            wrapper.orderByDesc(SupplierPerformance::getCreateTime);

            Page<SupplierPerformance> page = new Page<>(pageNum, pageSize);
            Page<SupplierPerformance> result = performanceMapper.selectPage(page, wrapper);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取历史绩效失败");
        }
    }

    /**
     * 管理员查看所有绩效记录
     */
    @GetMapping("/admin/list")
    public Result adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "10") Integer pageSize,
                            @RequestParam(required = false) String supplierName,
                            @RequestParam(required = false) String level) {
        try {
            LambdaQueryWrapper<SupplierPerformance> wrapper = new LambdaQueryWrapper<>();
            if (supplierName != null && !supplierName.isEmpty()) {
                wrapper.like(SupplierPerformance::getSupplierName, supplierName);
            }
            if (level != null && !level.isEmpty()) {
                wrapper.eq(SupplierPerformance::getLevel, level);
            }
            wrapper.orderByDesc(SupplierPerformance::getCreateTime);

            Page<SupplierPerformance> page = new Page<>(pageNum, pageSize);
            Page<SupplierPerformance> result = performanceMapper.selectPage(page, wrapper);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取绩效列表失败");
        }
    }
}
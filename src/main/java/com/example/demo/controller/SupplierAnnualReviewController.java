package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.Supplier;
import com.example.demo.entity.SupplierAnnualReview;
import com.example.demo.entity.SupplierOrder;
import com.example.demo.mapper.SupplierAnnualReviewMapper;
import com.example.demo.service.FileService;
import com.example.demo.service.SupplierOrderService;
import com.example.demo.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/supplier/annual")
public class SupplierAnnualReviewController {

    @Autowired
    private SupplierAnnualReviewMapper reviewMapper;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private FileService fileService;

    @Autowired
    private SupplierOrderService supplierOrderService;

    /**
     * 提交年审（支持多文件上传）
     * 这里只提交年审，不创建订单
     */
    @PostMapping("/submit")
    public Result submit(
            @RequestParam Long userId,
            @RequestParam Long supplierId,
            @RequestParam String reviewYear,
            @RequestParam(value = "files", required = false) MultipartFile[] files) {

        try {
            Supplier supplier = supplierService.getById(supplierId);
            if (supplier == null) {
                return Result.fail("供应商不存在");
            }

            String annualFiles = "";
            if (files != null && files.length > 0) {
                List<String> fileNames = new ArrayList<>();
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String fileName = fileService.uploadFile(file);
                        fileNames.add(fileName);
                    }
                }
                annualFiles = String.join(",", fileNames);
            }

            SupplierAnnualReview ar = new SupplierAnnualReview();
            ar.setUserId(userId);
            ar.setSupplierId(supplier.getId());
            ar.setSupplierName(supplier.getName());
            ar.setReviewYear(reviewYear);
            ar.setStatus(1); // 1-待审核
            ar.setApplyTime(LocalDateTime.now());
            ar.setCreateTime(LocalDateTime.now());
            ar.setAnnualFiles(annualFiles);

            reviewMapper.insert(ar);

            return Result.success("年审提交成功，等待管理员审核");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("年审提交失败：" + e.getMessage());
        }
    }

    /**
     * 用户查询自己的年审列表
     */
    @GetMapping("/my")
    public Result myList(@RequestParam Long userId,
                         @RequestParam(defaultValue = "1") Integer pageNum,
                         @RequestParam(defaultValue = "10") Integer pageSize) {

        LambdaQueryWrapper<SupplierAnnualReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierAnnualReview::getUserId, userId)
                .orderByDesc(SupplierAnnualReview::getCreateTime);

        Page<SupplierAnnualReview> page = new Page<>(pageNum, pageSize);
        return Result.success(reviewMapper.selectPage(page, wrapper));
    }

    /**
     * 管理员查询所有年审
     */
    @GetMapping("/admin/list")
    public Result adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SupplierAnnualReview> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SupplierAnnualReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SupplierAnnualReview::getCreateTime);
        return Result.success(reviewMapper.selectPage(page, wrapper));
    }

    /**
     * 管理员审核
     * 只有审核通过时才创建订单
     */
    @PostMapping("/admin/audit")
    public Result audit(@RequestParam Long id,
                        @RequestParam Integer status,
                        @RequestParam(required = false) String reviewRemark) {
        try {
            SupplierAnnualReview ar = reviewMapper.selectById(id);
            if (ar == null) {
                return Result.fail("记录不存在");
            }

            ar.setStatus(status);
            ar.setReviewTime(LocalDateTime.now());
            ar.setReviewRemark(reviewRemark);
            reviewMapper.updateById(ar);

            // 只有审核通过时才创建订单
            if (status != null && status == 2) {
                LambdaQueryWrapper<SupplierOrder> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(SupplierOrder::getUserId, ar.getUserId())
                        .eq(SupplierOrder::getSupplierId, ar.getSupplierId())
                        .eq(SupplierOrder::getOrderType, "年审服务费")
                        .eq(SupplierOrder::getStatus, 0);

                SupplierOrder existOrder = supplierOrderService.getOne(orderWrapper);

                if (existOrder == null) {
                    supplierOrderService.createOrder(
                            ar.getUserId(),
                            ar.getSupplierId(),
                            "年审服务费",
                            new BigDecimal("99.00")
                    );
                }
            }

            return Result.success("审核成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("审核失败：" + e.getMessage());
        }
    }

    /**
     * 撤回年审申请
     */
    @DeleteMapping("/{id}")
    public Result withdraw(@PathVariable Long id, @RequestParam Long userId) {
        SupplierAnnualReview ar = reviewMapper.selectById(id);
        if (ar == null) {
            return Result.fail("记录不存在");
        }

        if (!ar.getUserId().equals(userId)) {
            return Result.fail("无权限操作");
        }

        if (ar.getStatus() == 2) {
            return Result.fail("已通过的记录无法撤回");
        }

        reviewMapper.deleteById(id);
        return Result.success("撤回成功");
    }
}

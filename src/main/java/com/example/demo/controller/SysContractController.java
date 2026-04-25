package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.SysContract;
import com.example.demo.service.SysContractService;
import com.example.demo.service.SupplierOrderService;
import com.example.demo.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/contract")
public class SysContractController {

    @Autowired
    private SysContractService contractService;

    @Autowired
    private SupplierOrderService supplierOrderService;

    @GetMapping("/list")
    public Result getContractList(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin();

        if (!isAdmin) {
            userId = currentUserId;
        }

        Page<SysContract> page = contractService.getContractPage(userId, supplierId, keyword, status, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/detail/{id}")
    public Result getContractDetail(@PathVariable Long id) {
        SysContract contract = contractService.getContractDetail(id);
        if (contract == null) {
            return Result.fail("合同不存在");
        }

        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin();

        if (!isAdmin && !currentUserId.equals(contract.getCreatedBy())) {
            return Result.fail("无权限查看他人合同");
        }
        return Result.success(contract);
    }

    @PostMapping("/save")
    public Result saveContract(@RequestBody SysContract contract) {
        try {
            contractService.saveContract(contract);
            return Result.success("保存成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("保存失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/remove/{id}")
    public Result deleteContract(@PathVariable Long id) {
        try {
            SysContract contract = contractService.getById(id);
            if (contract == null) {
                return Result.fail("合同不存在");
            }

            Long currentUserId = SecurityUtils.getUserId();
            boolean isAdmin = SecurityUtils.isAdmin();

            if (!isAdmin && !currentUserId.equals(contract.getCreatedBy())) {
                return Result.fail("无权限删除");
            }

            contractService.deleteContract(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("删除失败");
        }
    }

    @PostMapping("/upload")
    public Result uploadContractFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = contractService.uploadContractFile(file);
            return Result.success(fileName);
        } catch (Exception e) {
            return Result.fail("上传失败");
        }
    }

    @GetMapping("/expiring/count")
    public Result getExpiringContractCount() {
        long count = contractService.getExpiringContractCount();
        return Result.success(count);
    }

    @GetMapping("/supplier/list")
    public Result getSupplierContracts(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SysContract> page = contractService.getSupplierContracts(supplierId, keyword, status, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/admin/list")
    public Result getAdminContractList(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (!SecurityUtils.isAdmin()) {
            return Result.fail("无管理员权限");
        }
        Page<SysContract> page = contractService.getAdminContractPage(supplierId, userId, keyword, status, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/admin/expiring/count")
    public Result getAdminExpiringContractCount() {
        if (!SecurityUtils.isAdmin()) {
            return Result.fail("无管理员权限");
        }
        long count = contractService.getAdminExpiringContractCount();
        return Result.success(count);
    }

    @PostMapping("/terminate/{id}")
    public Result terminateContract(@PathVariable Long id) {
        try {
            SysContract contract = contractService.getById(id);
            if (contract == null) return Result.fail("不存在");

            Long currentUserId = SecurityUtils.getUserId();
            boolean isAdmin = SecurityUtils.isAdmin();

            if (!isAdmin && !currentUserId.equals(contract.getCreatedBy())) {
                return Result.fail("无权限");
            }

            contract.setStatus(2);
            contractService.updateById(contract);
            return Result.success("已终止");
        } catch (Exception e) {
            return Result.fail("终止失败");
        }
    }

    @PostMapping("/admin/audit")
    public Result auditContract(@RequestParam Long id, @RequestParam Integer status) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return Result.fail("无管理员权限");
            }

            SysContract contract = contractService.getById(id);
            if (contract == null) {
                return Result.fail("合同不存在");
            }

            contract.setStatus(status);
            contractService.updateById(contract);

            if (status != null && status == 1) {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.example.demo.entity.SupplierOrder> orderWrapper = 
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                orderWrapper.eq(com.example.demo.entity.SupplierOrder::getUserId, contract.getCreatedBy())
                        .eq(com.example.demo.entity.SupplierOrder::getSupplierId, contract.getSupplierId())
                        .eq(com.example.demo.entity.SupplierOrder::getOrderType, "合同服务费")
                        .eq(com.example.demo.entity.SupplierOrder::getStatus, 0);

                com.example.demo.entity.SupplierOrder existOrder = supplierOrderService.getOne(orderWrapper);

                if (existOrder == null) {
                    BigDecimal amount = contract.getAmount() != null ? contract.getAmount() : new BigDecimal("0");
                    supplierOrderService.createOrder(
                            contract.getCreatedBy(),
                            contract.getSupplierId(),
                            "合同服务费",
                            amount
                    );
                }
            }

            return Result.success("审核成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("审核失败: " + e.getMessage());
        }
    }
}
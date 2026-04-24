package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.Result;
import com.example.demo.entity.Supplier;
import com.example.demo.mapper.SupplierMapper;
import com.example.demo.service.SupplierService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    @Override
    public Result addSupplier(Supplier supplier, Long userId, String qualificationFile) {
        supplier.setUserId(userId);
        supplier.setAuditStatus(0);
        save(supplier);
        return Result.success("供应商提交成功，等待审核", supplier);
    }

    @Override
    public Result getMySupplierPage(Long userId, Integer pageNum, Integer pageSize) {
        Page<Supplier> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Supplier::getUserId, userId);
        wrapper.orderByDesc(Supplier::getCreateTime);
        Page<Supplier> resultPage = page(page, wrapper);
        Map<String, Object> pageData = new java.util.HashMap<>();
        pageData.put("records", resultPage.getRecords());
        pageData.put("total", resultPage.getTotal());
        pageData.put("size", resultPage.getSize());
        pageData.put("current", resultPage.getCurrent());
        return Result.success(pageData);
    }

    @Override
    public Result getDetail(Long id) {
        return Result.success(getById(id));
    }

    @Override
    public Result updateSupplier(Supplier supplier, String qualificationFile) {
        updateById(supplier);
        return Result.success("修改成功");
    }

    @Override
    public Result deleteSupplier(Long id) {
        removeById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result audit(Long id, Integer auditStatus) {
        Supplier supplier = getById(id);
        if (supplier == null) {
            return Result.fail("供应商不存在");
        }
        if (auditStatus != 1 && auditStatus != 2) {
            return Result.fail("审核状态无效，只能是1通过或2驳回");
        }
        supplier.setAuditStatus(auditStatus);
        updateById(supplier);
        return Result.success("审核成功");
    }

    @Override
    public Result getSupplierPage(Integer pageNum, Integer pageSize, String keyword, Integer auditStatus) {
        Page<Supplier> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                    .like(Supplier::getName, keyword.trim())
                    .or()
                    .like(Supplier::getCreditCode, keyword.trim())
                    .or()
                    .like(Supplier::getLegalRep, keyword.trim())
            );
        }

        if (auditStatus != null) {
            wrapper.eq(Supplier::getAuditStatus, auditStatus);
        }

        wrapper.orderByDesc(Supplier::getCreateTime);

        Page<Supplier> resultPage = page(page, wrapper);

        Map<String, Object> pageData = new java.util.HashMap<>();
        pageData.put("records", resultPage.getRecords());
        pageData.put("total", resultPage.getTotal());
        pageData.put("size", resultPage.getSize());
        pageData.put("current", resultPage.getCurrent());
        return Result.success(pageData);
    }
}
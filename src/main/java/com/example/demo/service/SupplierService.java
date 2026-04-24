package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.common.Result;
import com.example.demo.entity.Supplier;

public interface SupplierService extends IService<Supplier> {
    Result addSupplier(Supplier supplier, Long userId, String qualificationFile);
    Result getMySupplierPage(Long userId, Integer pageNum, Integer pageSize);
    Result getDetail(Long id);
    Result updateSupplier(Supplier supplier, String qualificationFile);
    Result deleteSupplier(Long id);
    Result audit(Long id, Integer auditStatus);
    Result getSupplierPage(Integer pageNum, Integer pageSize, String keyword, Integer auditStatus);
}
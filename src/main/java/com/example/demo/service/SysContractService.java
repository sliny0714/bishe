package com.example.demo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.SysContract;
import org.springframework.web.multipart.MultipartFile;

public interface SysContractService extends IService<SysContract> {
    Page<SysContract> getContractPage(Long userId, Long supplierId, String keyword, Integer status, Integer pageNum, Integer pageSize);
    SysContract getContractDetail(Long id);
    void createContract(SysContract contract);
    void updateContract(SysContract contract);
    void deleteContract(Long id);
    Page<SysContract> getSupplierContracts(Long supplierId, String keyword, Integer status, Integer pageNum, Integer pageSize);
    void saveContract(SysContract contract);
    String uploadContractFile(MultipartFile file);
    long getExpiringContractCount();
    Page<SysContract> getAdminContractPage(Long supplierId, Long userId, String keyword, Integer status, Integer pageNum, Integer pageSize);
    long getAdminExpiringContractCount();
}
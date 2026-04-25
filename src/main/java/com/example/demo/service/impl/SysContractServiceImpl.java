package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.SysContract;
import com.example.demo.entity.Supplier;
import com.example.demo.entity.User;
import com.example.demo.mapper.SysContractMapper;
import com.example.demo.service.SupplierService;
import com.example.demo.service.SysContractService;
import com.example.demo.service.FileService;
import com.example.demo.service.UserService;
import com.example.demo.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.Calendar;

@Service
public class SysContractServiceImpl extends ServiceImpl<SysContractMapper, SysContract> implements SysContractService {

    @Autowired
    private FileService fileService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private UserService userService;

    @Override
    public Page<SysContract> getContractPage(Long userId, Long supplierId, String keyword, Integer status, Integer pageNum, Integer pageSize) {
        Page<SysContract> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysContract> wrapper = new LambdaQueryWrapper<>();

        boolean isAdmin = SecurityUtils.isAdmin();
        Long currentUserId = SecurityUtils.getUserId();

        if (!isAdmin && currentUserId != null) {
            wrapper.eq(SysContract::getCreatedBy, currentUserId);
        } else if (isAdmin && userId != null) {
            wrapper.eq(SysContract::getCreatedBy, userId);
        }

        if (supplierId != null) {
            wrapper.eq(SysContract::getSupplierId, supplierId);
        }

        // 只有在有搜索条件时才添加
        if (status != null || StringUtils.hasText(keyword)) {
            wrapper.and(w -> {
                if (status != null) {
                    w.or().eq(SysContract::getStatus, status);
                }
                if (StringUtils.hasText(keyword)) {
                    w.or().like(SysContract::getTitle, keyword)
                     .or().like(SysContract::getContractNumber, keyword)
                     .or().like(SysContract::getType, keyword);
                }
            });
        }

        wrapper.orderByDesc(SysContract::getCreatedAt);
        Page<SysContract> result = page(page, wrapper);

        for (SysContract contract : result.getRecords()) {
            fillContractInfo(contract);
        }

        return result;
    }

    @Override
    public SysContract getContractDetail(Long id) {
        SysContract contract = getById(id);
        if (contract != null) {
            fillContractInfo(contract);
        }
        return contract;
    }

    @Override
    public void createContract(SysContract contract) {
        fillContractInfo(contract);

        contract.setCreatedAt(new Date());
        contract.setUpdatedAt(new Date());
        if (contract.getStatus() == null) {
            contract.setStatus(0);
        }
        save(contract);
    }

    @Override
    public void updateContract(SysContract contract) {
        fillContractInfo(contract);

        contract.setUpdatedAt(new Date());
        updateById(contract);
    }

    @Override
    public void deleteContract(Long id) {
        removeById(id);
    }

    @Override
    public Page<SysContract> getSupplierContracts(Long supplierId, String keyword, Integer status, Integer pageNum, Integer pageSize) {
        Page<SysContract> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysContract> wrapper = new LambdaQueryWrapper<>();

        boolean isAdmin = SecurityUtils.isAdmin();
        Long currentUserId = SecurityUtils.getUserId();

        if (!isAdmin && currentUserId != null) {
            wrapper.eq(SysContract::getCreatedBy, currentUserId);
        }

        if (supplierId != null) {
            wrapper.eq(SysContract::getSupplierId, supplierId);
        }

        // 只有在有搜索条件时才添加
        if (status != null || StringUtils.hasText(keyword)) {
            wrapper.and(w -> {
                if (status != null) {
                    w.or().eq(SysContract::getStatus, status);
                }
                if (StringUtils.hasText(keyword)) {
                    w.or().like(SysContract::getTitle, keyword)
                     .or().like(SysContract::getContractNumber, keyword)
                     .or().like(SysContract::getType, keyword);
                }
            });
        }

        wrapper.orderByDesc(SysContract::getCreatedAt);
        Page<SysContract> result = page(page, wrapper);

        for (SysContract contract : result.getRecords()) {
            fillContractInfo(contract);
        }

        return result;
    }

    @Override
    public void saveContract(SysContract contract) {
        if (contract.getId() == null) {
            Long currentUserId = SecurityUtils.getUserId();
            if (currentUserId != null) {
                contract.setCreatedBy(currentUserId);
            }
            createContract(contract);
        } else {
            updateContract(contract);
        }
    }

    @Override
    public String uploadContractFile(MultipartFile file) {
        return fileService.uploadFile(file);
    }

    @Override
    public long getExpiringContractCount() {
        LambdaQueryWrapper<SysContract> wrapper = new LambdaQueryWrapper<>();

        boolean isAdmin = SecurityUtils.isAdmin();
        Long currentUserId = SecurityUtils.getUserId();
        if (!isAdmin && currentUserId != null) {
            wrapper.eq(SysContract::getCreatedBy, currentUserId);
        }

        Date today = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.add(Calendar.DAY_OF_MONTH, 30);
        Date thirtyDaysLater = calendar.getTime();

        wrapper.ge(SysContract::getEndDate, today)
               .le(SysContract::getEndDate, thirtyDaysLater)
               .eq(SysContract::getStatus, 1);

        return count(wrapper);
    }

    @Override
    public Page<SysContract> getAdminContractPage(Long supplierId, Long userId, String keyword, Integer status, Integer pageNum, Integer pageSize) {
        Page<SysContract> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysContract> wrapper = new LambdaQueryWrapper<>();

        if (supplierId != null) {
            wrapper.eq(SysContract::getSupplierId, supplierId);
        }
        if (userId != null) {
            wrapper.eq(SysContract::getCreatedBy, userId);
        }

        // 只有在有搜索条件时才添加
        if (status != null || StringUtils.hasText(keyword)) {
            wrapper.and(w -> {
                if (status != null) {
                    w.or().eq(SysContract::getStatus, status);
                }
                if (StringUtils.hasText(keyword)) {
                    w.or().like(SysContract::getTitle, keyword)
                     .or().like(SysContract::getContractNumber, keyword)
                     .or().like(SysContract::getType, keyword);
                }
            });
        }

        wrapper.orderByDesc(SysContract::getCreatedAt);
        Page<SysContract> result = page(page, wrapper);

        for (SysContract contract : result.getRecords()) {
            fillContractInfo(contract);
        }

        return result;
    }

    @Override
    public long getAdminExpiringContractCount() {
        LambdaQueryWrapper<SysContract> wrapper = new LambdaQueryWrapper<>();

        Date today = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.add(Calendar.DAY_OF_MONTH, 30);
        Date thirtyDaysLater = calendar.getTime();

        wrapper.ge(SysContract::getEndDate, today)
               .le(SysContract::getEndDate, thirtyDaysLater)
               .eq(SysContract::getStatus, 1);

        return count(wrapper);
    }

    private void fillContractInfo(SysContract contract) {
        if (contract.getSupplierId() != null) {
            Supplier supplier = supplierService.getById(contract.getSupplierId());
            if (supplier != null) {
                contract.setSupplierName(supplier.getName());
            }
        }

        if (contract.getCreatedBy() != null) {
            User user = userService.getById(contract.getCreatedBy());
            if (user != null) {
                contract.setCreatedByName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            }
        }
    }
}
package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.Supplier;
import com.example.demo.service.FileService;
import com.example.demo.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/supplier")
@CrossOrigin(origins = "*")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private FileService fileService;

    @PostMapping("/add")
    public Result addSupplier(
            @RequestParam Long userId,
            @RequestParam String name,
            @RequestParam String creditCode,
            @RequestParam String legalRep,
            @RequestParam String industry,
            @RequestParam String contactPerson,
            @RequestParam String contactPhone,
            @RequestParam String address,
            @RequestParam String businessScope,
            @RequestParam(required = false) String registeredCapital,
            @RequestParam(required = false) String establishDate,
            @RequestParam(required = false) String externalNews,
            @RequestParam(required = false) String financialSnapshot,
            @RequestParam(required = false) MultipartFile[] qualificationFile  // 改成数组
    ) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setCreditCode(creditCode);
        supplier.setLegalRep(legalRep);
        supplier.setIndustry(industry);
        supplier.setContactPerson(contactPerson);
        supplier.setContactPhone(contactPhone);
        supplier.setAddress(address);
        supplier.setBusinessScope(businessScope);

        if (registeredCapital != null && !registeredCapital.isEmpty()) {
            supplier.setRegisteredCapital(new BigDecimal(registeredCapital));
        }

        if (establishDate != null && !establishDate.isEmpty()) {
            try {
                supplier.setEstablishDate(new SimpleDateFormat("yyyy-MM-dd").parse(establishDate));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        supplier.setExternalNews(externalNews);
        supplier.setFinancialSnapshot(financialSnapshot);

        // ====================== 【支持多文件】======================
        List<String> fileList = new ArrayList<>();
        if (qualificationFile != null && qualificationFile.length > 0) {
            for (MultipartFile file : qualificationFile) {
                if (!file.isEmpty()) {
                    fileList.add(fileService.uploadFile(file));
                }
            }
        }
        String files = String.join(",", fileList);
        supplier.setQualificationFile(files);

        supplier.setAuditStatus(0);
        supplier.setCreateTime(new Date());
        supplier.setUpdateTime(new Date());
        return supplierService.addSupplier(supplier, userId, files);
    }

    @GetMapping("/my/list")
    public Result getMySupplierList(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return supplierService.getMySupplierPage(userId, pageNum, pageSize);
    }

    @GetMapping("/detail")
    public Result getDetail(@RequestParam Long id) {
        return Result.success(supplierService.getById(id));
    }

    @PostMapping("/update")
    public Result updateSupplier(
            @RequestParam Long id,
            @RequestParam String name,
            @RequestParam String creditCode,
            @RequestParam String legalRep,
            @RequestParam String industry,
            @RequestParam String contactPerson,
            @RequestParam String contactPhone,
            @RequestParam String address,
            @RequestParam String businessScope,
            @RequestParam(required = false) String registeredCapital,
            @RequestParam(required = false) String establishDate,
            @RequestParam(required = false) String externalNews,
            @RequestParam(required = false) String financialSnapshot,
            @RequestParam Integer auditStatus,
            @RequestParam Long userId,
            // ✅ 这里改成接收字符串！！！
            @RequestParam(required = false) String qualificationFile
    ) {
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName(name);
        supplier.setCreditCode(creditCode);
        supplier.setLegalRep(legalRep);
        supplier.setIndustry(industry);
        supplier.setContactPerson(contactPerson);
        supplier.setContactPhone(contactPhone);
        supplier.setAddress(address);
        supplier.setBusinessScope(businessScope);

        if (registeredCapital != null && !registeredCapital.isEmpty()) {
            supplier.setRegisteredCapital(new BigDecimal(registeredCapital));
        }

        if (establishDate != null && !establishDate.isEmpty()) {
            try {
                supplier.setEstablishDate(new SimpleDateFormat("yyyy-MM-dd").parse(establishDate));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        supplier.setExternalNews(externalNews);
        supplier.setFinancialSnapshot(financialSnapshot);
        supplier.setAuditStatus(auditStatus);
        supplier.setUserId(userId);
        supplier.setUpdateTime(new Date());

        // ====================== ✅ 直接保存前端传的字符串
        if (qualificationFile != null && !qualificationFile.isEmpty()) {
            supplier.setQualificationFile(qualificationFile);
        }

        return supplierService.updateSupplier(supplier, qualificationFile);
    }

    @GetMapping("/delete")
    public Result deleteSupplier(@RequestParam Long id) {
        supplierService.removeById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/audit")
    public Result audit(
            @RequestParam Long id,
            @RequestParam Integer auditStatus,
            @RequestParam String auditRemark,
            @RequestParam(required = false) Long auditUserId
    ) {
        Supplier supplier = supplierService.getById(id);
        if (supplier == null) {
            return Result.fail("供应商不存在");
        }

        supplier.setAuditStatus(auditStatus);
        supplier.setAuditRemark(auditRemark);
        supplier.setAuditUserId(auditUserId != null ? auditUserId : 1L);
        supplier.setAuditTime(new Date());
        supplier.setUpdateTime(new Date());

        supplierService.updateById(supplier);
        return Result.success("操作成功");
    }

    @GetMapping("/list")
    public Result getSupplierList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer auditStatus
    ) {
        return supplierService.getSupplierPage(pageNum, pageSize, keyword, auditStatus);
    }

    @PostMapping("/test/upload")
    public Result testUpload(@RequestParam(required = false) MultipartFile[] qualificationFile) {
        if (qualificationFile != null && qualificationFile.length > 0) {
            List<String> paths = new ArrayList<>();
            for (MultipartFile file : qualificationFile) {
                paths.add(fileService.uploadFile(file));
            }
            return Result.success(paths); // ✅ 只返回路径数组
        }
        return Result.fail("未上传文件");
    }
}

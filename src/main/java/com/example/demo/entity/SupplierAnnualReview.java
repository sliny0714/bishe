package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_supplier_annual_review")
public class SupplierAnnualReview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long supplierId;
    private String supplierName;
    private String reviewYear;
    private Integer status;
    private LocalDateTime applyTime;
    private String reviewRemark;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private String annualFiles;// 存储文件路径的字段
    private Long userId;  // 存储用户ID的字段
}

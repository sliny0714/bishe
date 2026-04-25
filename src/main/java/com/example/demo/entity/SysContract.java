package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("sys_contract")
public class SysContract {

    private Long id;
    private String contractNumber;
    private Long supplierId;
    @TableField(exist = false)
    private String supplierName;
    private Long orderId;
    private String title;
    private String type;
    private BigDecimal amount;
    private Date startDate;
    private Date endDate;
    private Integer status;
    private String filePath;
    private Long createdBy;
    @TableField(exist = false)
    private String createdByName;
    private Date createdAt;
    private Date updatedAt;
}
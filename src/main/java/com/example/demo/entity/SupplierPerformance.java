package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_supplier_performance")
public class SupplierPerformance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long supplierId;
    private String supplierName;
    private Integer qualityScore;
    private Integer deliveryScore;
    private Integer serviceScore;
    private Integer totalScore;
    private String level;
    private String assessor;
    private String remark;
    private LocalDateTime createTime;
}

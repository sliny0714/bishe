package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_risk_assessment")
public class RiskAssessment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long supplierId;       // 供应商ID
    private Integer score;         // 0-100 分
    private String level;          // 低/中/高
    private String summary;        // 评估摘要
    private String detailJson;     // 详细结果（JSON）
    private LocalDateTime assessTime; // 评估时间
    @TableField(exist = false)
    private String supplierName;
}
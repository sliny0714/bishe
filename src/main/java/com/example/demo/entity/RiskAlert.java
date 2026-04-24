package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_risk_alert")
public class RiskAlert {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long supplierId;       // 供应商ID
    private String supplierName;   // 供应商名称
    private String alertType;      // 预警类型（高风险/舆情风险等）
    private String alertContent;   // 预警内容
    private Integer isRead;       // 0未读 1已读
    private LocalDateTime createTime;// 创建时间
    private String level;// 预警等级（高/中/低等）
}
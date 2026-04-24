package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_supplier_order")
public class SupplierOrder {

    @TableId(type = IdType.AUTO)
    private Long id; // 主键ID

    private String orderNo; // 订单编号

    private Long supplierId; // 供应商ID

    private Long userId; // 下单用户ID

    private String orderType; // 订单类型（年审/服务费等）

    private BigDecimal amount; // 金额

    /**
     * 状态：
     * 0-未支付
     * 1-已支付
     * 2-已取消（预留）
     * 3-已关闭（预留）
     */
    private Integer status;

    private LocalDateTime payTime; // 支付时间

    private String tradeNo; // 支付宝交易号

    private String payChannel; // 支付渠道（ALIPAY / MOCK）

    private String remark; // 备注
    @TableField(fill = FieldFill.INSERT)
   
    private LocalDateTime createTime; // 创建时间

    /**
     * 非数据库字段
     */
    @TableField(exist = false)
    private String supplierName; // 供应商名称


}

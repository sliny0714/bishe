package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.SupplierOrder;

import java.math.BigDecimal;

public interface SupplierOrderService extends IService<SupplierOrder> {

    IPage<SupplierOrder> getMyOrderPage(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 按指定供应商创建订单
     */
    SupplierOrder createOrder(Long userId, Long supplierId, String orderType, BigDecimal amount);

    IPage<SupplierOrder> getAdminOrderPage(Integer pageNum, Integer pageSize, String keyword, Integer status);

    SupplierOrder getByOrderNo(String orderNo);

    void handlePaymentSuccess(String orderNo);

    void handlePaymentSuccess(String orderNo, String tradeNo);
}

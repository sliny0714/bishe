package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Supplier;
import com.example.demo.entity.SupplierOrder;
import com.example.demo.mapper.SupplierMapper;
import com.example.demo.mapper.SupplierOrderMapper;
import com.example.demo.service.SupplierOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SupplierOrderServiceImpl extends ServiceImpl<SupplierOrderMapper, SupplierOrder> implements SupplierOrderService {

    @Autowired
    private SupplierMapper supplierMapper;

    @Override
    public IPage<SupplierOrder> getMyOrderPage(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        Page<SupplierOrder> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Supplier> supplierWrapper = new LambdaQueryWrapper<>();
        supplierWrapper.eq(Supplier::getUserId, userId);
        List<Supplier> supplierList = supplierMapper.selectList(supplierWrapper);

        if (supplierList == null || supplierList.isEmpty()) {
            return page;
        }

        List<Long> supplierIds = supplierList.stream()
                .map(Supplier::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<SupplierOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SupplierOrder::getSupplierId, supplierIds)
                .orderByDesc(SupplierOrder::getCreateTime);

        Page<SupplierOrder> resultPage = this.page(page, wrapper);

        Map<Long, String> supplierNameMap = supplierList.stream()
                .collect(Collectors.toMap(Supplier::getId, Supplier::getName, (a, b) -> a));

        for (SupplierOrder order : resultPage.getRecords()) {
            order.setSupplierName(supplierNameMap.get(order.getSupplierId()));
        }

        return resultPage;
    }

    @Override
    public SupplierOrder createOrder(Long userId, Long supplierId, String orderType, BigDecimal amount) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (supplierId == null) {
            throw new IllegalArgumentException("供应商ID不能为空");
        }
        if (!StringUtils.hasText(orderType)) {
            throw new IllegalArgumentException("订单类型不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("订单金额必须大于0");
        }

        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            throw new IllegalArgumentException("供应商不存在");
        }

        // 可选：校验供应商归属当前用户
        if (supplier.getUserId() == null || !supplier.getUserId().equals(userId)) {
            throw new IllegalArgumentException("该供应商不属于当前用户");
        }

        SupplierOrder order = new SupplierOrder();
        order.setOrderNo(generateOrderNo());
        order.setSupplierId(supplierId);
        order.setUserId(userId);
        order.setOrderType(orderType);
        order.setAmount(amount);
        order.setStatus(0); // 0-未支付
        order.setPayChannel("ALIPAY");
        order.setRemark("年审提交自动生成");
        order.setCreateTime(LocalDateTime.now());

        this.save(order);

        order.setSupplierName(supplier.getName());
        return order;
    }

    @Override
    public IPage<SupplierOrder> getAdminOrderPage(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<SupplierOrder> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<SupplierOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SupplierOrder::getCreateTime);

        if (status != null) {
            wrapper.eq(SupplierOrder::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.like(SupplierOrder::getOrderNo, keyword.trim());
        }

        Page<SupplierOrder> resultPage = this.page(page, wrapper);

        List<Long> supplierIds = resultPage.getRecords().stream()
                .map(SupplierOrder::getSupplierId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (!supplierIds.isEmpty()) {
            LambdaQueryWrapper<Supplier> supplierWrapper = new LambdaQueryWrapper<>();
            supplierWrapper.in(Supplier::getId, supplierIds);
            List<Supplier> suppliers = supplierMapper.selectList(supplierWrapper);

            Map<Long, String> supplierNameMap = suppliers.stream()
                    .collect(Collectors.toMap(Supplier::getId, Supplier::getName, (a, b) -> a));

            for (SupplierOrder order : resultPage.getRecords()) {
                order.setSupplierName(supplierNameMap.get(order.getSupplierId()));
            }
        }

        return resultPage;
    }

    @Override
    public SupplierOrder getByOrderNo(String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            return null;
        }

        LambdaQueryWrapper<SupplierOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierOrder::getOrderNo, orderNo);

        SupplierOrder order = this.getOne(wrapper);
        if (order != null && order.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(order.getSupplierId());
            if (supplier != null) {
                order.setSupplierName(supplier.getName());
            }
        }
        return order;
    }

    @Override
    public void handlePaymentSuccess(String orderNo) {
        handlePaymentSuccess(orderNo, null);
    }

    @Override
    public void handlePaymentSuccess(String orderNo, String tradeNo) {
        SupplierOrder order = getByOrderNo(orderNo);
        if (order == null) {
            return;
        }

        if (order.getStatus() != null && order.getStatus() == 0) {
            order.setStatus(1);
            order.setPayTime(LocalDateTime.now());
            order.setPayChannel("ALIPAY");

            if (tradeNo != null && !tradeNo.trim().isEmpty()) {
                order.setTradeNo(tradeNo);
            }

            this.updateById(order);
        }
    }

    private String generateOrderNo() {
        return "ORDER" + System.currentTimeMillis()
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}

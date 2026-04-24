package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.entity.SupplierOrder;
import com.example.demo.service.AliPayService;
import com.example.demo.service.SupplierOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/supplier/order")
public class SupplierOrderController {

    @Autowired
    private SupplierOrderService orderService;

    @Autowired
    private AliPayService aliPayService;

    /**
     * 用户查询自己的订单
     */
    @GetMapping("/my")
    public Result<IPage<SupplierOrder>> myList(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<SupplierOrder> page = orderService.getMyOrderPage(userId, pageNum, pageSize);
            return Result.success(page);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取订单失败");
        }
    }


    /**
     * 获取支付宝支付表单
     */
@GetMapping("/alipay/form")
public Result<String> getAlipayForm(@RequestParam Long orderId) {
    try {
        SupplierOrder order = orderService.getById(orderId);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 0) {
            return Result.fail("订单状态不允许支付");
        }

        String payForm = aliPayService.toPay(
                "供应商服务订单：" + order.getOrderNo(),
                order.getAmount(),
                order.getOrderNo()
        );

        if (payForm == null || payForm.trim().isEmpty()) {
            return Result.fail("支付表单生成失败");
        }

        return Result.success(payForm);
    } catch (Exception e) {
        e.printStackTrace();
        return Result.fail("获取支付信息失败：" + e.getMessage());
    }
}

    /**
     * 支付宝异步回调
     */
@PostMapping("/callback")
public String handleCallback(@RequestParam Map<String, String> params) {
    try {
        String tradeStatus = params.get("trade_status");
        String outTradeNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");

        if (outTradeNo == null || outTradeNo.isEmpty()) {
            return "fail";
        }

        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            orderService.handlePaymentSuccess(outTradeNo, tradeNo);
            return "success";
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return "fail";
}




    /**
     * 本地开发：模拟支付成功
     */
    @PostMapping("/mock/pay")
    public Result<String> mockPay(@RequestParam Long orderId) {
        try {
            SupplierOrder order = orderService.getById(orderId);
            if (order == null) {
                return Result.fail("订单不存在");
            }
            if (order.getStatus() == null || order.getStatus() != 0) {
                return Result.fail("订单状态不允许模拟支付");
            }

            String mockTradeNo = "MOCK_TRADE_" + System.currentTimeMillis();
            orderService.handlePaymentSuccess(order.getOrderNo(), mockTradeNo);

            return Result.success("模拟支付成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("模拟支付失败");
        }
    }

    /**
     * 管理员分页查询全部订单
     */
    @GetMapping("/admin/list")
    public Result<IPage<SupplierOrder>> adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<SupplierOrder> page = orderService.getAdminOrderPage(pageNum, pageSize, keyword, status);
            return Result.success(page);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取订单列表失败");
        }
    }

    /**
     * 按订单号查询详情
     */
    @GetMapping("/detail")
    public Result<SupplierOrder> detail(@RequestParam String orderNo) {
        try {
            SupplierOrder order = orderService.getByOrderNo(orderNo);
            if (order == null) {
                return Result.fail("订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取订单详情失败");
        }
    }
}

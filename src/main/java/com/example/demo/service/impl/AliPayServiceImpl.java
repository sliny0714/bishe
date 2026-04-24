package com.example.demo.service.impl;

import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.kernel.util.ResponseChecker;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.example.demo.config.AliPayConfig;
import com.example.demo.service.AliPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AliPayServiceImpl implements AliPayService {

    @Autowired
    private AliPayConfig aliPayConfig;

    @Override
    public String toPay(String subject, BigDecimal money, String outTradeNo) throws Exception {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("订单标题不能为空");
        }
        if (money == null || money.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("支付金额必须大于0");
        }
        if (outTradeNo == null || outTradeNo.trim().isEmpty()) {
            throw new IllegalArgumentException("商户订单号不能为空");
        }

        AlipayTradePagePayResponse pay = Factory.Payment.Page().pay(
                subject,
                outTradeNo,
                money.toPlainString(),
                aliPayConfig.getReturnUrl()
        );

        if (ResponseChecker.success(pay)) {
            return pay.getBody();
        }

        return null;
    }
}

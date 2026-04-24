package com.example.demo.service;

import java.math.BigDecimal;

public interface AliPayService {

    /**
     * 生成支付宝网页支付表单
     *
     * @param subject    订单标题
     * @param money      支付金额
     * @param outTradeNo 商户订单号（必须与本地订单号一致）
     * @return 支付表单HTML
     */
    String toPay(String subject, BigDecimal money, String outTradeNo) throws Exception;
}

package com.sky.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class OrdersPaymentDTO implements Serializable {
    //订单id(本地调试模拟支付用)
    private Long id;

    //订单号
    private String orderNumber;

    //付款方式
    private Integer payMethod;

}

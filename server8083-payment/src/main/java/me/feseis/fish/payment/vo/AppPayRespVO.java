package me.feseis.fish.payment.vo;

/**
 * App 支付下单串，客户端原样交给支付宝 SDK。
 */
public record AppPayRespVO(String orderStr) {
}

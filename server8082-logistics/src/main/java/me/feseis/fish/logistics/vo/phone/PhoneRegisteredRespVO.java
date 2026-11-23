package me.feseis.fish.logistics.vo.phone;

/**
 * 手机号短信可达性查询结果。registered=false 仍返回 200，由调用方决定如何处理。
 */
public record PhoneRegisteredRespVO(
        String phone,
        boolean registered
) {
}

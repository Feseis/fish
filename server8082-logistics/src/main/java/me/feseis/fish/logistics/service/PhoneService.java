package me.feseis.fish.logistics.service;

import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.client.SmsPhoneClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.vo.phone.PhoneRegisteredRespVO;
import org.springframework.stereotype.Service;

/**
 * 手机号短信可达性校验：格式兜底 + 沙盒登记查询。
 * 收件人可能是站外用户、只能靠短信通知，故下单前需要确认号码可收短信；
 * 注册账号的手机号必经验证码，无需再查。
 */
@Service
@RequiredArgsConstructor
public class PhoneService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private final SmsPhoneClient smsPhoneClient;

    public PhoneRegisteredRespVO check(String phone) {
        String normalized = phone == null ? "" : phone.trim();
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请输入正确的手机号");
        }
        return new PhoneRegisteredRespVO(normalized, smsPhoneClient.registered(normalized));
    }
}

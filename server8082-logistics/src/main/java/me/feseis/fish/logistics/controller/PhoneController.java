package me.feseis.fish.logistics.controller;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.PhoneService;
import me.feseis.fish.logistics.vo.phone.PhoneRegisteredRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 手机号通用能力：短信可达性查询。全部需要登录。
 */
@RestController
@RequestMapping("/logistics/phone")
@RequiredArgsConstructor
public class PhoneController {

    private final PhoneService phoneService;

    @GetMapping("/registered")
    public PhoneRegisteredRespVO registered(@RequestParam(required = false) String phone) {
        return phoneService.check(phone);
    }
}

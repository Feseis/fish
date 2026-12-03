package me.feseis.fish.logistics.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.InsuranceService;
import me.feseis.fish.logistics.vo.insurance.InsuranceProductVO;
import me.feseis.fish.logistics.vo.insurance.InsuranceQuoteReqVO;
import me.feseis.fish.logistics.vo.insurance.InsuranceQuoteRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运输保障公开接口：可选套餐与试算。
 */
@RestController
@RequestMapping("/logistics/insurance")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService insuranceService;

    @GetMapping("/products")
    public List<InsuranceProductVO> products() {
        return insuranceService.listEnabled();
    }

    @PostMapping("/quote")
    public InsuranceQuoteRespVO quote(@Valid @RequestBody InsuranceQuoteReqVO req) {
        return insuranceService.quote(req.insuranceProductId());
    }
}

package me.feseis.fish.logistics.controller;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.DemoLocationService;
import me.feseis.fish.logistics.vo.demo.DemoLocationResetRespVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：工作台演示工具。当前不鉴权，仅限局域网演示。
 */
@RestController
@RequiredArgsConstructor
public class InternalDemoController {

    private final DemoLocationService demoLocationService;

    @PostMapping("/logistics/internal/demo/locations/reset")
    public DemoLocationResetRespVO resetLocations(
            @RequestParam(defaultValue = "true") boolean dryRun) {
        return demoLocationService.reset(dryRun);
    }
}

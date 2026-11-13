package me.feseis.fish.logistics.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.CancelReasonService;
import me.feseis.fish.logistics.vo.cancel.CancelReasonVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 取消原因字典，公开接口，供 App 取消运单时选择。
 */
@RestController
@RequiredArgsConstructor
public class CancelReasonController {

    private static final String REASONS = "/logistics/cancel-reasons";

    private final CancelReasonService cancelReasonService;

    @GetMapping(REASONS)
    public List<CancelReasonVO> list() {
        return cancelReasonService.listEnabled();
    }
}

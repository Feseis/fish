package me.feseis.fish.logistics.controller.workbench;

import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.workbench.WorkbenchHandoverService;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchHandoverDetailRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchHandoverListRespVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端交接单监管：只读列表与详情。
 */
@RestController
@RequiredArgsConstructor
public class WorkbenchHandoverController {

    private final WorkbenchHandoverService handoverService;

    @GetMapping("/logistics/workbench/handovers")
    public WorkbenchHandoverListRespVO list(
            @RequestParam(required = false) String siteCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer direction,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return handoverService.list(siteCode, status, direction, keyword, from, to, page, size);
    }

    @GetMapping("/logistics/workbench/handovers/{handoverId}")
    public WorkbenchHandoverDetailRespVO detail(@PathVariable String handoverId) {
        return handoverService.detail(handoverId);
    }
}

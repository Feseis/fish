package me.feseis.fish.logistics.controller.workbench;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.workbench.WorkbenchDashboardService;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchDashboardRespVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台概览。
 */
@RestController
@RequiredArgsConstructor
public class WorkbenchDashboardController {

    private final WorkbenchDashboardService dashboardService;

    @GetMapping("/logistics/workbench/dashboard")
    public WorkbenchDashboardRespVO dashboard(
            @RequestParam(name = "siteCode", required = false) String siteCode) {
        return dashboardService.load(siteCode);
    }
}

package me.feseis.fish.logistics.controller.workbench;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.workbench.admin.WorkbenchAccountService;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchAccountVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端账号总览：只读分页，账号数据转调 auth。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchAccountController {

    private final WorkbenchAccountService accountService;

    @GetMapping("/accounts")
    public WorkbenchPageVO<WorkbenchAccountVO> list(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return accountService.list(page, size);
    }
}

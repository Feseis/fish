package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.StaffService;
import me.feseis.fish.logistics.vo.staff.StaffNameChangedReqVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：认证服务姓名变更同步。当前不鉴权，仅限局域网演示。
 */
@RestController
@RequiredArgsConstructor
public class InternalStaffController {

    private static final String NAME_CHANGED = "/logistics/internal/staff/name-changed";

    private final StaffService staffService;

    @PostMapping(NAME_CHANGED)
    public void nameChanged(@Valid @RequestBody StaffNameChangedReqVO req) {
        staffService.syncName(req.accountId(), req.newName());
    }
}

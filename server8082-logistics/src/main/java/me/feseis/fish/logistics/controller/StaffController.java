package me.feseis.fish.logistics.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.service.StaffApplyService;
import me.feseis.fish.logistics.service.StaffService;
import me.feseis.fish.logistics.vo.staff.StaffApplyReqVO;
import me.feseis.fish.logistics.vo.staff.StaffApplyRespVO;
import me.feseis.fish.logistics.vo.staff.StaffMeRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDetailRespVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 员工接口：入职申请、当前身份与待揽收任务。需要登录，账号由 AuthInterceptor 注入。
 */
@RestController
@RequestMapping("/logistics/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffApplyService staffApplyService;
    private final StaffService staffService;

    @PostMapping("/apply")
    public ResponseEntity<StaffApplyRespVO> apply(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @Valid @RequestBody StaffApplyReqVO req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffApplyService.apply(accountId, req));
    }

    /** 当前账号的在职员工信息；App 用它决定是否显示物流入口。 */
    @GetMapping("/me")
    public StaffMeRespVO me(@RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId) {
        return staffService.me(accountId);
    }

    /** 本网点待揽收列表，只对营业网点快递员开放。 */
    @GetMapping("/waybills/pickup")
    public List<WaybillDetailRespVO> pickupList(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return staffService.pickupList(accountId, page, size);
    }
}

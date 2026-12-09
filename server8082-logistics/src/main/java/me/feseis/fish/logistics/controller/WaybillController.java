package me.feseis.fish.logistics.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDetailRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCreateRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCancelReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillCancelRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDeliverReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillExceptionReqVO;
import me.feseis.fish.logistics.vo.waybill.WaybillTraceRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillOperationRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillPickupVerifyReqVO;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.service.WaybillCancelService;
import me.feseis.fish.logistics.service.WaybillExceptionService;
import me.feseis.fish.logistics.service.WaybillLifecycleService;
import me.feseis.fish.logistics.service.PickupArrivalService;
import me.feseis.fish.logistics.service.WaybillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运单接口：下单与查询。全部需要登录，账号由 AuthInterceptor 注入。
 */
@RestController
@RequestMapping("/logistics/waybill")
@RequiredArgsConstructor
public class WaybillController {

    private final WaybillService waybillService;
    private final WaybillCancelService waybillCancelService;
    private final WaybillExceptionService waybillExceptionService;
    private final WaybillLifecycleService waybillLifecycleService;
    private final PickupArrivalService pickupArrivalService;

    @PostMapping
    public ResponseEntity<WaybillCreateRespVO> create(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_PHONE, required = false)
                    String accountPhone,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_NAME, required = false)
                    String accountName,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_NICKNAME, required = false)
                    String accountNickname,
            @Valid @RequestBody WaybillCreateReqVO req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(waybillService.create(accountId, accountPhone, accountName,
                        accountNickname, req));
    }

    @GetMapping("/{waybillId}")
    public WaybillDetailRespVO detail(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_PHONE, required = false)
                    String accountPhone,
            @PathVariable String waybillId) {
        return waybillService.detail(accountId, accountPhone, waybillId);
    }

    @GetMapping
    public List<WaybillDetailRespVO> list(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_PHONE, required = false)
                    String accountPhone,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "all") String tab,
            @RequestParam(defaultValue = "all") String scope,
            @RequestParam(defaultValue = "") String keyword) {
        return waybillService.list(accountId, accountPhone, page, size, tab, scope, keyword);
    }

    @PostMapping("/{waybillId}/cancel")
    public WaybillCancelRespVO cancel(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId,
            @Valid @RequestBody WaybillCancelReqVO req) {
        return waybillCancelService.cancel(accountId, waybillId, req);
    }

    @PostMapping("/{waybillId}/exception")
    public WaybillOperationRespVO markException(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId,
            @Valid @RequestBody WaybillExceptionReqVO req) {
        return waybillExceptionService.mark(accountId, waybillId, req);
    }

    @PostMapping("/{waybillId}/exception/resolve")
    public WaybillOperationRespVO resolveException(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId) {
        return waybillExceptionService.resolve(accountId, waybillId);
    }

    @GetMapping("/{waybillId}/trace")
    public List<WaybillTraceRespVO> trace(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @RequestAttribute(value = AuthInterceptor.ATTR_ACCOUNT_PHONE, required = false)
                    String accountPhone,
            @PathVariable String waybillId) {
        return waybillService.trace(accountId, accountPhone, waybillId);
    }

    @PostMapping("/{waybillId}/pickup/verify")
    public WaybillOperationRespVO verifyPickup(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId,
            @Valid @RequestBody WaybillPickupVerifyReqVO req) {
        return pickupArrivalService.verifyPickup(accountId, waybillId, req);
    }

    @PostMapping("/{waybillId}/deliver/start")
    public WaybillOperationRespVO startDelivery(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId) {
        return waybillLifecycleService.startDelivery(accountId, waybillId);
    }

    @PostMapping("/{waybillId}/deliver")
    public WaybillOperationRespVO deliver(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId,
            @Valid @RequestBody WaybillDeliverReqVO req) {
        return waybillLifecycleService.deliver(accountId, waybillId, req);
    }

    @PostMapping("/{waybillId}/return/sign")
    public WaybillOperationRespVO returnSign(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId) {
        return waybillLifecycleService.returnSign(accountId, waybillId);
    }

    @PostMapping("/{waybillId}/deliver/fail")
    public WaybillOperationRespVO deliverFail(
            @RequestAttribute(AuthInterceptor.ATTR_ACCOUNT_ID) String accountId,
            @PathVariable String waybillId) {
        return waybillLifecycleService.deliverFail(accountId, waybillId);
    }
}

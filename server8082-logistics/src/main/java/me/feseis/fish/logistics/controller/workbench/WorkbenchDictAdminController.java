package me.feseis.fish.logistics.controller.workbench;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.service.workbench.WorkbenchAuditService;
import me.feseis.fish.logistics.service.workbench.admin.DictAdminService;
import me.feseis.fish.logistics.vo.workbench.admin.DictItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.DictListRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.DictSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.EnabledReqVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端四类字典：物品类别、取消原因、异常原因、退回原因。
 */
@RestController
@RequestMapping("/logistics/workbench")
@RequiredArgsConstructor
public class WorkbenchDictAdminController {

    private final DictAdminService dictService;
    private final WorkbenchAuditService auditService;

    @GetMapping("/dicts/{type}")
    public DictListRespVO list(@PathVariable String type) {
        return dictService.list(type);
    }

    @PostMapping("/dicts/{type}")
    public DictItemVO create(
            @PathVariable String type,
            @RequestBody DictSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        DictItemVO item = dictService.create(type, req);
        auditService.record(phone, name, "DICT_CREATE", "DICT", type + ":" + item.id(),
                "新增字典项：" + item.name());
        return item;
    }

    @PutMapping("/dicts/{type}/{id}")
    public DictItemVO update(
            @PathVariable String type,
            @PathVariable int id,
            @RequestBody DictSaveReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        DictItemVO item = dictService.update(type, id, req);
        auditService.record(phone, name, "DICT_UPDATE", "DICT", type + ":" + id,
                "改名：" + item.name());
        return item;
    }

    @PostMapping("/dicts/{type}/{id}/enabled")
    public DictItemVO setEnabled(
            @PathVariable String type,
            @PathVariable int id,
            @RequestBody EnabledReqVO req,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_PHONE) String phone,
            @RequestAttribute(WorkbenchAdminInterceptor.ATTR_NAME) String name) {
        DictItemVO item = dictService.setEnabled(type, id, req.enabled());
        boolean enabled = item.enabled() != null && item.enabled() == 1;
        auditService.record(phone, name, enabled ? "DICT_ENABLE" : "DICT_DISABLE", "DICT",
                type + ":" + id, (enabled ? "启用 " : "停用 ") + item.name());
        return item;
    }
}

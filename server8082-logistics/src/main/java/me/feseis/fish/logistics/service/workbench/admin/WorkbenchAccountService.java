package me.feseis.fish.logistics.service.workbench.admin;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.api.dto.AccountAdminPageRespDTO;
import me.feseis.fish.logistics.client.AuthClient;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchAccountVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import org.springframework.stereotype.Service;

/**
 * 管理端账号总览：只读，不落地、不修改账号状态。
 */
@Service
@RequiredArgsConstructor
public class WorkbenchAccountService {

    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private final AuthClient authClient;

    public WorkbenchPageVO<WorkbenchAccountVO> list(Integer page, Integer size) {
        int currentPage = page == null ? 1 : page;
        if (currentPage < 1) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "page 必须大于等于 1");
        }
        int pageSize = size == null ? DEFAULT_SIZE : size;
        if (pageSize < 1 || pageSize > MAX_SIZE) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "size 必须在 1 到 100 之间");
        }
        AccountAdminPageRespDTO data = authClient.listAccounts(currentPage, pageSize);
        List<WorkbenchAccountVO> items = data.items().stream()
                .map(item -> new WorkbenchAccountVO(item.accountId(), item.phone(),
                        item.status(), item.realName(), item.roles(), item.createdAt()))
                .toList();
        return new WorkbenchPageVO<>(items, data.total(), data.page(), data.size());
    }
}

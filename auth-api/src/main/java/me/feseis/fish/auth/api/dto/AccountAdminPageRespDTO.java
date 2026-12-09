package me.feseis.fish.auth.api.dto;

import java.util.List;

/**
 * 内部账号管理分页响应。
 */
public record AccountAdminPageRespDTO(
        List<AccountAdminItemDTO> items,
        long total,
        int page,
        int size
) {
}

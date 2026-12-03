package me.feseis.fish.logistics.vo.workbench.admin;

import java.time.OffsetDateTime;

/**
 * 工作台续期出参。
 */
public record WorkbenchTokenRespVO(
        String accessToken,
        OffsetDateTime accessExpiresAt
) {
}

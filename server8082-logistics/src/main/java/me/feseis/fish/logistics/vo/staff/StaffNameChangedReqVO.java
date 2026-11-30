package me.feseis.fish.logistics.vo.staff;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 认证服务同步真实姓名变更。只更新员工与培训记录，不改历史快照表。
 */
public record StaffNameChangedReqVO(

        @NotBlank(message = "账号不能为空")
        @Size(max = 36, message = "账号长度不合法")
        String accountId,

        @NotBlank(message = "姓名不能为空")
        @Size(max = 32, message = "姓名不得超过 32 位")
        String newName
) {
}

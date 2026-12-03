package me.feseis.fish.logistics.vo.workbench.admin;

import jakarta.validation.constraints.Size;

/**
 * 管理端登记丢件。
 */
public record WaybillLostReqVO(
        @Size(max = 255, message = "说明过长")
        String remark
) {
}

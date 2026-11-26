package me.feseis.fish.logistics.vo.workbench;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/**
 * 网点工作台批量建单：每条下一跳线路指定司机与车辆，只生成待发交接单。
 */
public record SiteHandoverCreateReqVO(

        @NotEmpty(message = "交接任务不能为空")
        @Size(max = 20, message = "单次最多 20 条线路")
        List<@Valid Assignment> assignments
) {

    public record Assignment(
            @NotBlank(message = "运输线路不能为空")
            String transportLineId,

            @NotBlank(message = "司机不能为空")
            String driverStaffId,

            @NotBlank(message = "车辆不能为空")
            String vehicleId,

            /** 1 正向；2 退回；为空按正向。 */
            Integer direction
    ) {
    }
}

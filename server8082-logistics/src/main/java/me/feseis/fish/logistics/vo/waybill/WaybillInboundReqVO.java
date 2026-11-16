package me.feseis.fish.logistics.vo.waybill;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/**
 * 网点机器入站请求：网点系统按批提交扫到的运单号。
 */
public record WaybillInboundReqVO(

        @NotBlank(message = "网点编码不能为空")
        String siteCode,

        /** 业务发生时间；为空时取当前时间。 */
        LocalDateTime occurredAt,

        @NotEmpty(message = "运单号列表不能为空")
        @Size(max = 100, message = "单次最多 100 票")
        List<@NotBlank(message = "运单号不能为空") String> waybillNos
) {
}

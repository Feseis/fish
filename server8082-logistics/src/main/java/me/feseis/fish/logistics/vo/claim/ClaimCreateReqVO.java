package me.feseis.fish.logistics.vo.claim;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 理赔申请入参。管理端代录时 applicantName 生效。
 */
public record ClaimCreateReqVO(

        @NotBlank(message = "运单不能为空")
        String waybillId,

        @NotNull(message = "理赔类型不能为空")
        @Min(value = 1, message = "理赔类型不合法")
        @Max(value = 3, message = "理赔类型不合法")
        Integer claimType,

        @NotNull(message = "损失金额不能为空")
        @DecimalMin(value = "0.01", message = "损失金额必须大于 0")
        @Digits(integer = 8, fraction = 2, message = "损失金额最多 2 位小数")
        BigDecimal lossAmount,

        @NotBlank(message = "理赔说明不能为空")
        @Size(max = 255, message = "理赔说明过长")
        String claimReason,

        @NotEmpty(message = "请上传价值证明")
        @Size(max = 3, message = "凭证图片最多 3 张")
        List<String> evidencePhotos,

        @Size(max = 32, message = "申请人姓名过长")
        String applicantName
) {
}

package me.feseis.fish.logistics.mapper.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 管理端运单监管查询行。
 */
@Data
public class WorkbenchWaybillRow {
    private String waybillId;
    private String waybillNo;
    private String senderName;
    private String senderPhone;
    private String receiverName;
    private String receiverPhone;
    private String receiverCity;
    private String receiverDistrict;
    private Integer status;
    private Integer bizStatus;
    private Integer exceptionStatus;
    private Integer payStatus;
    private String currentSiteCode;
    private String currentSiteName;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}

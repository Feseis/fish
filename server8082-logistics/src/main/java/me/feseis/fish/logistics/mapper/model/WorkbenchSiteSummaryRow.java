package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 概览页网点汇总行。
 */
@Data
public class WorkbenchSiteSummaryRow {
    private String siteId;
    private String siteCode;
    private String siteName;
    private Integer storedCount;
    private Integer pendingCount;
    private Integer sealedCount;
    private Integer deliveryCount;
    private Integer returnSignCount;
    private Integer pendingHandoverCount;
    private Integer transitHandoverCount;
}

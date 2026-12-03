package me.feseis.fish.logistics.mapper.model;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 管理端员工列表行：员工归属网点信息。
 */
@Data
public class WorkbenchStaffAdminRow {
    private String staffId;
    private String staffNo;
    private String staffName;
    private String staffPhone;
    private Integer staffRole;
    private String siteId;
    private String siteCode;
    private String siteName;
    private Integer enabled;
    private LocalDateTime hiredAt;
    private LocalDateTime leftAt;
}

package me.feseis.fish.logistics.service.workbench.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.WorkbenchAuditQueryMapper;
import me.feseis.fish.logistics.mapper.model.WorkbenchAuditRow;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchAuditLogItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchAuditLogListRespVO;
import org.springframework.stereotype.Service;

/**
 * 管理端审计日志查询。
 */
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private static final int MAX_PAGE_SIZE = 100;

    private final WorkbenchAuditQueryMapper queryMapper;

    public WorkbenchAuditLogListRespVO list(String operatorPhone, String action,
                                            LocalDate from, LocalDate to, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        LocalDateTime fromTime = from == null ? null : from.atStartOfDay();
        LocalDateTime toTime = to == null ? null : to.plusDays(1).atStartOfDay();
        List<WorkbenchAuditRow> rows = queryMapper.listAuditLogs(operatorPhone, action,
                fromTime, toTime, (safePage - 1) * safeSize, safeSize);
        long total = queryMapper.countAuditLogs(operatorPhone, action, fromTime, toTime);
        List<WorkbenchAuditLogItemVO> items = rows.stream()
                .map(row -> new WorkbenchAuditLogItemVO(
                        row.getWorkbenchAuditLogId(), row.getOperatorPhone(), row.getOperatorName(),
                        row.getAction(), row.getTargetType(), row.getTargetId(),
                        row.getDetail(), row.getCreatedAt()))
                .toList();
        return new WorkbenchAuditLogListRespVO(items, total, safePage, safeSize);
    }
}

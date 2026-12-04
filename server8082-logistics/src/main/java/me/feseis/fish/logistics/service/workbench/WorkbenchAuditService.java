package me.feseis.fish.logistics.service.workbench;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.mapper.WorkbenchAuditMapper;
import me.feseis.fish.logistics.mapper.model.WorkbenchAuditRow;
import me.feseis.fish.logistics.support.LogMask;
import org.springframework.stereotype.Service;

/**
 * 工作台审计写入。审计失败只记日志，不影响主流程。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkbenchAuditService {

    private final WorkbenchAuditMapper auditMapper;

    public void record(String phone, String name, String action,
                       String targetType, String targetId, String detail) {
        try {
            WorkbenchAuditRow row = new WorkbenchAuditRow();
            row.setOperatorPhone(phone == null ? "" : phone);
            row.setOperatorName(truncate(name, 32));
            row.setAction(action);
            row.setTargetType(targetType);
            row.setTargetId(truncate(targetId, 64));
            row.setDetail(truncate(detail, 500));
            auditMapper.insert(row);
        } catch (RuntimeException e) {
            log.warn("工作台审计写入失败 action={} phone={}: {}", action,
                    LogMask.maskPhone(phone), e.getMessage());
        }
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}

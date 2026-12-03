package me.feseis.fish.logistics.mapper;

import java.time.LocalDateTime;
import java.util.List;

import me.feseis.fish.logistics.mapper.model.WorkbenchAuditRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 管理端审计日志只读查询。
 */
public interface WorkbenchAuditQueryMapper {

    @Select("<script>"
            + "SELECT workbench_audit_log_id AS workbenchAuditLogId, "
            + "operator_phone AS operatorPhone, operator_name AS operatorName, "
            + "action AS action, target_type AS targetType, target_id AS targetId, "
            + "detail AS detail, created_at AS createdAt "
            + "FROM workbench_audit_log "
            + "<where>"
            + "<if test=\"operatorPhone != null and operatorPhone != ''\">"
            + " AND operator_phone LIKE CONCAT('%', #{operatorPhone}, '%')</if>"
            + "<if test=\"action != null and action != ''\">"
            + " AND action LIKE CONCAT('%', #{action}, '%')</if>"
            + "<if test=\"from != null\"> AND created_at &gt;= #{from}</if>"
            + "<if test=\"to != null\"> AND created_at &lt; #{to}</if>"
            + "</where>"
            + " ORDER BY created_at DESC, workbench_audit_log_id DESC LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<WorkbenchAuditRow> listAuditLogs(@Param("operatorPhone") String operatorPhone,
                                          @Param("action") String action,
                                          @Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to,
                                          @Param("offset") int offset,
                                          @Param("limit") int limit);

    @Select("<script>"
            + "SELECT COUNT(*) FROM workbench_audit_log "
            + "<where>"
            + "<if test=\"operatorPhone != null and operatorPhone != ''\">"
            + " AND operator_phone LIKE CONCAT('%', #{operatorPhone}, '%')</if>"
            + "<if test=\"action != null and action != ''\">"
            + " AND action LIKE CONCAT('%', #{action}, '%')</if>"
            + "<if test=\"from != null\"> AND created_at &gt;= #{from}</if>"
            + "<if test=\"to != null\"> AND created_at &lt; #{to}</if>"
            + "</where>"
            + "</script>")
    long countAuditLogs(@Param("operatorPhone") String operatorPhone,
                        @Param("action") String action,
                        @Param("from") LocalDateTime from,
                        @Param("to") LocalDateTime to);
}

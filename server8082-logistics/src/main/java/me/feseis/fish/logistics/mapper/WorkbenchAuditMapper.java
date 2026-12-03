package me.feseis.fish.logistics.mapper;

import me.feseis.fish.logistics.mapper.model.WorkbenchAuditRow;
import org.apache.ibatis.annotations.Insert;

public interface WorkbenchAuditMapper {

    @Insert("INSERT INTO workbench_audit_log "
            + "(operator_phone, operator_name, action, target_type, target_id, detail) VALUES ("
            + "#{operatorPhone}, #{operatorName}, #{action}, #{targetType}, #{targetId}, #{detail})")
    void insert(WorkbenchAuditRow row);
}

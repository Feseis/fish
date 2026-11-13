package me.feseis.fish.logistics.mapper;

import java.util.List;

import me.feseis.fish.logistics.mapper.model.CancelReasonRow;
import org.apache.ibatis.annotations.Select;

public interface CancelReasonMapper {

    @Select("SELECT cancel_reason_id, reason_name FROM cancel_reason "
            + "WHERE enabled = 1 ORDER BY cancel_reason_id")
    List<CancelReasonRow> listEnabled();
}

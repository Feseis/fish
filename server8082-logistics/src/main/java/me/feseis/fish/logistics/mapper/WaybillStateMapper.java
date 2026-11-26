package me.feseis.fish.logistics.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 运单四维状态的唯一写入入口（D-106），只允许 {@code WaybillStateMachine} 调用。
 * 其他 Mapper 与服务不得直接 UPDATE status / biz_status / exception_status / route_direction。
 */
public interface WaybillStateMapper {

    @Update("UPDATE waybill SET status = #{toStatus}, biz_status = #{toBizStatus}, "
            + "exception_status = #{toExceptionStatus}, route_direction = #{toRouteDirection} "
            + "WHERE waybill_id = #{waybillId} "
            + "AND status = #{fromStatus} AND biz_status = #{fromBizStatus} "
            + "AND exception_status = #{fromExceptionStatus} AND route_direction = #{fromRouteDirection}")
    int updateState(@Param("waybillId") String waybillId,
                    @Param("fromStatus") int fromStatus,
                    @Param("fromBizStatus") int fromBizStatus,
                    @Param("fromExceptionStatus") int fromExceptionStatus,
                    @Param("fromRouteDirection") int fromRouteDirection,
                    @Param("toStatus") int toStatus,
                    @Param("toBizStatus") int toBizStatus,
                    @Param("toExceptionStatus") int toExceptionStatus,
                    @Param("toRouteDirection") int toRouteDirection);
}

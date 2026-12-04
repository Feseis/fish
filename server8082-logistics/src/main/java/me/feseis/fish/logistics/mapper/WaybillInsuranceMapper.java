package me.feseis.fish.logistics.mapper;

import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.WaybillInsuranceRow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface WaybillInsuranceMapper {

    @Insert("INSERT INTO waybill_insurance "
            + "(waybill_insurance_id, waybill_id, insurance_product_id, product_name_snapshot, "
            + "coverage_amount, premium_amount, status, insured_at) "
            + "VALUES (#{waybillInsuranceId}, #{waybillId}, #{insuranceProductId}, "
            + "#{productNameSnapshot}, #{coverageAmount}, #{premiumAmount}, #{status}, #{insuredAt})")
    void insert(WaybillInsuranceRow row);

    /** 建支付单失败时的补偿删除。 */
    @Delete("DELETE FROM waybill_insurance WHERE waybill_id = #{waybillId}")
    int deleteByWaybillId(@Param("waybillId") String waybillId);

    @Select("SELECT waybill_insurance_id, waybill_id, insurance_product_id, "
            + "product_name_snapshot, coverage_amount, premium_amount, status, "
            + "insured_at, cancelled_at, created_at "
            + "FROM waybill_insurance WHERE waybill_id = #{waybillId}")
    Optional<WaybillInsuranceRow> findByWaybillId(@Param("waybillId") String waybillId);

    @Update("UPDATE waybill_insurance SET status = 3 WHERE waybill_id = #{waybillId} AND status = 1")
    int markClaimed(@Param("waybillId") String waybillId);

    /** 取消/退回生效后退保，只处理仍在保障中的保单。 */
    @Update("UPDATE waybill_insurance SET status = 2, cancelled_at = #{cancelledAt} "
            + "WHERE waybill_id = #{waybillId} AND status = 1")
    int markCancelled(@Param("waybillId") String waybillId,
                      @Param("cancelledAt") java.time.LocalDateTime cancelledAt);
}

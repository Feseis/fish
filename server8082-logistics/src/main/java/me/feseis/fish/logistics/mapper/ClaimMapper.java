package me.feseis.fish.logistics.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.logistics.mapper.model.ClaimRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ClaimMapper {

    String COLUMNS = "c.claim_id, c.claim_no, c.waybill_id, w.waybill_no, "
            + "c.waybill_insurance_id, c.auth_account_id, c.applicant_name, c.source, "
            + "c.claim_type, c.loss_amount, c.claim_reason, c.evidence_paths, "
            + "c.coverage_amount, c.approved_amount, c.status, c.audit_operator_name, "
            + "c.audited_at, c.audit_remark, c.payout_no, c.paid_at, c.created_at ";

    @Insert("INSERT INTO claim (claim_id, claim_no, waybill_id, waybill_insurance_id, "
            + "auth_account_id, applicant_name, source, claim_type, loss_amount, claim_reason, "
            + "evidence_paths, coverage_amount, status) "
            + "VALUES (#{claimId}, #{claimNo}, #{waybillId}, #{waybillInsuranceId,jdbcType=CHAR}, "
            + "#{authAccountId}, #{applicantName}, #{source}, #{claimType}, #{lossAmount}, "
            + "#{claimReason}, #{evidencePaths}, #{coverageAmount}, #{status})")
    void insert(ClaimRow row);

    @Select("SELECT " + COLUMNS + "FROM claim c LEFT JOIN waybill w ON w.waybill_id = c.waybill_id "
            + "WHERE c.claim_id = #{claimId}")
    Optional<ClaimRow> findById(@Param("claimId") String claimId);

    @Select("SELECT claim_id, status, approved_amount FROM claim "
            + "WHERE claim_id = #{claimId} FOR UPDATE")
    Optional<ClaimRow> lockById(@Param("claimId") String claimId);

    @Select("SELECT " + COLUMNS + "FROM claim c LEFT JOIN waybill w ON w.waybill_id = c.waybill_id "
            + "WHERE c.waybill_id = #{waybillId} ORDER BY c.created_at DESC LIMIT 1")
    Optional<ClaimRow> findLatestByWaybillId(@Param("waybillId") String waybillId);

    @Select("SELECT COUNT(*) FROM claim WHERE waybill_id = #{waybillId} AND status IN (0, 1, 2)")
    long countBlockingByWaybillId(@Param("waybillId") String waybillId);

    @Select("SELECT " + COLUMNS + "FROM claim c LEFT JOIN waybill w ON w.waybill_id = c.waybill_id "
            + "WHERE c.auth_account_id = #{accountId} "
            + "ORDER BY c.created_at DESC, c.claim_id DESC LIMIT #{limit} OFFSET #{offset}")
    List<ClaimRow> listMine(@Param("accountId") String accountId,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM claim WHERE auth_account_id = #{accountId}")
    long countMine(@Param("accountId") String accountId);

    @Select("<script>"
            + "SELECT " + COLUMNS + "FROM claim c LEFT JOIN waybill w ON w.waybill_id = c.waybill_id "
            + "<where>"
            + "<if test='status != null'> AND c.status = #{status}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (c.claim_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR c.waybill_id IN (SELECT waybill_id FROM waybill "
            + "   WHERE waybill_no LIKE CONCAT('%', #{keyword}, '%')) "
            + " OR c.applicant_name LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "</where>"
            + " ORDER BY c.created_at DESC, c.claim_id DESC LIMIT #{limit} OFFSET #{offset}"
            + "</script>")
    List<ClaimRow> listAdmin(@Param("status") Integer status,
                             @Param("keyword") String keyword,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    @Select("<script>"
            + "SELECT COUNT(*) FROM claim c "
            + "<where>"
            + "<if test='status != null'> AND c.status = #{status}</if>"
            + "<if test=\"keyword != null and keyword != ''\">"
            + " AND (c.claim_no LIKE CONCAT('%', #{keyword}, '%') "
            + " OR c.waybill_id IN (SELECT waybill_id FROM waybill "
            + "   WHERE waybill_no LIKE CONCAT('%', #{keyword}, '%')) "
            + " OR c.applicant_name LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "</where>"
            + "</script>")
    long countAdmin(@Param("status") Integer status, @Param("keyword") String keyword);

    @Update("UPDATE claim SET status = 1, approved_amount = #{approvedAmount}, "
            + "audit_operator_name = #{operatorName}, audited_at = #{now}, audit_remark = #{remark} "
            + "WHERE claim_id = #{claimId} AND status = 0")
    int markApproved(@Param("claimId") String claimId,
                     @Param("approvedAmount") BigDecimal approvedAmount,
                     @Param("operatorName") String operatorName,
                     @Param("now") LocalDateTime now,
                     @Param("remark") String remark);

    @Update("UPDATE claim SET status = 3, audit_operator_name = #{operatorName}, "
            + "audited_at = #{now}, audit_remark = #{reason} "
            + "WHERE claim_id = #{claimId} AND status = 0")
    int markRejected(@Param("claimId") String claimId,
                     @Param("operatorName") String operatorName,
                     @Param("now") LocalDateTime now,
                     @Param("reason") String reason);

    @Update("UPDATE claim SET status = 4, audit_remark = #{reason} "
            + "WHERE claim_id = #{claimId} AND status = 0")
    int markCancelled(@Param("claimId") String claimId, @Param("reason") String reason);

    @Update("UPDATE claim SET status = 2, payout_no = #{payoutNo}, paid_at = #{paidAt} "
            + "WHERE claim_id = #{claimId} AND status = 1")
    int markPaid(@Param("claimId") String claimId,
                 @Param("payoutNo") String payoutNo,
                 @Param("paidAt") LocalDateTime paidAt);
}

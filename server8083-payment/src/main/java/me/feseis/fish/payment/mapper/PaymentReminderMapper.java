package me.feseis.fish.payment.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 催付提醒记录。到付 remind_type=1（1..6），退回运费欠费 remind_type=2（1..3）。
 */
public interface PaymentReminderMapper {

    @Insert("INSERT INTO payment_reminder (payment_id, remind_type, remind_no, send_channel, "
            + "target_phone, result, fail_reason) VALUES ("
            + "#{paymentId}, #{remindType}, #{remindNo}, #{sendChannel}, "
            + "#{targetPhone}, #{result}, #{failReason})")
    void insert(@Param("paymentId") String paymentId,
                @Param("remindType") int remindType,
                @Param("remindNo") int remindNo,
                @Param("sendChannel") int sendChannel,
                @Param("targetPhone") String targetPhone,
                @Param("result") int result,
                @Param("failReason") String failReason);

    @Select("SELECT COUNT(*) FROM payment_reminder WHERE payment_id = #{paymentId} "
            + "AND remind_type = #{remindType} AND remind_no = #{remindNo}")
    int exists(@Param("paymentId") String paymentId,
               @Param("remindType") int remindType,
               @Param("remindNo") int remindNo);
}

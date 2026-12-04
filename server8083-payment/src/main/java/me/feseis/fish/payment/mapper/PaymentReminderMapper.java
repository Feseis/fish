package me.feseis.fish.payment.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 催付提醒记录。到付 remind_type=1（1..6），退回运费欠费 remind_type=2（1..3）。
 * uk_payment_remind 保证同一支付单同一提醒序号只有一条记录，是发送前的抢占依据。
 */
public interface PaymentReminderMapper {

    /** 抢占插入：返回 1 表示本次抢到发送权，0 表示已被其他实例处理。 */
    @Insert("INSERT IGNORE INTO payment_reminder (payment_id, remind_type, remind_no, send_channel, "
            + "target_phone, result, fail_reason) VALUES ("
            + "#{paymentId}, #{remindType}, #{remindNo}, #{sendChannel}, "
            + "#{targetPhone}, #{result}, #{failReason})")
    int insertIgnore(@Param("paymentId") String paymentId,
                     @Param("remindType") int remindType,
                     @Param("remindNo") int remindNo,
                     @Param("sendChannel") int sendChannel,
                     @Param("targetPhone") String targetPhone,
                     @Param("result") int result,
                     @Param("failReason") String failReason);

    /** 回写抢占记录的发送结果（1成功 2失败）。 */
    @Update("UPDATE payment_reminder SET result = #{result}, fail_reason = #{failReason} "
            + "WHERE payment_id = #{paymentId} AND remind_type = #{remindType} "
            + "AND remind_no = #{remindNo}")
    int updateResult(@Param("paymentId") String paymentId,
                     @Param("remindType") int remindType,
                     @Param("remindNo") int remindNo,
                     @Param("result") int result,
                     @Param("failReason") String failReason);
}

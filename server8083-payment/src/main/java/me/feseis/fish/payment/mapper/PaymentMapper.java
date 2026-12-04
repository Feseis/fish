package me.feseis.fish.payment.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import me.feseis.fish.payment.mapper.model.PaymentRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface PaymentMapper {

    @Insert("INSERT INTO payment (payment_id, payment_no, biz_type, biz_id, payer_type, payer_account_id, "
            + "payer_phone, amount, pay_channel, pay_method, status, pay_token, next_remind_at, "
            + "expire_at) VALUES ("
            + "#{paymentId}, #{paymentNo}, #{bizType}, #{bizId}, #{payerType}, #{payerAccountId}, "
            + "#{payerPhone}, #{amount}, #{payChannel}, #{payMethod}, #{status}, #{payToken}, "
            + "#{nextRemindAt}, #{expireAt})")
    void insert(PaymentRow row);

    @Select("SELECT * FROM payment WHERE payment_id = #{paymentId}")
    Optional<PaymentRow> findById(@Param("paymentId") String paymentId);

    @Select("SELECT * FROM payment WHERE payment_no = #{paymentNo}")
    Optional<PaymentRow> findByPaymentNo(@Param("paymentNo") String paymentNo);

    @Select("SELECT * FROM payment WHERE pay_channel = #{payChannel} AND channel_trade_no = #{tradeNo}")
    Optional<PaymentRow> findByChannelTradeNo(@Param("payChannel") Integer payChannel,
                                              @Param("tradeNo") String tradeNo);

    /** 未终结的单：待支付、已支付、超时待介入。用于建单幂等。 */
    @Select("SELECT * FROM payment WHERE biz_type = #{bizType} AND biz_id = #{bizId} "
            + "AND status IN (1, 2, 6) ORDER BY created_at DESC")
    List<PaymentRow> findActiveByBiz(@Param("bizType") Integer bizType,
                                     @Param("bizId") String bizId);

    /** 该业务下的全部支付单。业务终止时按状态分流，不受未终结条件限制。 */
    @Select("SELECT * FROM payment WHERE biz_type = #{bizType} AND biz_id = #{bizId} "
            + "ORDER BY created_at DESC")
    List<PaymentRow> findByBizAll(@Param("bizType") Integer bizType,
                                  @Param("bizId") String bizId);

    @Update("UPDATE payment SET channel_pay_url = #{url} WHERE payment_id = #{paymentId}")
    int updateChannelPayUrl(@Param("paymentId") String paymentId, @Param("url") String url);

    /** 换渠道建单激活：临时非活跃单（status=3）转待支付并写渠道二维码。 */
    @Update("UPDATE payment SET status = 1, channel_pay_url = #{channelPayUrl} "
            + "WHERE payment_id = #{paymentId} AND status = 3")
    int activatePending(@Param("paymentId") String paymentId,
                        @Param("channelPayUrl") String channelPayUrl);

    /** 模拟支付成功：渠道流水写 MOCK 前缀，保证与沙箱的数据形态一致。 */
    @Update("UPDATE payment SET status = 2, paid_at = #{paidAt}, "
            + "channel_trade_no = CONCAT('MOCK-T-', payment_no), "
            + "paid_biz_key = CONCAT(biz_type, ':', biz_id), "
            + "channel_pay_url = NULL, pay_token = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND pay_channel = 1 AND status IN (1, 3, 6)")
    int mockPay(@Param("paymentId") String paymentId, @Param("paidAt") LocalDateTime paidAt);

    /** 重复支付：本单照常记已支付，但不写 paid_biz_key，等待人工退款。 */
    @Update("UPDATE payment SET status = 2, paid_at = #{paidAt}, "
            + "channel_trade_no = CONCAT('MOCK-T-', payment_no), "
            + "pay_remark = '重复支付，待人工退款', "
            + "channel_pay_url = NULL, pay_token = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND status IN (1, 3, 6)")
    int markDuplicatePaid(@Param("paymentId") String paymentId, @Param("paidAt") LocalDateTime paidAt);

    /** 渠道重复支付：真实渠道流水照常记账，但不占 paid_biz_key，等待人工退款。 */
    @Update("UPDATE payment SET status = 2, paid_at = #{paidAt}, channel_trade_no = #{tradeNo}, "
            + "pay_remark = '重复支付，待人工退款', "
            + "channel_pay_url = NULL, pay_token = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND status IN (1, 3, 6)")
    int markDuplicateChannelPaid(@Param("paymentId") String paymentId,
                                 @Param("tradeNo") String tradeNo,
                                 @Param("paidAt") LocalDateTime paidAt);

    /** 渠道确认支付成功。status 含 6 表示超时待介入的单也允许被渠道回调救回。 */
    @Update("UPDATE payment SET status = 2, paid_at = #{paidAt}, channel_trade_no = #{tradeNo}, "
            + "paid_biz_key = CONCAT(biz_type, ':', biz_id), "
            + "channel_pay_url = NULL, pay_token = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND status IN (1, 3, 6)")
    int applyPaid(@Param("paymentId") String paymentId,
                  @Param("tradeNo") String tradeNo,
                  @Param("paidAt") LocalDateTime paidAt);

    /** 关闭后迟到支付：记账但不占 paid_biz_key，退款由 5-3 处理。 */
    @Update("UPDATE payment SET status = 2, paid_at = #{paidAt}, channel_trade_no = #{tradeNo}, "
            + "pay_remark = '关闭后迟到支付', "
            + "channel_pay_url = NULL, pay_token = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND status = 4")
    int markLatePaid(@Param("paymentId") String paymentId,
                     @Param("tradeNo") String tradeNo,
                     @Param("paidAt") LocalDateTime paidAt);

    @Update("UPDATE payment SET status = 4, closed_at = #{closedAt}, pay_token = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND status IN (1, 3)")
    int close(@Param("paymentId") String paymentId, @Param("closedAt") LocalDateTime closedAt);

    /** 定时任务：取出已过期的寄付/预付待支付单；到付单交给 6 次催付收口，不在此提前关闭。 */
    @Select("SELECT * FROM payment WHERE status IN (1, 3) "
            + "AND (pay_method IS NULL OR pay_method <> 2) AND expire_at < #{now} "
            + "ORDER BY payment_id LIMIT #{limit}")
    List<PaymentRow> listExpiredForClose(@Param("now") LocalDateTime now,
                                         @Param("limit") int limit);

    /** 全额退款完成。只允许从已支付流转，重复调用影响行数为 0。 */
    @Update("UPDATE payment SET status = 5 WHERE payment_id = #{paymentId} AND status = 2")
    int markRefunded(@Param("paymentId") String paymentId);

    /** 到付催付：只取运单到付单，已到提醒时间且未满 6 次；退回运费走独立欠费催收。 */
    @Select("SELECT * FROM payment WHERE status = 1 AND biz_type = 1 AND pay_method = 2 "
            + "AND remind_count < 6 "
            + "AND next_remind_at IS NOT NULL AND next_remind_at <= #{now} "
            + "ORDER BY next_remind_at ASC LIMIT #{limit}")
    List<PaymentRow> findDueReminders(@Param("now") LocalDateTime now,
                                      @Param("limit") int limit);

    /** 催付抢占：仅当仍是期望次数且待支付时递增并顺延，避免并发重复发送。 */
    @Update("UPDATE payment SET remind_count = remind_count + 1, next_remind_at = #{nextRemindAt} "
            + "WHERE payment_id = #{paymentId} AND status = 1 AND remind_count = #{expectedCount}")
    int markRemindedIfCount(@Param("paymentId") String paymentId,
                            @Param("expectedCount") int expectedCount,
                            @Param("nextRemindAt") LocalDateTime nextRemindAt);

    /** 第 6 次催付前条件递增：仅当仍是第 5 次且待支付时生效，抢占本次收尾权。 */
    @Update("UPDATE payment SET remind_count = remind_count + 1 "
            + "WHERE payment_id = #{paymentId} AND status = 1 AND remind_count = 5")
    int incrementRemindCount(@Param("paymentId") String paymentId);

    /** 催付 6 次用尽：置超时待介入，等待人工处理。 */
    @Update("UPDATE payment SET status = 6, pay_token = NULL, next_remind_at = NULL, "
            + "pay_remark = '到付超时，待人工介入' "
            + "WHERE payment_id = #{paymentId} AND status = 1 AND remind_count >= 6")
    int markRemindExhausted(@Param("paymentId") String paymentId);

    /** 欠费：退回运费单关闭后按寄件人手机号查询。 */
    @Select("SELECT * FROM payment WHERE biz_type = 5 AND status = 4 AND payer_phone = #{phone} "
            + "ORDER BY closed_at DESC")
    List<PaymentRow> listArrearsByPhone(@Param("phone") String phone);

    /** 欠费催收：关闭超过指定时间的退回运费单。 */
    @Select("SELECT * FROM payment WHERE biz_type = 5 AND status = 4 "
            + "AND closed_at IS NOT NULL AND closed_at <= #{before} "
            + "ORDER BY closed_at ASC LIMIT #{limit}")
    List<PaymentRow> listArrearsForRemind(@Param("before") LocalDateTime before,
                                          @Param("limit") int limit);

    /** 欠费结清：重新开放原单，不新建支付单。 */
    @Update("UPDATE payment SET status = 1, closed_at = NULL, expire_at = #{expireAt}, "
            + "pay_token = #{payToken}, pay_remark = NULL, next_remind_at = NULL "
            + "WHERE payment_id = #{paymentId} AND status = 4 AND biz_type = 5")
    int reopenArrears(@Param("paymentId") String paymentId,
                      @Param("expireAt") LocalDateTime expireAt,
                      @Param("payToken") String payToken);
}

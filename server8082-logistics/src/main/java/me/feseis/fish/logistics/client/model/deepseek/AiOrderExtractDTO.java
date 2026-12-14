package me.feseis.fish.logistics.client.model.deepseek;

/**
 * DeepSeek 抽取结果。字段全部可空，只代表用户原话中的信息，不代表业务校验通过。
 */
public record AiOrderExtractDTO(
        Party sender,
        Party receiver,
        String itemName,
        String categoryName,
        String weightKg,
        String remark
) {

    public record Party(String name, String phone, String address) {
    }
}

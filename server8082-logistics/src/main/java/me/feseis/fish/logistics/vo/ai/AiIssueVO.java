package me.feseis.fish.logistics.vo.ai;

/**
 * 业务校验问题。code 为稳定标识，message 可直接展示给用户。
 */
public record AiIssueVO(String field, String code, String message) {
}

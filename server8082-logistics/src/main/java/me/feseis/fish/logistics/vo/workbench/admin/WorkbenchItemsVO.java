package me.feseis.fish.logistics.vo.workbench.admin;

import java.util.List;

/**
 * 无分页规则列表响应：{"items":[...]}。
 */
public record WorkbenchItemsVO<T>(List<T> items) {
}

package me.feseis.fish.logistics.vo.workbench.admin;

import java.util.List;

/**
 * 管理端分页响应：{items,total,page,size}。
 */
public record WorkbenchPageVO<T>(List<T> items, long total, int page, int size) {
}

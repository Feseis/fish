package me.feseis.fish.logistics.mapper.model;

import lombok.Data;

/**
 * 管理端字典行：四类字典表结构一致，统一映射为 id/name/enabled。
 */
@Data
public class DictAdminRow {
    private Integer id;
    private String name;
    private Integer enabled;
}

package me.feseis.fish.logistics.mapper;

import java.util.List;

import me.feseis.fish.logistics.mapper.model.ItemCategoryRow;
import org.apache.ibatis.annotations.Select;

public interface ItemCategoryMapper {

    @Select("SELECT item_category_id, category_name FROM item_category "
            + "WHERE enabled = 1 ORDER BY item_category_id")
    List<ItemCategoryRow> listEnabled();
}

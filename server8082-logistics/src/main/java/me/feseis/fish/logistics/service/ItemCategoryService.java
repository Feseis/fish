package me.feseis.fish.logistics.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.ItemCategoryMapper;
import me.feseis.fish.logistics.vo.item.ItemCategoryVO;
import org.springframework.stereotype.Service;

/**
 * 物品类别字典。只读启用项，不缓存。
 */
@Service
@RequiredArgsConstructor
public class ItemCategoryService {

    private final ItemCategoryMapper itemCategoryMapper;

    public List<ItemCategoryVO> listEnabled() {
        return itemCategoryMapper.listEnabled().stream()
                .map(row -> new ItemCategoryVO(row.getItemCategoryId(), row.getCategoryName()))
                .toList();
    }
}

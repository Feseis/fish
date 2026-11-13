package me.feseis.fish.logistics.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.service.ItemCategoryService;
import me.feseis.fish.logistics.vo.item.ItemCategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 物品类别字典，公开接口，供 App 下单页拉取。
 */
@RestController
@RequiredArgsConstructor
public class ItemCategoryController {

    private static final String CATEGORIES = "/logistics/item-categories";

    private final ItemCategoryService itemCategoryService;

    @GetMapping(CATEGORIES)
    public List<ItemCategoryVO> list() {
        return itemCategoryService.listEnabled();
    }
}

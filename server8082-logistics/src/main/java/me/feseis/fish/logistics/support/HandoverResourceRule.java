package me.feseis.fish.logistics.support;

import java.util.List;

import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import org.springframework.stereotype.Component;

/**
 * 交接单候选资源网点规则：只取线路起点网点。
 * 目的枢纽的资源不再参与，回程车调度见待办 F-20。
 */
@Component
public class HandoverResourceRule {

    public List<String> candidateSiteIds(TransportLineRow line) {
        return List.of(line.getOriginSiteId());
    }
}

package me.feseis.fish.logistics.support;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.TransportLineRow;
import org.springframework.stereotype.Component;

/**
 * 交接单候选资源网点规则：
 * 干线取起点；支线从营业网点发往枢纽时，允许起点网点或目的枢纽派车。
 */
@Component
@RequiredArgsConstructor
public class HandoverResourceRule {

    private static final int LINE_TYPE_BRANCH = 1;
    private static final int SITE_TYPE_BUSINESS = 1;
    private static final int SITE_TYPE_HUB = 2;

    private final SiteMapper siteMapper;

    public List<String> candidateSiteIds(TransportLineRow line) {
        List<String> siteIds = new ArrayList<>();
        siteIds.add(line.getOriginSiteId());
        if (!Integer.valueOf(LINE_TYPE_BRANCH).equals(line.getLineType())) {
            return siteIds;
        }
        SiteOptionRow origin = siteMapper.findById(line.getOriginSiteId()).orElse(null);
        SiteOptionRow dest = siteMapper.findById(line.getDestSiteId()).orElse(null);
        if (origin != null && dest != null
                && Integer.valueOf(SITE_TYPE_BUSINESS).equals(origin.getSiteType())
                && Integer.valueOf(SITE_TYPE_HUB).equals(dest.getSiteType())) {
            siteIds.add(dest.getSiteId());
        }
        return siteIds;
    }
}

package me.feseis.fish.logistics.service.workbench.admin;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WorkbenchLineAdminMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.WorkbenchLineAdminRow;
import me.feseis.fish.logistics.mapper.model.WorkbenchRouteAdminRow;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLineSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchLineVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchRouteSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchRouteVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端运输线路与路由规则维护。停用不删行。
 */
@Service
@RequiredArgsConstructor
public class LineAdminService {

    private static final int DEFAULT_SIZE = 100;
    private static final int SITE_BRANCH = 1;
    private static final int SITE_TRANSFER = 2;

    private final WorkbenchLineAdminMapper mapper;
    private final SiteMapper siteMapper;

    public WorkbenchPageVO<WorkbenchLineVO> listLines(Integer lineType, Integer enabled,
                                                      String keyword, Integer page, Integer size) {
        int currentPage = requirePage(page);
        int pageSize = requireSize(size);
        String normalizedKeyword = trimToNull(keyword);
        long total = mapper.countLines(lineType, enabled, normalizedKeyword);
        List<WorkbenchLineVO> items = mapper
                .listLines(lineType, enabled, normalizedKeyword, (currentPage - 1) * pageSize, pageSize)
                .stream().map(LineAdminService::toLineVO).toList();
        return new WorkbenchPageVO<>(items, total, currentPage, pageSize);
    }

    @Transactional
    public WorkbenchLineVO createLine(WorkbenchLineSaveReqVO req) {
        LineValidated validated = validateLine(req);
        ensureLineCodeFree(validated.lineCode(), null);
        ensureLineUnique(validated, null);
        String lineId = UUID.randomUUID().toString();
        try {
            mapper.insertLine(lineId, validated.lineCode(), validated.originSiteId(),
                    validated.destSiteId(), validated.lineType(), validated.transitHours());
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "线路编码或起终点组合已存在");
        }
        return toLineVO(requireLine(lineId));
    }

    @Transactional
    public WorkbenchLineVO updateLine(String lineId, WorkbenchLineSaveReqVO req) {
        requireLine(lineId);
        LineValidated validated = validateLine(req);
        ensureLineCodeFree(validated.lineCode(), lineId);
        ensureLineUnique(validated, lineId);
        try {
            mapper.updateLine(lineId, validated.lineCode(), validated.originSiteId(),
                    validated.destSiteId(), validated.lineType(), validated.transitHours());
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "线路编码或起终点组合已存在");
        }
        return toLineVO(requireLine(lineId));
    }

    public WorkbenchLineVO setLineEnabled(String lineId, Boolean enabled) {
        if (enabled == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "enabled 不能为空");
        }
        requireLine(lineId);
        mapper.setLineEnabled(lineId, enabled ? 1 : 0);
        return toLineVO(requireLine(lineId));
    }

    public WorkbenchPageVO<WorkbenchRouteVO> listRoutes(String siteCode, Integer enabled,
                                                        Integer page, Integer size) {
        int currentPage = requirePage(page);
        int pageSize = requireSize(size);
        long total = mapper.countRoutes(siteCode, enabled);
        List<WorkbenchRouteVO> items = mapper
                .listRoutes(siteCode, enabled, (currentPage - 1) * pageSize, pageSize)
                .stream().map(LineAdminService::toRouteVO).toList();
        return new WorkbenchPageVO<>(items, total, currentPage, pageSize);
    }

    @Transactional
    public WorkbenchRouteVO createRoute(WorkbenchRouteSaveReqVO req) {
        RouteValidated validated = validateRoute(req);
        ensureRouteUnique(validated, null);
        String routeId = UUID.randomUUID().toString();
        try {
            mapper.insertRoute(routeId, validated.currentSiteId(),
                    validated.destAdcodePrefix(), validated.lineId());
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "该网点已存在相同区划前缀的路由");
        }
        return toRouteVO(requireRoute(routeId));
    }

    @Transactional
    public WorkbenchRouteVO updateRoute(String routeId, WorkbenchRouteSaveReqVO req) {
        requireRoute(routeId);
        RouteValidated validated = validateRoute(req);
        ensureRouteUnique(validated, routeId);
        try {
            mapper.updateRoute(routeId, validated.currentSiteId(),
                    validated.destAdcodePrefix(), validated.lineId());
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "该网点已存在相同区划前缀的路由");
        }
        return toRouteVO(requireRoute(routeId));
    }

    public WorkbenchRouteVO setRouteEnabled(String routeId, Boolean enabled) {
        if (enabled == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "enabled 不能为空");
        }
        requireRoute(routeId);
        mapper.setRouteEnabled(routeId, enabled ? 1 : 0);
        return toRouteVO(requireRoute(routeId));
    }

    private void ensureLineCodeFree(String lineCode, String excludeId) {
        mapper.findLineByCode(lineCode)
                .filter(row -> excludeId == null || !row.getLineId().equals(excludeId))
                .ifPresent(row -> {
                    throw BizException.of(ErrorCode.DATA_CONFLICT, "线路编码已存在：" + lineCode);
                });
    }

    private void ensureLineUnique(LineValidated validated, String excludeId) {
        if (mapper.countSameLine(validated.originSiteId(), validated.destSiteId(),
                validated.lineType(), excludeId) > 0) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "同起终点同类型的线路已存在");
        }
    }

    private void ensureRouteUnique(RouteValidated validated, String excludeId) {
        if (mapper.countSameRoute(validated.currentSiteId(), validated.destAdcodePrefix(),
                excludeId) > 0) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "该网点已存在相同区划前缀的路由");
        }
    }

    private LineValidated validateLine(WorkbenchLineSaveReqVO req) {
        if (req == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请求体不能为空");
        }
        String lineCode = requireText(req.lineCode(), "线路编码", 24);
        if (req.lineType() == null || (req.lineType() != 1 && req.lineType() != 2)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "线路类型只能是 1支线 / 2干线");
        }
        if (req.transitHours() == null || req.transitHours() <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "标准时效必须大于 0 小时");
        }
        String originSiteId = requireText(req.originSiteId(), "起点网点", 36);
        String destSiteId = requireText(req.destSiteId(), "终点网点", 36);
        if (originSiteId.equals(destSiteId)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "起点与终点不能相同");
        }
        SiteOptionRow origin = siteMapper.findById(originSiteId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "起点网点不存在"));
        SiteOptionRow dest = siteMapper.findById(destSiteId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "终点网点不存在"));
        if (req.lineType() == 1) {
            boolean branch = (isType(origin, SITE_BRANCH) && isType(dest, SITE_TRANSFER))
                    || (isType(origin, SITE_TRANSFER) && isType(dest, SITE_BRANCH));
            if (!branch) {
                throw BizException.of(ErrorCode.INVALID_PARAM, "支线必须一端是营业网点、一端是转运中心");
            }
        } else if (!isType(origin, SITE_TRANSFER) || !isType(dest, SITE_TRANSFER)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "干线两端都必须是转运中心");
        }
        return new LineValidated(lineCode, originSiteId, destSiteId, req.lineType(), req.transitHours());
    }

    private RouteValidated validateRoute(WorkbenchRouteSaveReqVO req) {
        if (req == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请求体不能为空");
        }
        String currentSiteId = requireText(req.currentSiteId(), "当前网点", 36);
        String prefix = requireText(req.destAdcodePrefix(), "目的地区划前缀", 6);
        if (!prefix.matches("^(\\d{2}|\\d{4}|\\d{6})$")) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "目的地区划前缀必须为 2/4/6 位数字");
        }
        String lineId = requireText(req.transportLineId(), "下一跳线路", 36);
        WorkbenchLineAdminRow line = mapper.findLineById(lineId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "线路不存在"));
        if (line.getEnabled() == null || line.getEnabled() != 1) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "线路已停用，不能用于路由");
        }
        siteMapper.findById(currentSiteId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "网点不存在"));
        if (!currentSiteId.equals(line.getOriginSiteId())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "线路起点必须与当前网点一致");
        }
        return new RouteValidated(currentSiteId, prefix, lineId);
    }

    private WorkbenchLineAdminRow requireLine(String lineId) {
        return mapper.findLineById(lineId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "线路不存在"));
    }

    private WorkbenchRouteAdminRow requireRoute(String routeId) {
        return mapper.findRouteById(routeId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "路由不存在"));
    }

    private static boolean isType(SiteOptionRow site, int expected) {
        return site.getSiteType() != null && site.getSiteType() == expected;
    }

    private static WorkbenchLineVO toLineVO(WorkbenchLineAdminRow row) {
        return new WorkbenchLineVO(row.getLineId(), row.getLineCode(), row.getOriginSiteId(),
                row.getOriginSiteCode(), row.getOriginSiteName(), row.getDestSiteId(),
                row.getDestSiteCode(), row.getDestSiteName(), row.getLineType(),
                row.getTransitHours(), row.getEnabled());
    }

    private static WorkbenchRouteVO toRouteVO(WorkbenchRouteAdminRow row) {
        return new WorkbenchRouteVO(row.getRouteId(), row.getCurrentSiteId(), row.getSiteCode(),
                row.getSiteName(), row.getDestAdcodePrefix(), row.getLineId(), row.getLineCode(),
                row.getEnabled());
    }

    private static int requirePage(Integer page) {
        if (page == null) {
            return 1;
        }
        if (page < 1) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "page 必须大于等于 1");
        }
        return page;
    }

    private static int requireSize(Integer size) {
        if (size == null) {
            return DEFAULT_SIZE;
        }
        if (size < 1 || size > 100) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "size 必须在 1 到 100 之间");
        }
        return size;
    }

    private static String requireText(String value, String label, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, label + "不能为空");
        }
        String text = value.trim();
        if (text.length() > maxLength) {
            throw BizException.of(ErrorCode.INVALID_PARAM, label + "长度不能超过 " + maxLength);
        }
        return text;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String text = value.trim();
        return text.isEmpty() ? null : text;
    }

    private record LineValidated(String lineCode, String originSiteId, String destSiteId,
                                 Integer lineType, Integer transitHours) {
    }

    private record RouteValidated(String currentSiteId, String destAdcodePrefix, String lineId) {
    }
}

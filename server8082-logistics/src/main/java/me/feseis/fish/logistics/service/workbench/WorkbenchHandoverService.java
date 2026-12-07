package me.feseis.fish.logistics.service.workbench;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.properties.WorkbenchProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.WorkbenchQueryMapper;
import me.feseis.fish.logistics.mapper.model.WorkbenchHandoverRow;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchHandoverDetailRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchHandoverItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchHandoverListRespVO;
import org.springframework.stereotype.Service;

/**
 * 管理端交接单查询与超时判定。写操作仍在 App 与封单入口，这里只读。
 */
@Service
@RequiredArgsConstructor
public class WorkbenchHandoverService {

    private static final int MAX_PAGE_SIZE = 100;

    private final WorkbenchQueryMapper queryMapper;
    private final HandoverMapper handoverMapper;
    private final WorkbenchProperties properties;

    public WorkbenchHandoverListRespVO list(String siteCode, Integer status, Integer direction,
                                            String keyword, LocalDate from, LocalDate to,
                                            int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        LocalDateTime fromTime = from == null ? null : from.atStartOfDay();
        LocalDateTime toTime = to == null ? null : to.plusDays(1).atStartOfDay();
        List<WorkbenchHandoverRow> rows = queryMapper.listHandovers(siteCode, status, direction,
                keyword, fromTime, toTime, (safePage - 1) * safeSize, safeSize);
        long total = queryMapper.countHandovers(siteCode, status, direction, keyword,
                fromTime, toTime);
        LocalDateTime now = LocalDateTime.now();
        List<WorkbenchHandoverItemVO> items = rows.stream()
                .map(row -> toItem(row, now))
                .toList();
        return new WorkbenchHandoverListRespVO(items, total, safePage, safeSize);
    }

    public WorkbenchHandoverDetailRespVO detail(String handoverId) {
        WorkbenchHandoverRow row = queryMapper.findHandover(handoverId);
        if (row == null) {
            throw BizException.of(ErrorCode.HANDOVER_NOT_FOUND);
        }
        Overdue overdue = overdue(row, LocalDateTime.now());
        List<WorkbenchHandoverDetailRespVO.Item> items = handoverMapper.listItems(handoverId).stream()
                .map(item -> new WorkbenchHandoverDetailRespVO.Item(
                        item.getWaybillId(), item.getWaybillNo(), item.getLoadedAt(),
                        item.getLoadedAt() != null))
                .toList();
        return new WorkbenchHandoverDetailRespVO(
                row.getHandoverId(), row.getHandoverNo(), row.getLineCode(), row.getDirection(),
                row.getFromSiteCode(), row.getFromSiteName(),
                row.getToSiteCode(), row.getToSiteName(),
                row.getDriverName(), row.getDriverStaffId(), row.getDriverStaffNo(),
                row.getDriverPhone(), row.getDriverSiteCode(), row.getDriverSiteName(),
                row.getDriverCurrentSiteCode(), row.getDriverCurrentSiteName(),
                row.getVehiclePlate(), row.getStatus(), row.getTransitHours(),
                intValue(row.getTotalItems()), intValue(row.getLoadedItems()),
                row.getCreatedAt(), row.getDepartedAt(), row.getArrivedAt(),
                overdue.overdue(), overdue.minutes(), items);
    }

    private WorkbenchHandoverItemVO toItem(WorkbenchHandoverRow row, LocalDateTime now) {
        Overdue overdue = overdue(row, now);
        return new WorkbenchHandoverItemVO(
                row.getHandoverId(), row.getHandoverNo(), row.getLineCode(), row.getDirection(),
                row.getFromSiteCode(), row.getFromSiteName(),
                row.getToSiteCode(), row.getToSiteName(),
                row.getDriverName(), row.getDriverStaffId(), row.getDriverStaffNo(),
                row.getDriverPhone(), row.getDriverSiteCode(), row.getDriverSiteName(),
                row.getDriverCurrentSiteCode(), row.getDriverCurrentSiteName(),
                row.getVehiclePlate(), row.getStatus(), row.getTransitHours(),
                intValue(row.getTotalItems()), intValue(row.getLoadedItems()),
                row.getCreatedAt(), row.getDepartedAt(), row.getArrivedAt(),
                overdue.overdue(), overdue.minutes());
    }

    private Overdue overdue(WorkbenchHandoverRow row, LocalDateTime now) {
        Integer status = row.getStatus();
        LocalDateTime deadline = null;
        if (status != null && status == 0 && row.getCreatedAt() != null) {
            deadline = row.getCreatedAt().plusHours(properties.pendingTimeoutHours());
        } else if (status != null && status == 1 && row.getDepartedAt() != null
                && row.getTransitHours() != null) {
            deadline = row.getDepartedAt().plusHours(row.getTransitHours());
        }
        if (deadline == null || !now.isAfter(deadline)) {
            return new Overdue(false, null);
        }
        return new Overdue(true, Duration.between(deadline, now).toMinutes());
    }

    private static int intValue(Integer value) {
        return value == null ? 0 : value;
    }

    private record Overdue(boolean overdue, Long minutes) {
    }
}

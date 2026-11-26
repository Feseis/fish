package me.feseis.fish.logistics.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.model.StaffHandoverRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.support.StaffGuard;
import me.feseis.fish.logistics.vo.staff.StaffHandoverRespVO;
import org.springframework.stereotype.Service;

/**
 * 司机工作台：查看分配给自己的交接单与清单。
 */
@Service
@RequiredArgsConstructor
public class StaffHandoverService {

    private static final int STAFF_ROLE_DRIVER = 3;

    private final HandoverMapper handoverMapper;
    private final StaffGuard staffGuard;

    public List<StaffHandoverRespVO> list(String accountId) {
        StaffRow staff = requireDriver(accountId);
        return handoverMapper.listActiveByDriver(staff.getLogisticsStaffId()).stream()
                .map(row -> toResponse(row, List.of()))
                .toList();
    }

    public StaffHandoverRespVO detail(String accountId, String handoverId) {
        StaffRow staff = requireDriver(accountId);
        StaffHandoverRow row = handoverMapper
                .findActiveByDriver(handoverId, staff.getLogisticsStaffId())
                .orElseThrow(() -> BizException.of(ErrorCode.HANDOVER_NOT_FOUND));
        List<StaffHandoverRespVO.Item> items = handoverMapper.listItems(handoverId).stream()
                .map(item -> new StaffHandoverRespVO.Item(
                        item.getWaybillId(), item.getWaybillNo(), item.getLoadedAt()))
                .toList();
        return toResponse(row, items);
    }

    private StaffRow requireDriver(String accountId) {
        StaffRow staff = staffGuard.requireOnDuty(accountId);
        if (!Integer.valueOf(STAFF_ROLE_DRIVER).equals(staff.getStaffRole())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "需要司机岗位");
        }
        return staff;
    }

    private static StaffHandoverRespVO toResponse(StaffHandoverRow row,
                                                  List<StaffHandoverRespVO.Item> items) {
        return new StaffHandoverRespVO(
                row.getHandoverId(),
                row.getHandoverNo(),
                row.getLineCode(),
                row.getFromSiteId(),
                row.getFromSiteName(),
                row.getToSiteId(),
                row.getToSiteName(),
                row.getStatus(),
                statusName(row.getStatus()),
                row.getDirection(),
                row.getVehiclePlate(),
                row.getDriverName(),
                row.getDepartedAt(),
                row.getArrivedAt(),
                row.getTotalItems(),
                row.getLoadedItems(),
                items);
    }

    private static String statusName(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 0 -> "待发车";
            case 1 -> "运输中";
            case 2 -> "已到达";
            default -> "未知";
        };
    }
}

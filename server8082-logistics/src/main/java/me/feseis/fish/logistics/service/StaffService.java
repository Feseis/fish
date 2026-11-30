package me.feseis.fish.logistics.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.StaffMapper;
import me.feseis.fish.logistics.mapper.StaffTrainingMapper;
import me.feseis.fish.logistics.mapper.WaybillMapper;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.StaffRow;
import me.feseis.fish.logistics.vo.staff.StaffMeRespVO;
import me.feseis.fish.logistics.vo.waybill.WaybillDetailRespVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 员工工作台查询：当前身份与待揽收任务。只读，不改运单状态。
 */
@Service
@RequiredArgsConstructor
public class StaffService {

    private static final int STAFF_ROLE_COURIER = 1;
    private static final int SITE_TYPE_BUSINESS = 1;
    private static final int MAX_PAGE_SIZE = 50;

    private final StaffMapper staffMapper;
    private final StaffTrainingMapper staffTrainingMapper;
    private final SiteMapper siteMapper;
    private final WaybillMapper waybillMapper;

    /** 姓名变更同步：员工表与培训记录都按账号更新，无记录视为成功。 */
    @Transactional
    public void syncName(String accountId, String newName) {
        String name = newName == null ? null : newName.trim();
        if (name == null || name.isEmpty()) {
            return;
        }
        staffMapper.updateNameByAccountId(accountId, name);
        staffTrainingMapper.updateTraineeNameByAccountId(accountId, name);
    }

    public StaffMeRespVO me(String accountId) {
        StaffRow staff = this.requireStaff(accountId);
        SiteOptionRow site = this.requireSite(staff.getLogisticsSiteId());
        return new StaffMeRespVO(
                staff.getLogisticsStaffId(),
                staff.getStaffNo(),
                staff.getStaffName(),
                staff.getStaffRole(),
                site.getSiteId(),
                site.getSiteCode(),
                site.getSiteName(),
                site.getSiteType());
    }

    public List<WaybillDetailRespVO> pickupList(String accountId, int page, int size) {
        StaffRow staff = this.requireStaff(accountId);
        SiteOptionRow site = this.requireSite(staff.getLogisticsSiteId());
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持揽收");
        }
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        return waybillMapper.listPickupBySite(staff.getLogisticsSiteId(),
                        (safePage - 1) * safeSize, safeSize)
                .stream()
                .map(row -> WaybillService.toDetail(row, null, false))
                .toList();
    }

    public List<WaybillDetailRespVO> deliveryList(String accountId, int page, int size) {
        StaffRow staff = this.requireStaff(accountId);
        SiteOptionRow site = this.requireSite(staff.getLogisticsSiteId());
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持派送");
        }
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        return waybillMapper.listDeliveryBySitePaged(staff.getLogisticsSiteId(),
                        (safePage - 1) * safeSize, safeSize)
                .stream()
                .map(row -> WaybillService.toDetail(row, null, false))
                .toList();
    }

    /** 本网点待退回签收：退回运单已到寄件网点。 */
    public List<WaybillDetailRespVO> returnSignList(String accountId) {
        StaffRow staff = this.requireStaff(accountId);
        SiteOptionRow site = this.requireSite(staff.getLogisticsSiteId());
        if (!Integer.valueOf(STAFF_ROLE_COURIER).equals(staff.getStaffRole())
                || !Integer.valueOf(SITE_TYPE_BUSINESS).equals(site.getSiteType())) {
            throw BizException.of(ErrorCode.STAFF_FORBIDDEN, "当前岗位不支持退回签收");
        }
        return waybillMapper.listReturnSignBySite(staff.getLogisticsSiteId())
                .stream()
                .map(row -> WaybillService.toDetail(row, null, false))
                .toList();
    }

    private StaffRow requireStaff(String accountId) {
        return staffMapper.findOnDutyByAccountId(accountId)
                .orElseThrow(() -> BizException.of(ErrorCode.STAFF_FORBIDDEN));
    }

    private SiteOptionRow requireSite(String siteId) {
        return siteMapper.findById(siteId)
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
    }
}

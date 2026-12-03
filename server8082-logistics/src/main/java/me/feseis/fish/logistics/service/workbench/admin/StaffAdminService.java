package me.feseis.fish.logistics.service.workbench.admin;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WorkbenchStaffAdminMapper;
import me.feseis.fish.logistics.mapper.model.WorkbenchStaffAdminRow;
import me.feseis.fish.logistics.service.StaffTrainingService;
import me.feseis.fish.logistics.vo.staff.StaffTrainingIssueReqVO;
import me.feseis.fish.logistics.vo.staff.StaffTrainingIssueRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchStaffUpdateReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchStaffVO;
import org.springframework.stereotype.Service;

/**
 * 管理端员工列表、角色归属调整与离职复职。不做物理删除。
 */
@Service
@RequiredArgsConstructor
public class StaffAdminService {

    private static final int DEFAULT_SIZE = 20;

    private final WorkbenchStaffAdminMapper mapper;
    private final SiteMapper siteMapper;
    private final StaffTrainingService staffTrainingService;

    public WorkbenchPageVO<WorkbenchStaffVO> list(String siteCode, Integer role, Integer enabled,
                                                  String keyword, Integer page, Integer size) {
        int currentPage = requirePage(page);
        int pageSize = requireSize(size, DEFAULT_SIZE);
        String normalizedKeyword = trimToNull(keyword);
        long total = mapper.count(siteCode, role, enabled, normalizedKeyword);
        List<WorkbenchStaffVO> items = mapper
                .list(siteCode, role, enabled, normalizedKeyword, (currentPage - 1) * pageSize, pageSize)
                .stream().map(StaffAdminService::toVO).toList();
        return new WorkbenchPageVO<>(items, total, currentPage, pageSize);
    }

    public WorkbenchStaffVO update(String staffId, WorkbenchStaffUpdateReqVO req) {
        if (req == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请求体不能为空");
        }
        if (req.staffRole() == null || req.staffRole() < 1 || req.staffRole() > 3) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "角色只能是 1快递员 / 2客服 / 3司机");
        }
        String siteId = requireText(req.siteId(), "归属网点", 36);
        siteMapper.findById(siteId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "网点不存在"));
        requireRow(staffId);
        mapper.updateRoleAndSite(staffId, req.staffRole(), siteId);
        return toVO(requireRow(staffId));
    }

    public WorkbenchStaffVO setEnabled(String staffId, Boolean enabled) {
        if (enabled == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "enabled 不能为空");
        }
        requireRow(staffId);
        if (enabled) {
            mapper.reactivate(staffId);
        } else {
            mapper.deactivate(staffId);
        }
        return toVO(requireRow(staffId));
    }

    public StaffTrainingIssueRespVO issueTraining(StaffTrainingIssueReqVO req) {
        return staffTrainingService.issue(req);
    }

    private WorkbenchStaffAdminRow requireRow(String staffId) {
        return mapper.findById(staffId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "员工不存在"));
    }

    private static WorkbenchStaffVO toVO(WorkbenchStaffAdminRow row) {
        return new WorkbenchStaffVO(row.getStaffId(), row.getStaffNo(), row.getStaffName(),
                row.getStaffPhone(), row.getStaffRole(), row.getSiteId(), row.getSiteCode(),
                row.getSiteName(), row.getEnabled(), row.getHiredAt(), row.getLeftAt());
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

    private static int requireSize(Integer size, int defaultSize) {
        if (size == null) {
            return defaultSize;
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
}

package me.feseis.fish.logistics.service.workbench.admin;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.HandoverMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.WorkbenchVehicleAdminMapper;
import me.feseis.fish.logistics.mapper.model.WorkbenchVehicleAdminRow;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchPageVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchVehicleSaveReqVO;
import me.feseis.fish.logistics.vo.workbench.admin.WorkbenchVehicleVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端车辆列表、增改与状态切换。停用不删行；改归属前校验是否有未完成交接单。
 */
@Service
@RequiredArgsConstructor
public class VehicleAdminService {

    private static final int DEFAULT_SIZE = 20;
    private static final int STATUS_NORMAL = 1;

    private final WorkbenchVehicleAdminMapper mapper;
    private final SiteMapper siteMapper;
    private final HandoverMapper handoverMapper;

    public WorkbenchPageVO<WorkbenchVehicleVO> list(String siteCode, Integer status,
                                                    String keyword, Integer page, Integer size) {
        int currentPage = requirePage(page);
        int pageSize = requireSize(size, DEFAULT_SIZE);
        String normalizedKeyword = trimToNull(keyword);
        long total = mapper.count(siteCode, status, normalizedKeyword);
        List<WorkbenchVehicleVO> items = mapper
                .list(siteCode, status, normalizedKeyword, (currentPage - 1) * pageSize, pageSize)
                .stream().map(VehicleAdminService::toVO).toList();
        return new WorkbenchPageVO<>(items, total, currentPage, pageSize);
    }

    @Transactional
    public WorkbenchVehicleVO create(WorkbenchVehicleSaveReqVO req) {
        Validated validated = validate(req);
        try {
            mapper.insert(UUID.randomUUID().toString(), validated.plateNo(), validated.vehicleType(),
                    validated.loadWeight(), validated.siteId(), validated.siteId(), STATUS_NORMAL);
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "车牌号已存在：" + validated.plateNo());
        }
        return findByPlate(validated.plateNo());
    }

    @Transactional
    public WorkbenchVehicleVO update(String vehicleId, WorkbenchVehicleSaveReqVO req) {
        WorkbenchVehicleAdminRow current = requireRow(vehicleId);
        Validated validated = validate(req);
        mapper.findByPlate(validated.plateNo())
                .filter(row -> !row.getVehicleId().equals(vehicleId))
                .ifPresent(row -> {
                    throw BizException.of(ErrorCode.DATA_CONFLICT, "车牌号已存在：" + validated.plateNo());
                });
        boolean siteChanged = !validated.siteId().equals(current.getSiteId());
        if (siteChanged && handoverMapper.countActiveByVehicle(vehicleId) > 0) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "该车辆存在未完成的交接单，不能变更归属网点");
        }
        try {
            mapper.update(vehicleId, validated.plateNo(), validated.vehicleType(),
                    validated.loadWeight(), validated.siteId());
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "车牌号已存在：" + validated.plateNo());
        }
        if (siteChanged) {
            mapper.updateCurrentSite(vehicleId, validated.siteId());
        }
        return toVO(requireRow(vehicleId));
    }

    public WorkbenchVehicleVO setStatus(String vehicleId, Integer status) {
        if (status == null || status < 1 || status > 3) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "状态只能是 1可用 / 2维修 / 3停用");
        }
        requireRow(vehicleId);
        mapper.updateStatus(vehicleId, status);
        return toVO(requireRow(vehicleId));
    }

    private WorkbenchVehicleAdminRow requireRow(String vehicleId) {
        return mapper.findById(vehicleId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "车辆不存在"));
    }

    private WorkbenchVehicleVO findByPlate(String plateNo) {
        WorkbenchVehicleAdminRow row = mapper.findByPlate(plateNo)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "车辆不存在"));
        return toVO(row);
    }

    private Validated validate(WorkbenchVehicleSaveReqVO req) {
        if (req == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "请求体不能为空");
        }
        String plateNo = requireText(req.plateNo(), "车牌号", 16);
        if (req.vehicleType() == null || req.vehicleType() < 1 || req.vehicleType() > 3) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "车辆类型只能是 1面包车 / 2厢式货车 / 3卡车");
        }
        if (req.loadWeight() == null || req.loadWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "核定载重必须大于 0");
        }
        String siteId = requireText(req.siteId(), "归属网点", 36);
        siteMapper.findById(siteId)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "网点不存在"));
        return new Validated(plateNo, req.vehicleType(), req.loadWeight(), siteId);
    }

    private static WorkbenchVehicleVO toVO(WorkbenchVehicleAdminRow row) {
        return new WorkbenchVehicleVO(row.getVehicleId(), row.getPlateNo(), row.getVehicleType(),
                row.getLoadWeight(), row.getSiteId(), row.getSiteCode(), row.getSiteName(),
                row.getStatus(), row.getCurrentSiteId(), row.getCurrentSiteCode(),
                row.getCurrentSiteName());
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

    private record Validated(String plateNo, Integer vehicleType, BigDecimal loadWeight, String siteId) {
    }
}

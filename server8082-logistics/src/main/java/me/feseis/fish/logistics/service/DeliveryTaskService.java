package me.feseis.fish.logistics.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.DeliveryTaskMapper;
import me.feseis.fish.logistics.mapper.SiteMapper;
import me.feseis.fish.logistics.mapper.model.DeliveryCourierRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskItemDetailRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskListRow;
import me.feseis.fish.logistics.mapper.model.DeliveryTaskRow;
import me.feseis.fish.logistics.mapper.model.SiteOptionRow;
import me.feseis.fish.logistics.mapper.model.WaybillRow;
import me.feseis.fish.logistics.support.DeliveryTaskNoGenerator;
import me.feseis.fish.logistics.vo.workbench.DeliveryCourierVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryPlanRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskCreateRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskListRespVO;
import me.feseis.fish.logistics.vo.workbench.DeliveryTaskVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 网点工作台派送任务：候选查询、按区县自动均衡规划、建任务、列表、详情与作废。
 */
@Service
@RequiredArgsConstructor
public class DeliveryTaskService {

    private static final int MAX_ITEMS_PER_TASK = 100;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String OTHER_DISTRICT = "其他";

    private final SiteMapper siteMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;
    private final DeliveryTaskNoGenerator deliveryTaskNoGenerator;

    public List<DeliveryCourierVO> couriers(String siteCode) {
        SiteOptionRow site = requireSite(siteCode);
        return deliveryTaskMapper.listCouriers(site.getSiteId()).stream()
                .map(row -> new DeliveryCourierVO(row.getStaffId(), row.getStaffNo(),
                        row.getStaffName(), row.getStaffPhone()))
                .toList();
    }

    /** 只读预览：不落库，不占用运单。 */
    public DeliveryPlanRespVO plan(String siteCode) {
        SiteOptionRow site = requireSite(siteCode);
        List<WaybillRow> candidates = deliveryTaskMapper.listCandidates(site.getSiteId());
        if (candidates.isEmpty()) {
            return new DeliveryPlanRespVO(site.getSiteCode(), 0, List.of());
        }
        List<DeliveryCourierRow> couriers = deliveryTaskMapper.listCouriers(site.getSiteId());
        if (couriers.isEmpty()) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "本站没有在职快递员");
        }
        List<PlanTask> tasks = buildPlan(candidates, couriers);
        return new DeliveryPlanRespVO(site.getSiteCode(), candidates.size(),
                tasks.stream().map(DeliveryTaskService::toPlanTask).toList());
    }

    @Transactional
    public DeliveryTaskCreateRespVO create(String siteCode, String operatorName) {
        SiteOptionRow site = requireSite(siteCode);
        List<WaybillRow> candidates = deliveryTaskMapper.listCandidates(site.getSiteId());
        if (candidates.isEmpty()) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "本站暂无可派送运单");
        }
        List<DeliveryCourierRow> couriers = deliveryTaskMapper.listCouriers(site.getSiteId());
        if (couriers.isEmpty()) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "本站没有在职快递员");
        }

        List<DeliveryTaskCreateRespVO.Result> results = new ArrayList<>();
        try {
            for (PlanTask planTask : buildPlan(candidates, couriers)) {
                DeliveryTaskRow task = new DeliveryTaskRow();
                task.setDeliveryTaskId(UUID.randomUUID().toString());
                task.setDeliveryTaskNo(deliveryTaskNoGenerator.next());
                task.setSiteId(site.getSiteId());
                task.setCourierStaffId(planTask.courier().getStaffId());
                task.setCourierName(planTask.courier().getStaffName());
                task.setCourierPhone(planTask.courier().getStaffPhone());
                task.setAreaSummary(planTask.areaSummary());
                task.setStatus(0);
                task.setCreatedByName(operatorName);
                deliveryTaskMapper.insertTask(task);

                List<WaybillRow> sorted = sortForManifest(planTask.waybills());
                for (int i = 0; i < sorted.size(); i++) {
                    deliveryTaskMapper.insertItem(task.getDeliveryTaskId(),
                            sorted.get(i).getWaybillId(), i + 1);
                }
                results.add(new DeliveryTaskCreateRespVO.Result(task.getDeliveryTaskId(),
                        task.getDeliveryTaskNo(), task.getCourierName(), sorted.size(), true, null));
            }
        } catch (DataIntegrityViolationException e) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID,
                    "存在运单已被其他派送任务占用，请刷新后重试");
        }
        return new DeliveryTaskCreateRespVO(site.getSiteCode(), results);
    }

    public DeliveryTaskListRespVO list(String siteCode, Integer status, String keyword,
                                       int page, int size) {
        SiteOptionRow site = requireSite(siteCode);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1);
        String filterKeyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
        List<DeliveryTaskVO> items = deliveryTaskMapper.listTasks(site.getSiteId(), status,
                        filterKeyword, (safePage - 1) * safeSize, safeSize).stream()
                .map(row -> toVO(row, List.of()))
                .toList();
        long total = deliveryTaskMapper.countTasks(site.getSiteId(), status, filterKeyword);
        return new DeliveryTaskListRespVO(items, total, safePage, safeSize);
    }

    public DeliveryTaskVO detail(String deliveryTaskId) {
        DeliveryTaskListRow row = deliveryTaskMapper.findDetail(deliveryTaskId)
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        return toVO(row, listItems(deliveryTaskId));
    }

    @Transactional
    public DeliveryTaskVO voidTask(String deliveryTaskId) {
        DeliveryTaskRow task = deliveryTaskMapper.findByIdForUpdate(deliveryTaskId)
                .orElseThrow(() -> BizException.of(ErrorCode.DELIVERY_TASK_NOT_FOUND));
        if (!Integer.valueOf(0).equals(task.getStatus())) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "仅待派送任务可作废");
        }
        if (deliveryTaskMapper.markVoided(deliveryTaskId) != 1) {
            throw BizException.of(ErrorCode.DELIVERY_TASK_STATUS_INVALID, "任务状态已变更，请刷新后重试");
        }
        deliveryTaskMapper.releaseItems(deliveryTaskId);
        return detail(deliveryTaskId);
    }

    /** 区县分组、票数降序，每组交给当前已分配票数最少的快递员；同快递员结果按 100 票拆分。 */
    private static List<PlanTask> buildPlan(List<WaybillRow> candidates,
                                            List<DeliveryCourierRow> couriers) {
        Map<String, List<WaybillRow>> groups = new LinkedHashMap<>();
        for (WaybillRow waybill : candidates) {
            groups.computeIfAbsent(districtOf(waybill), key -> new ArrayList<>()).add(waybill);
        }
        List<Map.Entry<String, List<WaybillRow>>> ordered = new ArrayList<>(groups.entrySet());
        ordered.sort((left, right) -> Integer.compare(right.getValue().size(), left.getValue().size()));

        long[] assigned = new long[couriers.size()];
        Map<String, List<WaybillRow>> byCourier = new LinkedHashMap<>();
        for (DeliveryCourierRow courier : couriers) {
            byCourier.put(courier.getStaffId(), new ArrayList<>());
        }
        for (Map.Entry<String, List<WaybillRow>> entry : ordered) {
            int target = 0;
            for (int i = 1; i < couriers.size(); i++) {
                if (assigned[i] < assigned[target]) {
                    target = i;
                }
            }
            assigned[target] += entry.getValue().size();
            byCourier.get(couriers.get(target).getStaffId()).addAll(entry.getValue());
        }

        List<PlanTask> tasks = new ArrayList<>();
        for (DeliveryCourierRow courier : couriers) {
            List<WaybillRow> list = byCourier.get(courier.getStaffId());
            if (list.isEmpty()) {
                continue;
            }
            List<WaybillRow> sorted = sortForManifest(list);
            for (int start = 0; start < sorted.size(); start += MAX_ITEMS_PER_TASK) {
                List<WaybillRow> chunk = sorted.subList(start,
                        Math.min(start + MAX_ITEMS_PER_TASK, sorted.size()));
                tasks.add(new PlanTask(courier, summarizeArea(chunk), List.copyOf(chunk)));
            }
        }
        return tasks;
    }

    private static List<WaybillRow> sortForManifest(List<WaybillRow> waybills) {
        List<WaybillRow> sorted = new ArrayList<>(waybills);
        sorted.sort(Comparator.comparing((WaybillRow row) -> districtOf(row))
                .thenComparing(row -> nullSafe(isReturn(row)
                        ? row.getSenderDetailAddr() : row.getReceiverDetailAddr()))
                .thenComparing(WaybillRow::getWaybillId));
        return sorted;
    }

    private static String summarizeArea(List<WaybillRow> waybills) {
        Set<String> districts = new LinkedHashSet<>();
        for (WaybillRow waybill : waybills) {
            districts.add(districtOf(waybill));
        }
        return String.join(" / ", districts);
    }

    private static String districtOf(WaybillRow waybill) {
        String district = isReturn(waybill)
                ? waybill.getSenderDistrict() : waybill.getReceiverDistrict();
        return district == null || district.isBlank() ? OTHER_DISTRICT : district;
    }

    private static boolean isReturn(WaybillRow waybill) {
        Integer bizStatus = waybill.getBizStatus();
        return bizStatus != null && bizStatus >= 2;
    }

    static int itemTypeOf(Integer bizStatus) {
        return bizStatus != null && bizStatus >= 2 ? 2 : 1;
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private static DeliveryPlanRespVO.Task toPlanTask(PlanTask task) {
        return new DeliveryPlanRespVO.Task(
                task.courier().getStaffId(),
                task.courier().getStaffName(),
                task.areaSummary(),
                task.waybills().size(),
                task.waybills().stream()
                        .map(row -> new DeliveryPlanRespVO.Waybill(row.getWaybillId(),
                                row.getWaybillNo(), itemTypeOf(row.getBizStatus()),
                                districtOf(row)))
                        .toList());
    }

    private List<DeliveryTaskVO.Item> listItems(String deliveryTaskId) {
        return deliveryTaskMapper.listItems(deliveryTaskId).stream()
                .map(DeliveryTaskService::toItem)
                .toList();
    }

    private static DeliveryTaskVO.Item toItem(DeliveryTaskItemDetailRow row) {
        return new DeliveryTaskVO.Item(
                row.getWaybillId(),
                row.getWaybillNo(),
                row.getSortNo(),
                itemTypeOf(row.getBizStatus()),
                row.getReceiverName(),
                row.getReceiverPhone(),
                row.getReceiverAddress(),
                row.getItemName(),
                row.getItemWeight(),
                row.getPayMethod(),
                row.getRequiresReceiverCode(),
                row.getResult(),
                resultName(row.getResult()),
                row.getFinishedAt());
    }

    static DeliveryTaskVO toVO(DeliveryTaskListRow row, List<DeliveryTaskVO.Item> items) {
        return new DeliveryTaskVO(
                row.getDeliveryTaskId(),
                row.getDeliveryTaskNo(),
                row.getSiteCode(),
                row.getCourierStaffId(),
                row.getCourierName(),
                row.getCourierPhone(),
                row.getAreaSummary(),
                row.getStatus(),
                statusName(row.getStatus()),
                row.getTotalItems(),
                row.getSignedItems(),
                row.getFailedItems(),
                row.getCreatedAt(),
                row.getStartedAt(),
                row.getCompletedAt(),
                items);
    }

    static String statusName(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 0 -> "待派送";
            case 1 -> "派送中";
            case 2 -> "已完成";
            case 3 -> "已作废";
            default -> "未知";
        };
    }

    static String resultName(Integer result) {
        if (result == null) {
            return "待处理";
        }
        return switch (result) {
            case 1 -> "已签收";
            case 2 -> "投递失败";
            case 3 -> "异常跳过";
            default -> "未知";
        };
    }

    private SiteOptionRow requireSite(String siteCode) {
        return siteMapper.findByCode(siteCode)
                .orElseThrow(() -> BizException.of(ErrorCode.SITE_NOT_FOUND));
    }

    private record PlanTask(DeliveryCourierRow courier, String areaSummary,
                            List<WaybillRow> waybills) {
    }
}

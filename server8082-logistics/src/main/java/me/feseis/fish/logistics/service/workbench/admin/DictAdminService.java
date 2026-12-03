package me.feseis.fish.logistics.service.workbench.admin;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import me.feseis.fish.logistics.mapper.WorkbenchDictAdminMapper;
import me.feseis.fish.logistics.mapper.model.DictAdminRow;
import me.feseis.fish.logistics.vo.workbench.admin.DictItemVO;
import me.feseis.fish.logistics.vo.workbench.admin.DictListRespVO;
import me.feseis.fish.logistics.vo.workbench.admin.DictSaveReqVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 管理端四类字典维护。只启停不删行，名称去重。
 */
@Service
@RequiredArgsConstructor
public class DictAdminService {

    private final WorkbenchDictAdminMapper mapper;

    public DictListRespVO list(String type) {
        DictType dict = DictType.resolve(type);
        List<DictItemVO> items = mapper.list(dict.tableName, dict.idColumn, dict.nameColumn)
                .stream().map(DictAdminService::toVO).toList();
        return new DictListRespVO(items, items.size(), 1, items.size());
    }

    public DictItemVO create(String type, DictSaveReqVO req) {
        DictType dict = DictType.resolve(type);
        String name = requireName(req);
        ensureNameFree(dict, name, null);
        try {
            mapper.insert(dict.tableName, dict.idColumn, dict.nameColumn, name);
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "名称已存在：" + name);
        }
        return requireByName(dict, name);
    }

    public DictItemVO update(String type, int id, DictSaveReqVO req) {
        DictType dict = DictType.resolve(type);
        DictAdminRow current = mapper.findById(dict.tableName, dict.idColumn, dict.nameColumn, id)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "字典项不存在"));
        String name = requireName(req);
        ensureNameFree(dict, name, current.getId());
        try {
            mapper.updateName(dict.tableName, dict.idColumn, dict.nameColumn, id, name);
        } catch (DuplicateKeyException e) {
            throw BizException.of(ErrorCode.DATA_CONFLICT, "名称已存在：" + name);
        }
        return mapper.findById(dict.tableName, dict.idColumn, dict.nameColumn, id)
                .map(DictAdminService::toVO)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "字典项不存在"));
    }

    public DictItemVO setEnabled(String type, int id, Boolean enabled) {
        DictType dict = DictType.resolve(type);
        if (enabled == null) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "enabled 不能为空");
        }
        mapper.findById(dict.tableName, dict.idColumn, dict.nameColumn, id)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "字典项不存在"));
        mapper.updateEnabled(dict.tableName, dict.idColumn, id, enabled ? 1 : 0);
        return mapper.findById(dict.tableName, dict.idColumn, dict.nameColumn, id)
                .map(DictAdminService::toVO)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "字典项不存在"));
    }

    private void ensureNameFree(DictType dict, String name, Integer excludeId) {
        mapper.findByName(dict.tableName, dict.idColumn, dict.nameColumn, name)
                .filter(row -> excludeId == null || !excludeId.equals(row.getId()))
                .ifPresent(row -> {
                    throw BizException.of(ErrorCode.DATA_CONFLICT, "名称已存在：" + name);
                });
    }

    private static String requireName(DictSaveReqVO req) {
        if (req == null || req.name() == null || req.name().trim().isEmpty()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "名称不能为空");
        }
        String name = req.name().trim();
        if (name.length() > 32) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "名称不能超过 32 字");
        }
        return name;
    }

    private DictItemVO requireByName(DictType dict, String name) {
        return mapper.findByName(dict.tableName, dict.idColumn, dict.nameColumn, name)
                .map(DictAdminService::toVO)
                .orElseThrow(() -> BizException.of(ErrorCode.NOT_FOUND, "字典项不存在"));
    }

    private static DictItemVO toVO(DictAdminRow row) {
        return new DictItemVO(row.getId(), row.getName(), row.getEnabled());
    }

    private enum DictType {
        ITEM_CATEGORY("item-category", "item_category", "item_category_id", "category_name"),
        CANCEL_REASON("cancel-reason", "cancel_reason", "cancel_reason_id", "reason_name"),
        EXCEPTION_REASON("exception-reason", "exception_reason", "exception_reason_id", "reason_name"),
        RETURN_REASON("return-reason", "return_reason", "return_reason_id", "reason_name");

        private final String type;
        private final String tableName;
        private final String idColumn;
        private final String nameColumn;

        DictType(String type, String tableName, String idColumn, String nameColumn) {
            this.type = type;
            this.tableName = tableName;
            this.idColumn = idColumn;
            this.nameColumn = nameColumn;
        }

        private static DictType resolve(String type) {
            for (DictType value : values()) {
                if (value.type.equals(type)) {
                    return value;
                }
            }
            throw BizException.of(ErrorCode.INVALID_PARAM, "未知字典类型：" + type);
        }
    }
}

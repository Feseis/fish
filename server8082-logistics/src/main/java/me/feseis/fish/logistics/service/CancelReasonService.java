package me.feseis.fish.logistics.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.mapper.CancelReasonMapper;
import me.feseis.fish.logistics.vo.cancel.CancelReasonVO;
import org.springframework.stereotype.Service;

/**
 * 取消原因字典。只读启用项。
 */
@Service
@RequiredArgsConstructor
public class CancelReasonService {

    private final CancelReasonMapper cancelReasonMapper;

    public List<CancelReasonVO> listEnabled() {
        return cancelReasonMapper.listEnabled().stream()
                .map(row -> new CancelReasonVO(row.getCancelReasonId(), row.getReasonName()))
                .toList();
    }
}

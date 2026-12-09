package me.feseis.fish.auth.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import me.feseis.fish.auth.api.dto.AccountAdminItemDTO;
import me.feseis.fish.auth.api.dto.AccountAdminPageRespDTO;
import me.feseis.fish.auth.api.dto.AccountCreateReqDTO;
import me.feseis.fish.auth.api.dto.AccountLookupRespDTO;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.mapper.AccountMapper;
import me.feseis.fish.auth.mapper.model.AccountAdminRow;
import me.feseis.fish.auth.mapper.model.AccountDetailRow;
import me.feseis.fish.auth.support.AccountStatus;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 账号内部管理：工作台只读总览 + 演示数据初始化建账号。
 * 建账号幂等：手机号已存在直接返回已有账号，不重复建。
 */
@Service
public class AccountAdminService {

    private static final int DEFAULT_ROLE_ID = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate requiresNewTemplate;

    public AccountAdminService(AccountMapper accountMapper, PasswordEncoder passwordEncoder,
                               PlatformTransactionManager transactionManager) {
        this.accountMapper = accountMapper;
        this.passwordEncoder = passwordEncoder;
        this.requiresNewTemplate = new TransactionTemplate(transactionManager);
        this.requiresNewTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** 工作台账号总览：只读分页，size 上限 100。 */
    public AccountAdminPageRespDTO list(Integer page, Integer size) {
        int currentPage = page == null ? 1 : page;
        if (currentPage < 1) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "page 必须大于等于 1");
        }
        int pageSize = size == null ? DEFAULT_PAGE_SIZE : size;
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "size 必须在 1 到 100 之间");
        }
        long total = accountMapper.countForAdmin();
        List<AccountAdminItemDTO> items = accountMapper
                .listForAdmin((currentPage - 1) * pageSize, pageSize)
                .stream()
                .map(AccountAdminService::toItem)
                .toList();
        return new AccountAdminPageRespDTO(items, total, currentPage, pageSize);
    }

    @Transactional
    public AccountLookupRespDTO create(AccountCreateReqDTO req) {
        Optional<AccountDetailRow> existing = accountMapper.findDetailByPhone(req.phone());
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        String accountId = UUID.randomUUID().toString();
        try {
            accountMapper.insertAccount(accountId, req.phone());
            accountMapper.insertProfileWithName(UUID.randomUUID().toString(), accountId, req.realName());
            accountMapper.insertPassword(UUID.randomUUID().toString(), accountId,
                    passwordEncoder.encode(req.password()));
            accountMapper.insertRole(accountId, DEFAULT_ROLE_ID);
        } catch (DuplicateKeyException e) {
            // 原事务在 REPEATABLE READ 下看不到并发事务的提交，必须开新事务回查
            return requiresNewTemplate.execute(status -> accountMapper.findDetailByPhone(req.phone())
                    .map(AccountAdminService::toResponse)
                    .orElseThrow(() -> new IllegalStateException("并发建账号失败", e)));
        }
        return new AccountLookupRespDTO(accountId, req.phone(), AccountStatus.NORMAL, req.realName());
    }

    private static AccountLookupRespDTO toResponse(AccountDetailRow row) {
        return new AccountLookupRespDTO(row.getAccountId(), row.getPhone(),
                row.getStatus(), row.getRealName());
    }

    private static AccountAdminItemDTO toItem(AccountAdminRow row) {
        return new AccountAdminItemDTO(row.getAccountId(), row.getPhone(), row.getStatus(),
                row.getRealName(), toRoles(row.getRoleNames()), row.getCreatedAt());
    }

    /** MySQL GROUP_CONCAT 结果转列表；无角色返回空集合。 */
    private static List<String> toRoles(String roleNames) {
        if (roleNames == null || roleNames.isBlank()) {
            return List.of();
        }
        return Arrays.stream(roleNames.split("、")).toList();
    }
}

package me.feseis.fish.auth.service;

import java.time.LocalDate;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.mapper.AuthOutboxMapper;
import me.feseis.fish.auth.mapper.ProfileMapper;
import me.feseis.fish.auth.mapper.model.ProfileRow;
import me.feseis.fish.auth.vo.profile.ProfileRespVO;
import me.feseis.fish.auth.vo.profile.ProfileUpdateReqVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 账号资料读取。资料行在注册与 V5 回填时创建，缺失时按空字段返回。
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private static final int TARGET_LOGISTICS = 2;
    private static final int EVENT_NAME_CHANGED = 1;

    private final ProfileMapper profileMapper;
    private final AuthOutboxMapper authOutboxMapper;
    private final AvatarService avatarService;

    public ProfileRespVO get(String accountId) {
        ProfileRow row = profileMapper.find(accountId)
                .orElseThrow(() -> AuthException.of(ErrorCode.ACCOUNT_NOT_FOUND));
        return new ProfileRespVO(
                row.getAccountId(),
                mask(row.getPhone()),
                row.getPhone(),
                row.getRealName(),
                row.getNickname(),
                row.getAvatarUrl(),
                row.getGender(),
                row.getBirthday(),
                row.getEmail());
    }

    /** 全量覆盖资料；真实姓名变化时在同一事务写姓名变更事件。 */
    @Transactional
    public ProfileRespVO update(String accountId, ProfileUpdateReqVO req) {
        if (req.birthday() != null && req.birthday().isAfter(LocalDate.now())) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "生日不能晚于今天");
        }
        ProfileRow before = profileMapper.find(accountId).orElse(null);
        String realName = trimToNull(req.realName());
        profileMapper.upsert(
                UUID.randomUUID().toString(),
                accountId,
                realName,
                trimToNull(req.nickname()),
                req.gender(),
                req.birthday(),
                trimToNull(req.email()));

        String oldName = before == null ? null : before.getRealName();
        if (realName != null && !realName.equals(oldName)) {
            authOutboxMapper.insert(TARGET_LOGISTICS, EVENT_NAME_CHANGED, accountId, oldName, realName);
        }
        return get(accountId);
    }

    /** 头像上传：落盘并回写 URL，返回更新后的资料。 */
    public ProfileRespVO uploadAvatar(String accountId, MultipartFile file) {
        avatarService.store(accountId, file);
        return get(accountId);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String mask(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}

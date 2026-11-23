package me.feseis.fish.auth.service;

import java.time.LocalDate;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.mapper.ProfileMapper;
import me.feseis.fish.auth.mapper.model.ProfileRow;
import me.feseis.fish.auth.vo.profile.ProfileRespVO;
import me.feseis.fish.auth.vo.profile.ProfileUpdateReqVO;
import org.springframework.stereotype.Service;

/**
 * 账号资料读取。资料行在注册与 V5 回填时创建，缺失时按空字段返回。
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileMapper profileMapper;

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

    public ProfileRespVO update(String accountId, ProfileUpdateReqVO req) {
        if (req.birthday() != null && req.birthday().isAfter(LocalDate.now())) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "生日不能晚于今天");
        }
        profileMapper.upsert(
                UUID.randomUUID().toString(),
                accountId,
                trimToNull(req.realName()),
                trimToNull(req.nickname()),
                req.gender(),
                req.birthday(),
                trimToNull(req.email()));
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

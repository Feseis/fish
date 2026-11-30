package me.feseis.fish.auth.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.auth.config.properties.AuthProperties;
import me.feseis.fish.auth.exp.AuthException;
import me.feseis.fish.auth.exp.ErrorCode;
import me.feseis.fish.auth.mapper.ProfileMapper;
import me.feseis.fish.auth.mapper.model.ProfileRow;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 头像落盘与 URL 回写。文件类型按文件头判定，不信任客户端 Content-Type。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AvatarService {

    private static final String URL_PREFIX = "/auth/avatar/";
    private static final int HEAD_BYTES = 12;

    private final AuthProperties properties;
    private final ProfileMapper profileMapper;

    public String store(String accountId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "请选择头像文件");
        }
        long maxBytes = properties.avatar().maxBytes();
        if (file.getSize() > maxBytes) {
            throw AuthException.of(ErrorCode.INVALID_PARAM,
                    "头像不得超过 " + Math.max(1, maxBytes / 1024 / 1024) + "MB");
        }
        String extension = detectExtension(readHead(file));
        if (extension == null) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "仅支持 JPG、PNG、WebP 格式");
        }

        Path dir = Paths.get(properties.avatar().dir()).toAbsolutePath().normalize();
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path target = dir.resolve(fileName);
        try {
            Files.createDirectories(dir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            deleteQuietly(target);
            throw AuthException.of(ErrorCode.INTERNAL, "头像保存失败");
        }

        String url = URL_PREFIX + fileName;
        String oldUrl = profileMapper.find(accountId)
                .map(ProfileRow::getAvatarUrl)
                .orElse(null);
        if (profileMapper.updateAvatar(accountId, url) != 1) {
            deleteQuietly(target);
            throw AuthException.of(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        deleteOld(oldUrl, dir);
        return url;
    }

    private static byte[] readHead(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(HEAD_BYTES);
        } catch (IOException e) {
            throw AuthException.of(ErrorCode.INVALID_PARAM, "头像读取失败");
        }
    }

    private static String detectExtension(byte[] head) {
        if (head == null || head.length < 3) {
            return null;
        }
        if ((head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8
                && (head[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (head.length >= 8
                && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N'
                && head[3] == 'G' && (head[4] & 0xFF) == 0x0D && (head[5] & 0xFF) == 0x0A
                && (head[6] & 0xFF) == 0x1A && (head[7] & 0xFF) == 0x0A) {
            return "png";
        }
        if (head.length >= 12
                && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return "webp";
        }
        return null;
    }

    /** 只清理本服务上传的旧文件，历史外部 URL 不动。 */
    private void deleteOld(String oldUrl, Path dir) {
        if (oldUrl == null || !oldUrl.startsWith(URL_PREFIX)) {
            return;
        }
        String name = oldUrl.substring(URL_PREFIX.length());
        if (name.isEmpty() || name.contains("/") || name.contains("\\") || name.contains("..")) {
            return;
        }
        deleteQuietly(dir.resolve(name));
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("头像文件清理失败 path={}: {}", path, e.getMessage());
        }
    }
}

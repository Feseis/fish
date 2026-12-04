package me.feseis.fish.logistics.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.StringJoiner;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.config.properties.LogisticsProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import org.springframework.stereotype.Component;

/**
 * 理赔凭证图片落盘。最多 3 张，只接受 JPEG，不做识别。
 */
@Slf4j
@Component
public class ClaimEvidenceStorage {

    private static final int MAX_PHOTOS = 3;
    private static final int MAX_PHOTO_BYTES = 3 * 1024 * 1024;
    private static final String DEFAULT_DIR = "./data/claim-evidence";
    private static final DateTimeFormatter DAY_DIR = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final Path root;

    public ClaimEvidenceStorage(LogisticsProperties properties) {
        String dir = properties.upload() == null ? null : properties.upload().claimEvidenceDir();
        this.root = Paths.get(dir == null || dir.isBlank() ? DEFAULT_DIR : dir)
                .toAbsolutePath()
                .normalize();
    }

    /** 保存 Base64 图片，返回逗号分隔的相对路径；没有图片时返回 null。 */
    public String storeAll(String claimId, List<String> photos) {
        if (photos == null || photos.isEmpty()) {
            return null;
        }
        if (photos.size() > MAX_PHOTOS) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "凭证图片最多 3 张");
        }
        StringJoiner joiner = new StringJoiner(",");
        List<String> stored = new ArrayList<>();
        try {
            for (String photo : photos) {
                String relative = store(claimId, photo);
                stored.add(relative);
                joiner.add(relative);
            }
        } catch (RuntimeException e) {
            // 部分失败：回滚已落盘文件，避免留下无主凭证
            deleteAll(stored);
            throw e;
        }
        return joiner.toString();
    }

    private String store(String claimId, String photoBase64) {
        byte[] bytes = decode(photoBase64);
        String relative = LocalDate.now().format(DAY_DIR) + "/" + UUID.randomUUID() + ".jpg";
        Path target = this.root.resolve(relative).normalize();
        if (!target.startsWith(this.root)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "图片路径不合法");
        }
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, bytes);
            return relative;
        } catch (IOException e) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // 清理半写文件
            }
            log.error("理赔凭证保存失败，claimId={}, path={}", claimId, target, e);
            throw BizException.of(ErrorCode.INTERNAL, "凭证图片保存失败");
        }
    }

    /** 按逗号分隔的相对路径清理凭证，用于理赔入库失败后的补偿。 */
    public void deleteAll(String evidencePaths) {
        if (evidencePaths == null || evidencePaths.isBlank()) {
            return;
        }
        deleteAll(List.of(evidencePaths.split(",")));
    }

    private void deleteAll(List<String> relativePaths) {
        for (String relative : relativePaths) {
            Path target = this.root.resolve(relative).normalize();
            if (!target.startsWith(this.root)) {
                continue;
            }
            try {
                Files.deleteIfExists(target);
            } catch (IOException e) {
                log.warn("理赔凭证清理失败 path={}", target, e);
            }
        }
    }

    /** 读取已落盘凭证；路径越界或文件不存在时抛 404。 */
    public byte[] load(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw BizException.of(ErrorCode.NOT_FOUND, "凭证不存在");
        }
        Path target = this.root.resolve(relativePath).normalize();
        if (!target.startsWith(this.root) || !Files.isRegularFile(target)) {
            throw BizException.of(ErrorCode.NOT_FOUND, "凭证不存在");
        }
        try {
            return Files.readAllBytes(target);
        } catch (IOException e) {
            log.warn("理赔凭证读取失败 path={}", target, e);
            throw BizException.of(ErrorCode.NOT_FOUND, "凭证不存在");
        }
    }

    private static byte[] decode(String photoBase64) {
        if (photoBase64 == null || photoBase64.isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "图片不能为空");
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(photoBase64);
        } catch (IllegalArgumentException e) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "图片格式不正确");
        }
        if (bytes.length == 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "图片不能为空");
        }
        if (bytes.length > MAX_PHOTO_BYTES) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "单张图片不能超过 3MB");
        }
        if (bytes.length < 3 || (bytes[0] & 0xFF) != 0xFF
                || (bytes[1] & 0xFF) != 0xD8 || (bytes[2] & 0xFF) != 0xFF) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "图片格式不正确");
        }
        return bytes;
    }
}

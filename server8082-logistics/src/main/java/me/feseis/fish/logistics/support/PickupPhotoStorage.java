package me.feseis.fish.logistics.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import me.feseis.fish.logistics.config.properties.LogisticsProperties;
import me.feseis.fish.logistics.exp.BizException;
import me.feseis.fish.logistics.exp.ErrorCode;
import org.springframework.stereotype.Component;

/**
 * 揽收身份证照片落盘。照片只存档，不做识别；目录不映射为静态资源。
 */
@Slf4j
@Component
public class PickupPhotoStorage {

    private static final int MAX_PHOTO_BYTES = 3 * 1024 * 1024;
    private static final String DEFAULT_DIR = "./data/pickup-photos";
    private static final DateTimeFormatter DAY_DIR = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final Path root;

    public PickupPhotoStorage(LogisticsProperties properties) {
        String dir = properties.upload() == null ? null : properties.upload().pickupPhotoDir();
        this.root = Paths.get(dir == null || dir.isBlank() ? DEFAULT_DIR : dir)
                .toAbsolutePath()
                .normalize();
    }

    /** 保存 Base64 照片，返回相对根目录的路径；失败抛业务异常。 */
    public String store(String waybillId, String photoBase64) {
        byte[] bytes = decode(photoBase64);
        String relative = LocalDate.now().format(DAY_DIR) + "/" + UUID.randomUUID() + ".jpg";
        Path target = this.root.resolve(relative).normalize();
        if (!target.startsWith(this.root)) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "照片路径不合法");
        }
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, bytes);
            return relative;
        } catch (IOException e) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // 保存失败时尽力清理半写文件
            }
            log.error("揽收照片保存失败，waybillId={}, path={}", waybillId, target, e);
            throw BizException.of(ErrorCode.INTERNAL, "照片保存失败");
        }
    }

    /** 事务失败时清理已写文件；找不到或路径非法时静默返回。 */
    public void delete(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return;
        }
        Path target = this.root.resolve(relativePath).normalize();
        if (!target.startsWith(this.root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("揽收照片清理失败，path={}", target, e);
        }
    }

    private static byte[] decode(String photoBase64) {
        if (photoBase64 == null || photoBase64.isBlank()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "照片不能为空");
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(photoBase64);
        } catch (IllegalArgumentException e) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "照片格式不正确");
        }
        if (bytes.length == 0) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "照片不能为空");
        }
        if (bytes.length > MAX_PHOTO_BYTES) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "照片不能超过 3MB");
        }
        if (bytes.length < 3 || (bytes[0] & 0xFF) != 0xFF
                || (bytes[1] & 0xFF) != 0xD8 || (bytes[2] & 0xFF) != 0xFF) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "照片格式不正确");
        }
        return bytes;
    }
}

package com.feseis.fish.auth.store;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.util.Map;

/**
 * 敏感偏好文件的加密打开方式。Keystore 不可用时退回独立明文文件，保证应用仍可启动。
 *
 * <p>降级收敛：Keystore 恢复后打开加密文件时，若降级期间写入的 fallback 明文文件仍有内容，
 * 先把它合并进加密存储再清空，避免两套数据并存导致较新的 refresh / 账号被忽略。</p>
 */
final class EncryptedPrefs {

    private EncryptedPrefs() {
    }

    static SharedPreferences open(Context context, String fileName) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            SharedPreferences encrypted = EncryptedSharedPreferences.create(
                    context,
                    fileName,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
            mergeFallback(context, fileName, encrypted);
            return encrypted;
        } catch (Exception e) {
            return context.getSharedPreferences(fileName + "_fallback", Context.MODE_PRIVATE);
        }
    }

    /**
     * 把降级期间写入的 fallback 明文合并进加密存储，成功后清空 fallback。
     *
     * <p>偏好文件里没有可跨进程比较的写入时间戳，无法逐键可靠判断加密侧与 fallback 侧谁更新，
     * 因此采用保守策略：fallback 的非空值覆盖加密存储的同名键（至少保证 fallback 里的
     * refresh / 账号数据不丢），加密存储独有的键保持不变。迁移落盘成功后才清空 fallback，
     * 落盘失败则保留 fallback，避免数据丢失。</p>
     */
    private static void mergeFallback(Context context, String fileName, SharedPreferences encrypted) {
        SharedPreferences fallback =
                context.getSharedPreferences(fileName + "_fallback", Context.MODE_PRIVATE);
        Map<String, ?> fallbackValues = fallback.getAll();
        if (fallbackValues.isEmpty()) {
            return;
        }
        SharedPreferences.Editor editor = encrypted.edit();
        for (Map.Entry<String, ?> entry : fallbackValues.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String) {
                String text = (String) value;
                if (!text.isEmpty()) {
                    editor.putString(entry.getKey(), text);
                }
            } else if (value instanceof Integer) {
                editor.putInt(entry.getKey(), (Integer) value);
            } else if (value instanceof Long) {
                editor.putLong(entry.getKey(), (Long) value);
            } else if (value instanceof Float) {
                editor.putFloat(entry.getKey(), (Float) value);
            } else if (value instanceof Boolean) {
                editor.putBoolean(entry.getKey(), (Boolean) value);
            }
        }
        if (!editor.commit()) {
            // 迁移未落盘，保留 fallback 原数据，下次启动再试。
            return;
        }
        fallback.edit().clear().commit();
    }
}

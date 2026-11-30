package com.feseis.fish.auth.support;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import com.feseis.fish.auth.config.AuthEndpoint;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 头像异步加载：相对地址按认证服务主机补齐，内存缓存以完整 URL 为键。
 */
public final class AvatarLoader {

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(8 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };

    private AvatarLoader() {
    }

    /** 地址为空时清空图片，由调用方显示文字兜底。 */
    public static void load(Context context, ImageView view, String avatarUrl) {
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            view.setTag(null);
            view.setImageDrawable(null);
            return;
        }
        String base = AuthEndpoint.get(context);
        String url = avatarUrl.startsWith("http://") || avatarUrl.startsWith("https://")
                ? avatarUrl : base + avatarUrl;
        view.setTag(url);

        Bitmap cached = CACHE.get(url);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        view.setImageDrawable(null);
        EXECUTOR.execute(() -> {
            Bitmap bitmap = fetch(url);
            if (bitmap == null) {
                return;
            }
            CACHE.put(url, bitmap);
            MAIN.post(() -> {
                if (url.equals(view.getTag())) {
                    view.setImageBitmap(bitmap);
                }
            });
        });
    }

    public static void clear(ImageView view) {
        view.setTag(null);
        view.setImageDrawable(null);
    }

    private static Bitmap fetch(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(8000);
            try (InputStream in = connection.getInputStream()) {
                return BitmapFactory.decodeStream(in);
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

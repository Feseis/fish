package me.feseis.fish.logistics.config;

/**
 * 工作台会话常量：Cookie 名与路径。
 * 路径为根，页面路由 /workbench/** 与服务端接口 /logistics/workbench/** 才能共用同一会话 Cookie。
 */
public final class WorkbenchConstants {

    public static final String REFRESH_COOKIE = "wb_refresh";
    public static final String COOKIE_PATH = "/";

    private WorkbenchConstants() {
    }
}

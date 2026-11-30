package com.feseis.fish;

import android.app.Application;

import com.alipay.sdk.app.EnvUtils;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.maps.MapsInitializer;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.api.TokenRefresher;
import com.feseis.fish.auth.store.AccountStore;
import com.feseis.fish.auth.store.PersistentSessionStore;

public class FishApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // 高德要求：地图与定位对象创建前完成隐私合规声明；演示项目按用户已同意处理
        MapsInitializer.updatePrivacyShow(this, true, true);
        MapsInitializer.updatePrivacyAgree(this, true);
        AMapLocationClient.updatePrivacyShow(this, true, true);
        AMapLocationClient.updatePrivacyAgree(this, true);
        // 本项目只接支付宝沙箱，SDK 必须在任何支付调用前切到沙箱环境
        EnvUtils.setEnv(EnvUtils.EnvEnum.SANDBOX);
        AuthApiProvider.init(this);
        PersistentSessionStore.init(this);
        AccountStore.init(this);
        TokenRefresher.init(this);
    }
}

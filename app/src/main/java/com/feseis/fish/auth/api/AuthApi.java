package com.feseis.fish.auth.api;

import com.feseis.fish.core.api.ApiCallback;
import com.feseis.fish.auth.model.HealthResult;
import com.feseis.fish.auth.model.LoginResult;
import com.feseis.fish.auth.model.ProfileDraft;
import com.feseis.fish.auth.model.RefreshResult;
import com.feseis.fish.auth.model.UserProfile;
import com.feseis.fish.auth.model.VerifyResult;

/**
 * 认证服务接口。方法签名与后端 AuthController 一一对应，另加 /auth/health 用于连通性自检。
 */
public interface AuthApi {

    void getSmsCode(String phone, ApiCallback<Void> callback);

    void register(String phone, String code, String password, String confirmPassword,
                  ApiCallback<LoginResult> callback);

    void loginByPassword(String phone, String password, ApiCallback<LoginResult> callback);

    void loginBySms(String phone, String code, ApiCallback<LoginResult> callback);

    void refresh(ApiCallback<RefreshResult> callback);

    void logout(ApiCallback<Void> callback);

    void resetPassword(String phone, String code, String newPassword, ApiCallback<Void> callback);

    void verify(ApiCallback<VerifyResult> callback);

    /** 当前账号资料，手机号已脱敏。 */
    void getProfile(ApiCallback<UserProfile> callback);

    /** 指定令牌读取资料，供账号切换页补齐昵称。 */
    void getProfile(String accessToken, ApiCallback<UserProfile> callback);

    /** 全量保存资料；空字段表示清空。 */
    void updateProfile(ProfileDraft draft, ApiCallback<UserProfile> callback);

    /** 上传头像，成功返回更新后的资料。 */
    void uploadAvatar(java.io.File file, ApiCallback<UserProfile> callback);

    void checkHealth(ApiCallback<HealthResult> callback);
}

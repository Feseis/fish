package com.feseis.fish.ui.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.feseis.fish.R;
import com.feseis.fish.auth.api.AuthApiProvider;
import com.feseis.fish.auth.config.AuthEndpoint;
import com.feseis.fish.auth.model.HealthResult;
import com.feseis.fish.core.model.AuthError;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * 连接服务：配置认证服务所在电脑的局域网 IP，端口固定 8081。
 */
public class ConnectServiceActivity extends AppCompatActivity {

    private TextInputLayout endpointLayout;
    private TextInputEditText endpointInput;
    private MaterialButton testButton;
    private TextView statusView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        this.setContentView(R.layout.activity_connect_service);
        ViewCompat.setOnApplyWindowInsetsListener(
                this.findViewById(R.id.connect_service_root), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        this.findViewById(R.id.tv_connect_back).setOnClickListener(v -> this.finish());
        this.endpointLayout = this.findViewById(R.id.til_connect_endpoint);
        this.endpointInput = this.findViewById(R.id.et_connect_endpoint);
        this.testButton = this.findViewById(R.id.btn_connect_test);
        this.statusView = this.findViewById(R.id.tv_connect_status);

        this.endpointInput.setText(AuthEndpoint.host(this));
        this.renderEndpointStatus();
        this.testButton.setOnClickListener(v -> this.testEndpoint());
    }

    private void renderEndpointStatus() {
        String current = AuthEndpoint.get(this);
        this.showStatus(current.isEmpty()
                        ? this.getString(R.string.dev_connect_unset)
                        : this.getString(R.string.dev_connect_current, current),
                R.color.fish_text_secondary);
    }

    private void testEndpoint() {
        String raw = this.endpointInput.getText() == null
                ? "" : this.endpointInput.getText().toString();
        String normalized = AuthEndpoint.normalize(raw);
        if (!AuthEndpoint.isValid(normalized)) {
            this.endpointLayout.setError(this.getString(R.string.dev_connect_invalid));
            return;
        }
        this.endpointLayout.setError(null);
        AuthEndpoint.save(this, raw);
        this.endpointInput.setText(AuthEndpoint.host(this));
        this.setTesting(true);
        AuthApiProvider.get().checkHealth(result -> {
            if (this.isFinishing() || this.isDestroyed()) {
                return;
            }
            this.setTesting(false);
            if (!result.isSuccess()) {
                AuthError error = result.getError();
                this.showStatus(this.getString(R.string.dev_connect_network_fail,
                                error == null ? "" : error.getMessage()),
                        R.color.fish_error);
                return;
            }
            HealthResult health = result.getData();
            if (health != null && health.isDatabase() && health.isRedis()) {
                this.showStatus(this.getString(R.string.dev_connect_ok, normalized),
                        R.color.fish_success);
            } else {
                this.showStatus(this.getString(R.string.dev_connect_degraded),
                        R.color.fish_warning);
            }
        });
    }

    private void setTesting(boolean testing) {
        this.testButton.setEnabled(!testing);
        this.testButton.setText(testing
                ? R.string.dev_connect_testing : R.string.dev_connect_action);
        this.endpointInput.setEnabled(!testing);
        if (testing) {
            this.showStatus(this.getString(R.string.dev_connect_testing),
                    R.color.fish_text_secondary);
        }
    }

    private void showStatus(String text, int colorRes) {
        this.statusView.setText(text);
        this.statusView.setTextColor(ContextCompat.getColor(this, colorRes));
    }
}

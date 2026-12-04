package me.feseis.fish.auth.config;

import me.feseis.fish.auth.config.interceptor.InternalTokenInterceptor;
import me.feseis.fish.auth.config.properties.AuthProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;

@Configuration
public class AuthBeanConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 短信服务客户端：超时压短，验证码接口不能被上游拖住。 */
    @Bean
    public RestClient smsRestClient(AuthProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.sms().baseUrl())
                .defaultHeader(InternalTokenInterceptor.HEADER, props.internalToken())
                .requestFactory(factory)
                .build();
    }

    /** 物流内部接口客户端：仅姓名变更同步，失败交由 Outbox 重试。 */
    @Bean
    public RestClient logisticsRestClient(AuthProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.logistics().baseUrl())
                .defaultHeader(InternalTokenInterceptor.HEADER, props.internalToken())
                .requestFactory(factory)
                .build();
    }
}

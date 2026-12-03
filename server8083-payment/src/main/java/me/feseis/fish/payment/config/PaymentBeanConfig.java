package me.feseis.fish.payment.config;

import me.feseis.fish.payment.config.properties.PaymentLogisticsProperties;
import me.feseis.fish.payment.config.properties.PaymentSmsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class PaymentBeanConfig {

    /** logistics 服务客户端：支付成功后回写运单支付状态，超时压短。 */
    @Bean
    public RestClient logisticsRestClient(PaymentLogisticsProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.baseUrl())
                .defaultHeader("X-Internal-Token", props.internalToken())
                .requestFactory(factory)
                .build();
    }

    /** sms 服务客户端：催付与告警短信。 */
    @Bean
    public RestClient smsRestClient(PaymentSmsProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.baseUrl())
                .requestFactory(factory)
                .build();
    }
}

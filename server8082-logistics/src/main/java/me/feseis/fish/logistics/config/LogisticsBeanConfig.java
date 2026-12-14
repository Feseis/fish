package me.feseis.fish.logistics.config;

import me.feseis.fish.logistics.config.interceptor.InternalTokenInterceptor;
import me.feseis.fish.logistics.config.properties.DeepSeekProperties;
import me.feseis.fish.logistics.config.properties.LogisticsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;

@Configuration
public class LogisticsBeanConfig {

    /** 高德客户端：超时压短，地址录入不能被上游拖住。 */
    @Bean
    public RestClient amapRestClient(LogisticsProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.amap().baseUrl())
                .requestFactory(factory)
                .build();
    }

    /** auth 服务客户端：令牌校验，超时同样压短。 */
    @Bean
    public RestClient authRestClient(LogisticsProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.auth().baseUrl())
                .defaultHeader(InternalTokenInterceptor.HEADER, props.internalToken())
                .requestFactory(factory)
                .build();
    }

    /** payment 服务客户端：下单即建寄付单，超时与 auth 一致。 */
    @Bean
    public RestClient paymentRestClient(LogisticsProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.payment().baseUrl())
                .defaultHeader(InternalTokenInterceptor.HEADER, props.internalToken())
                .requestFactory(factory)
                .build();
    }

    /** sms 服务客户端：签收通知旁路发送，超时压短。 */
    @Bean
    public RestClient smsRestClient(LogisticsProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(3000);
        return RestClient.builder()
                .baseUrl(props.sms().baseUrl())
                .defaultHeader(InternalTokenInterceptor.HEADER, props.internalToken())
                .requestFactory(factory)
                .build();
    }

    /** DeepSeek 客户端：大模型响应慢，读超时可配，连接仍压短。 */
    @Bean
    public RestClient deepSeekRestClient(DeepSeekProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(props.resolvedTimeoutMillis());
        return RestClient.builder()
                .baseUrl(props.resolvedBaseUrl())
                .requestFactory(factory)
                .build();
    }

    /** 旁路短信线程池：签收/开始派送接口不再等待短信投递。 */
    @Bean("smsTaskExecutor")
    public TaskExecutor smsTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("fish-sms-");
        return executor;
    }
}

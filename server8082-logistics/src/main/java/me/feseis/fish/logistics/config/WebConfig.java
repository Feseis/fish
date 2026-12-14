package me.feseis.fish.logistics.config;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.logistics.config.interceptor.AuthInterceptor;
import me.feseis.fish.logistics.config.interceptor.InternalTokenInterceptor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchAdminInterceptor;
import me.feseis.fish.logistics.config.interceptor.WorkbenchPageInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final WorkbenchAdminInterceptor workbenchAdminInterceptor;
    private final WorkbenchPageInterceptor workbenchPageInterceptor;
    private final InternalTokenInterceptor internalTokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/logistics/address/**")
                .addPathPatterns("/logistics/waybill/**")
                .addPathPatterns("/logistics/handover/**")
                .addPathPatterns("/logistics/staff/**")
                .addPathPatterns("/logistics/claims/**")
                .addPathPatterns("/logistics/phone/**")
                .addPathPatterns("/logistics/ai/**");

        registry.addInterceptor(workbenchAdminInterceptor)
                .addPathPatterns("/logistics/workbench/**")
                .excludePathPatterns("/logistics/workbench/session/login")
                .excludePathPatterns("/logistics/workbench/session/refresh");

        registry.addInterceptor(workbenchPageInterceptor)
                .addPathPatterns("/workbench/**")
                .excludePathPatterns("/workbench/login")
                .excludePathPatterns("/workbench/login.html")
                .excludePathPatterns("/workbench/assets/**");

        registry.addInterceptor(internalTokenInterceptor)
                .addPathPatterns("/logistics/internal/**");
    }
}

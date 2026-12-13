package kz.spring.payment_service.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                if (request.getRequestURI().startsWith("/api/v1/")) {
                    response.setHeader("Deprecation", "@1796601600");
                    response.setHeader("Sunset", "Mon, 07 Jun 2027 00:00:00 GMT");
                    String path = request.getRequestURI().replace("/api/v1", "/api/v2");
                    response.setHeader(HttpHeaders.LINK, "<" + path + ">; rel=\"successor-version\"");
                }
                return true;
            }
        }).addPathPatterns("/api/v1/**");
    }
}
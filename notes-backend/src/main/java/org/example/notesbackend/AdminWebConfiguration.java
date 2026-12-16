package org.example.notesbackend;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class AdminWebConfiguration implements WebMvcConfigurer {

    private final AdminCredentials credentials;

    AdminWebConfiguration(AdminCredentials credentials) {
        this.credentials = credentials;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        for (String pattern : new String[]{"/notes", "/notes/**", "/tags", "/tags/**", "/auth/**"}) {
            registry.addMapping(pattern)
                    .allowedOrigins("http://localhost:3000", "http://127.0.0.1:3000")
                    .allowedMethods("GET", "POST", "PUT", "DELETE")
                    .allowedHeaders(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE);
        }
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                if (CorsUtils.isPreFlightRequest(request)) {
                    return true;
                }
                response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
                if (credentials.accepts(request.getHeader(HttpHeaders.AUTHORIZATION))) {
                    return true;
                }
                response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"WebNotes\", charset=\"UTF-8\"");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        }).addPathPatterns("/notes", "/notes/**", "/tags", "/tags/**", "/auth/**");
    }
}

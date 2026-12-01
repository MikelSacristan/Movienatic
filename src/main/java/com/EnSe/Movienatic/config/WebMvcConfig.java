package com.EnSe.Movienatic.config;

import com.EnSe.Movienatic.security.RateLimitingInterceptor;
import com.EnSe.Movienatic.security.UserOwnershipInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final RateLimitingInterceptor rateLimitingInterceptor;
    private final UserOwnershipInterceptor userOwnershipInterceptor;

    public WebMvcConfig(RateLimitingInterceptor rateLimitingInterceptor,
            UserOwnershipInterceptor userOwnershipInterceptor) {
        this.rateLimitingInterceptor = rateLimitingInterceptor;
        this.userOwnershipInterceptor = userOwnershipInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitingInterceptor)
                .addPathPatterns("/**"); // Aplicar a todos los endpoints de Movienatic

        // Solo los endpoints con {userId} en la URL necesitan esta comprobación.
        registry.addInterceptor(userOwnershipInterceptor)
                .addPathPatterns("/users/**");
    }
}

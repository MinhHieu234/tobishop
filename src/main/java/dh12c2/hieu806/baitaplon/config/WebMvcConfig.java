package dh12c2.hieu806.baitaplon.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map URL /uploads/** -> thư mục C:/Users/mhieu/Documents/uploads/
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:C:/Users/mhieu/Documents/uploads/");
    }
}

// WebConfig.kt
package com.example.runupserver.global.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig : WebMvcConfigurer {
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        registry.addResourceHandler("/uploads/**")
            // 🌟 진짜 파일들이 모여있는 폴더로 정확하게 지정해 줍니다! (슬래시 3개 /// 주의)
            .addResourceLocations("file:///home/ubuntu/uploads/")
    }
}
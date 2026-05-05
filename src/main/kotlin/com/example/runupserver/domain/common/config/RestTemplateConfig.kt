package com.example.runupserver.domain.common.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestTemplate
import java.time.Duration // 🌟 추가됨

@Configuration
class RestTemplateConfig {

    // 복잡한 Builder 없이, 기본 RestTemplate을 생성해서 바로 사용합니다!
    @Bean
    fun restTemplate(): RestTemplate {
        return RestTemplate()
    }
}
package com.example.runupserver.global.config // 👈 본인 프로젝트 경로에 맞게 수정하세요

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() } // 🌟 [핵심] 403 에러의 주범! CSRF 보호 비활성화
            .cors { it.disable() }
            .authorizeHttpRequests { auth ->
                auth.requestMatchers("/uploads/**").permitAll()
                auth.anyRequest().permitAll() // 🌟 테스트를 위해 모든 API 접근 허용
            }
        return http.build()
    }
}
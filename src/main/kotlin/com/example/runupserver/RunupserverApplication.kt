package com.example.runupserver

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

// 🌟 핵심 스위치: 이게 있어야 데이터가 저장될 때 'createdAt' 시간이 자동으로 DB에 찍힙니다!
@EnableJpaAuditing
@SpringBootApplication
class RunupServerApplication

fun main(args: Array<String>) {
    // 스프링 부트 서버 엔진 가동!
    runApplication<RunupServerApplication>(*args)
}
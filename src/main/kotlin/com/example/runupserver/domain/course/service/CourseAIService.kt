package com.example.runupserver.domain.course.service

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Service
class CourseAIService {
    private val restClient = RestClient.builder()
        .baseUrl("http://localhost:5000")
        .build()

    private val objectMapper = jacksonObjectMapper()

    fun getCourseVector(address: String, landmark: String, bright: Int, crowded: Int, hard: Int): List<Double> {
        return try {
            // 💡 헬퍼 함수가 아닌 일반 Kotlin mapOf를 사용해야 합니다.
            val requestBody = mapOf(
                "address" to address,
                "landmark" to landmark,
                "bright" to bright,
                "crowded" to crowded,
                "hard" to hard
            )

            val response = restClient.post()
                .uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body<Map<String, Any>>()

            val vectorObj = response?.get("vector") ?: return emptyList()

            objectMapper.convertValue(vectorObj, object : com.fasterxml.jackson.core.type.TypeReference<List<Double>>() {})
        } catch (e: Exception) {
            println("❌ AI 서버 에러 상세: ${e.printStackTrace()}") // 원인을 더 자세히 출력
            emptyList()
        }
    }
}
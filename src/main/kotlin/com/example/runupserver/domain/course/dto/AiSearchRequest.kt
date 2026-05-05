package com.example.runupserver.domain.course.dto

// 🌟 안드로이드가 보내는 4가지 핵심 데이터를 정확히 받도록 수정합니다.
data class AiSearchRequest(
    val prompt: String = "",       // 유저가 입력한 검색어 ("강변 따라 뛰고 싶어")
    val address: String = "",      // 현재 주소
    val lat: Double = 0.0,         // 위도
    val lng: Double = 0.0,         // 경도

    // (아래는 기존에 있던 필드들이라면 nullable로 유지합니다)
    val distance: Int? = null,
    val isLoop: Boolean? = null,
    val landmark: String? = null,
    val scores: Any? = null
)
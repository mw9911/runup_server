package com.example.runupserver.domain.user.dto
// 📥 안드로이드 -> 서버 (목표 설정 요청)
data class GoalRequest(
    val goalDistance: Int,
    val goalTime: Int
)
package com.example.runupserver.domain.user.dto

// 📥 안드로이드 -> 서버 (가입/로그인 요청)
data class LoginRequest(
    val email: String,
    val password: String
)
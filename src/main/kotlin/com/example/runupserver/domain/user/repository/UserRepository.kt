package com.example.runupserver.domain.user.repository

import com.example.runupserver.domain.user.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface UserRepository : JpaRepository<User, Long> {
    // 💡 1. Firebase UID(또는 자체 고유 ID)로 유저 찾기
    fun findByUid(uid: String): Optional<User>

    // 💡 2. 이메일로 유저 찾기 (로그인용)
    fun findByEmail(email: String): Optional<User>

    // 💡 3. 이메일 중복 가입 방지 (true/false 자동 반환)
    fun existsByEmail(email: String): Boolean
    fun findByEmailIgnoreCase(email: String): Optional<User>
    fun existsByEmailIgnoreCase(email: String): Boolean
}
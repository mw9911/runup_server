package com.example.runupserver.global

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

@Component
class JwtTokenProvider {

    // 🌟 토큰을 잠그고 푸는 마스터 키 (실제로는 application.yml에 길고 복잡하게 숨겨둬야 합니다!)
    // 키 길이가 충분히 길어야 에러가 나지 않습니다.
    private val secretKey: SecretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256)

    // 토큰 유효 시간 (예: 24시간)
    private val tokenValidTime = 24 * 60 * 60 * 1000L

    // 토큰 생성 함수
    fun createToken(email: String): String {
        val now = Date()
        val validity = Date(now.time + tokenValidTime)

        return Jwts.builder()
            .setSubject(email) // 토큰의 주인 (이메일)
            .setIssuedAt(now)  // 발급 시간
            .setExpiration(validity) // 만료 시간
            .signWith(secretKey) // 마스터 키로 서명 (도장 쾅!)
            .compact()
    }

    // 🌟 추가 1: 토큰에서 이메일 꺼내기
    fun getEmailFromToken(token: String): String {
        return Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .build()
            .parseClaimsJws(token)
            .body
            .subject
    }

    // 🌟 추가 2: 이 토큰이 진짜인지, 만료되진 않았는지 검사하기
    fun validateToken(token: String): Boolean {
        return try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token)
            true // 문제없으면 true 통과!
        } catch (e: Exception) {
            false // 위조되었거나 만료되었으면 false!
        }
    }
}
package com.example.runupserver.global

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
@Component
class JwtAuthenticationFilter(
    private val jwtTokenProvider: JwtTokenProvider
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        // 1. 요청 헤더에서 "Authorization: Bearer [토큰]" 부분을 빼옵니다.
        val token = resolveToken(request)

        // 2. 토큰이 존재하고, 검사기를 통과했다면?
        if (token != null && jwtTokenProvider.validateToken(token)) {
            // 토큰에서 이메일을 꺼냅니다.
            val email = jwtTokenProvider.getEmailFromToken(token)

            // 3. Spring Security에게 "이 유저는 인증 통과했어!"라고 도장을 찍어줍니다.
            val authentication = UsernamePasswordAuthenticationToken(email, null, emptyList())
            SecurityContextHolder.getContext().authentication = authentication
        }

        // 4. 다음 검문소나 실제 API로 요청을 통과시킵니다.
        filterChain.doFilter(request, response)
    }

    // 헤더에서 "Bearer " 글자를 떼어내고 순수 토큰만 추출하는 함수
    private fun resolveToken(request: jakarta.servlet.http.HttpServletRequest): String? {
        val bearerToken: String? = request.getHeader("Authorization")

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7)
        }
        return null
    }
}
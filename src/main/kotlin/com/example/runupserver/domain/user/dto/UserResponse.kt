// com.example.runupserver.domain.user.dto.UserResponse.kt
package com.example.runupserver.domain.user.dto

import com.example.runupserver.domain.user.entity.User

data class UserResponse(
    val uid: String,
    val email: String,
    val nickname: String,
    val profileImageUrl: String?,
    val goalDistance: Int,
    val goalTime: Int,
    val totalRunningCount: Int,
    val totalRunningDistance: Long,
    val totalRunningTime: Int
) {
    companion object {
        fun from(user: User): UserResponse {
            // 🌟 [마법의 코드] 안드로이드로 보내기 직전에 AWS 주소를 강제로 붙여줍니다!
            val fullProfileUrl = user.profileImageUrl?.let {
                if (it.startsWith("/uploads")) "http://15.164.226.197:8080$it" else it
            }

            return UserResponse(
                uid = user.uid,
                email = user.email,
                nickname = user.nickname,
                profileImageUrl = fullProfileUrl, // 👈 조립된 주소를 쏙 넣습니다.
                goalDistance = user.goalDistance,
                goalTime = user.goalTime,
                totalRunningCount = user.totalRunningCount,
                totalRunningDistance = user.totalRunningDistance,
                totalRunningTime = user.totalRunningTime
            )
        }
    }
}
package com.example.runupserver.domain.community.dto

import java.time.LocalDateTime

// 🌟 안드로이드에서 Gson으로 말아서 보내는 'postData'를 정확히 받아내는 DTO
data class PostCreateRequest(
    val content: String,
    val city: String?,
    val district: String?,
    val dong: String?,
    val runRecord: RunRecordMap? // 안드로이드에서 RunRecord 객체를 통째로 보내므로 받기 위한 맵
)

data class RunRecordMap(
    val recordId: Long? // 안드로이드의 RunRecord 모델에 맞춰 필요한 ID만 추출
)

data class PostResponse(
    val postId: String,
    val userUid: String,
    val userName: String,
    val userProfileUrl: String?,
    val content: String,
    val locationImages: List<PostImageDto>, // 🌟 String이 아닌 객체 리스트로 변경
    val commonImages: List<String>,
    val runRecord: RunRecordResponse?, // 🌟 러닝 기록 데이터 추가
    val city: String,
    val district: String,
    val dong: String,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val createdAt: String
)
// 사진 위치 정보를 담을 DTO
data class PostImageDto(
    val url: String,
    val lat: Double? = null, // 사진 찍은 위치 (마커용)
    val lng: Double? = null
)
data class RemoteNode(
    val lat: Double,
    val lng: Double
)
// 러닝 기록 정보를 담을 DTO (안드로이드의 RunRecord 구조와 맞춤)
data class RunRecordResponse(
    val recordId: Long,
    val distance: Int,
    val time: Int,
    val recordDate: Long,
    val nodes: List<RemoteNode> // 🌟 지도 경로 좌표 리스트
)
data class CommentResponse(
    val commentId: String,
    val postId: String,
    val userUid: String,
    val userName: String,
    val userProfileUrl: String?,
    val content: String,
    val createdAt: LocalDateTime
)
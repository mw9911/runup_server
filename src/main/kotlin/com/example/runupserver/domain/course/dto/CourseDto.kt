package com.example.runupserver.domain.course.dto

import com.example.runupserver.domain.common.converter.PointListConverter
import jakarta.persistence.Column
import jakarta.persistence.Convert
import java.util.Collections.emptyList


// 📍 위도/경도를 담을 기본 객체
data class Point(val lat: Double, val lng: Double)
data class Node(val lat: Double, val lng: Double)

// 📍 코스 점수 (안드로이드에서 넘어오는 데이터)
data class Scores(
    val brightness: Int = 0,
    val safety: Int = 0,
    val flat: Int = 0
)

// 📥 안드로이드 -> 서버 (코스 생성 요청)
data class CourseCreateRequest(
    val courseId: String?,
    val distance: Double, // 에러 해결: Int가 아닌 Double로 받기!
    val address: String?,
    val landmark: String?,
    @Convert(converter = PointListConverter::class)
    @Column(columnDefinition = "LONGTEXT")
    val locationPoints: List<Point> = emptyList(),
    val scores: Scores? = null,
    val vector: List<Double>? = null
)
// 📤 서버 -> 안드로이드 (코스 검색 응답)
data class CourseResponse(
    val id: Long,
    val title: String,
    val distance: Double,
    val nodes: List<Node>,
    val scores: Scores?,
    val similarity: Double? = null // 🌟 이 줄을 추가해 주세요!
)

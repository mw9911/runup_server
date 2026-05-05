package com.example.runupserver.domain.user.entity

import jakarta.persistence.*

data class RunRecordRequest(
    val recordDate: Long,
    val time: Int,
    val course: CourseDto
)
@Entity
class RunRecord(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    val user: User,

    val recordDate: Long,
    val time: Int,
    val distance: Int,

    val courseId: Long // 🌟 Course 테이블의 id를 저장할 외래키(FK) 역할
)
data class CourseDto(
    val id: String,
    val distance: Int,
    val locationPoints: List<NodeDto>, // 🔹 이 부분이 누락되었을 수 있습니다!
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double,
    val scores: ScoresDto,
    val landmark: String
)

data class NodeDto(
    val locationPoint: GeoPointDto, // 서버용 GeoPoint DTO
    val score: ScoresDto,
    val stop: Boolean
)

data class GeoPointDto(
    val latitude: Double,
    val longitude: Double
)

data class ScoresDto(
    val brightScore: Double,
    val crowdedScore: Double,
    val hardScore: Double
)
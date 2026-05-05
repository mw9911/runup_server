package com.example.runupserver.domain.course.entity

import jakarta.persistence.*

@Entity
@Table(name = "courses", indexes = [Index(name = "idx_coords", columnList = "minLat, maxLat, minLng, maxLng")])
class Course(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val title: String,
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double,

    @Column(columnDefinition = "LONGTEXT")
    var pathData: String,

    val distance: Double,
    val isLoop: Boolean = false,

    // 🌟 이 부분이 추가되었습니다! (AI 서버에서 받아온 벡터값을 저장할 공간)
    // 384차원 배열의 문자열은 꽤 길기 때문에 일반 String(Varchar) 대신 TEXT 타입을 사용합니다.
    @Column(name = "vector_data", columnDefinition = "TEXT")
    var vectorData: String? = null
)
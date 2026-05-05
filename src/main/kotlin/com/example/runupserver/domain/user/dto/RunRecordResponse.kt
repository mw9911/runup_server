package com.example.runupserver.domain.user.dto

import com.example.runupserver.domain.course.dto.Node // 🌟 CourseDto.kt에 있는 Node 임포트

data class RunRecordResponse(
    val recordId: Long,
    val recordDate: Long,
    val time: Int,
    val distance: Int,
    val courseName: String,
    val nodes: List<Node> // 🌟 지도에 선을 그릴 좌표 리스트
)
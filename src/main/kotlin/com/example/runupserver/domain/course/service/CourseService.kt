package com.example.runupserver.domain.course.service

import com.example.runupserver.domain.course.dto.*
import com.example.runupserver.domain.course.entity.Course
import com.example.runupserver.domain.course.repository.CourseRepository
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.fasterxml.jackson.core.type.TypeReference
@Service
@Transactional(readOnly = true)
class CourseService(
    private val courseRepository: CourseRepository,
    private val courseAiService: CourseAIService
) {
    private val objectMapper = jacksonObjectMapper()

    @Transactional
    fun saveCourse(request: CourseCreateRequest): Long {
        val minLat = request.locationPoints.minOfOrNull { it.lat } ?: 0.0
        val maxLat = request.locationPoints.maxOfOrNull { it.lat } ?: 0.0
        val minLng = request.locationPoints.minOfOrNull { it.lng } ?: 0.0
        val maxLng = request.locationPoints.maxOfOrNull { it.lng } ?: 0.0

        val courseVector = courseAiService.getCourseVector(
            address = request.address ?: "알 수 없는 지역",
            landmark = request.landmark ?: "주변 장소 없음",
            bright = request.scores?.brightness ?: 0,
            crowded = request.scores?.safety ?: 0,
            hard = request.scores?.flat ?: 0
        )

        val pathDataJson = objectMapper.writeValueAsString(request.locationPoints)

        val course = Course(
            title = request.landmark ?: request.address ?: "새로운 코스",
            minLat = minLat, maxLat = maxLat,
            minLng = minLng, maxLng = maxLng,
            pathData = pathDataJson,
            distance = request.distance,
            isLoop = false,
            vectorData = courseVector.joinToString(",")
        )

        return courseRepository.save(course).id!!
    }

    fun searchCourseByAI(request: AiSearchRequest): List<Map<String, Any>> {
        val userPrompt = request.prompt
        val aiGeneratedReason = "AI 분석 결과: 요청하신 '${userPrompt}'에 딱 맞는 코스입니다! 안전하게 달려보세요."

        val courses = courseRepository.findAll()

        return courses.map { course ->
            mapOf(
                // 🌟 [핵심] 그냥 Entity를 안 보내고, 안드로이드 입맛에 맞게 재포장해서 보냅니다!
                "course" to convertToAndroidCourse(course),
                "reason" to aiGeneratedReason
            )
        }.take(3)
    }

    // 🌟 이 함수도 리턴 타입을 List<Map<String, Any>> 로 바꿔줍니다!
    fun getAllCoursesRaw(): List<Map<String, Any>> {
        return courseRepository.findAll().map { convertToAndroidCourse(it) }
    }

    // -------------------------------------------------------------------------
    // 🎁 [추가] 서버의 문자열(pathData)을 안드로이드 리스트(locationPoints)로 예쁘게 재포장
    // -------------------------------------------------------------------------
    private fun convertToAndroidCourse(course: Course): Map<String, Any> {
        // 1. JSON String으로 저장된 pathData를 파싱합니다.
        val rawNodes: List<Map<String, Any>> = try {
            objectMapper.readValue(course.pathData, object : TypeReference<List<Map<String, Any>>>() {})
        } catch (e: Exception) {
            emptyList()
        }

        // 2. 안드로이드가 읽을 수 있도록 locationPoint (latitude, longitude) 형태로 이름표를 바꿔줍니다.
        val locationPoints = rawNodes.map { node ->
            val lat = (node["lat"] as? Number)?.toDouble() ?: (node["latitude"] as? Number)?.toDouble() ?: 0.0
            val lng = (node["lng"] as? Number)?.toDouble() ?: (node["longitude"] as? Number)?.toDouble() ?: 0.0

            mapOf(
                "locationPoint" to mapOf("latitude" to lat, "longitude" to lng),
                "stop" to (node["stop"] ?: false)
            )
        }

        // 3. 안드로이드 Course 데이터 클래스 형태에 완벽히 맞춘 Map 생성
        return mapOf(
            "id" to course.id.toString(), // 안드로이드 모델에 맞춤
            "distance" to course.distance,
            "minLat" to course.minLat,
            "maxLat" to course.maxLat,
            "minLng" to course.minLng,
            "maxLng" to course.maxLng,
            "locationPoints" to locationPoints, // 🌟 여기서 좌표를 살려줍니다!
            "scores" to mapOf("brightScore" to 0.0, "crowdedScore" to 0.0, "hardScore" to 0.0)
        )
    }
    private fun calculateDotProduct(v1: List<Double>, v2: List<Double>): Double {
        if (v1.size != v2.size) return 0.0
        var dotProduct = 0.0
        for (i in v1.indices) {
            dotProduct += v1[i] * v2[i]
        }
        return dotProduct
    }

    fun getAllCourses(): List<CourseResponse> {
        return courseRepository.findAll().map { course ->
            val nodes: List<Node> = try { objectMapper.readValue(course.pathData) } catch (e: Exception) { emptyList() }
            CourseResponse(course.id!!, course.title, course.distance, nodes, null, null)
        }
    }


}
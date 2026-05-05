package com.example.runupserver.domain.course.controller

import com.example.runupserver.domain.course.dto.AiSearchRequest
import com.example.runupserver.domain.course.dto.CourseCreateRequest
import com.example.runupserver.domain.course.dto.CourseResponse
import com.example.runupserver.domain.course.service.CourseService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/courses")
class CourseController(
    private val courseService: CourseService
) {
    // 1. 전체 코스 조회 (테스트용)
    @GetMapping
    fun getAllCourses(): ResponseEntity<List<CourseResponse>> {
        val courses = courseService.getAllCourses()
        return ResponseEntity.ok(courses)
    }

    // 2. 코스 저장 (기록 종료 시 호출)
    @PostMapping
    fun saveCourse(@RequestBody request: CourseCreateRequest): ResponseEntity<Long> {
        val courseId = courseService.saveCourse(request)
        return ResponseEntity.ok(courseId)
    }

    // 3. 일반 조건 검색 (기존 GET 방식을 AI 검색으로 연결)
    @GetMapping("/search")
    fun getCourses(
        @RequestParam distance: Int,
        @RequestParam lat: Double,
        @RequestParam lng: Double,
        @RequestParam isLoop: Boolean,
        @RequestParam(required = false) address: String?
        // 🚨 기존: ): ResponseEntity<List<CourseResponse>> {
        // 🌟 수정: 아래처럼 List<Map<String, Any>> 로 똑같이 맞춰줍니다!
    ): ResponseEntity<List<Map<String, Any>>> {

        val request = AiSearchRequest(
            distance = distance,
            lat = lat,
            lng = lng,
            address = address ?: "현재 위치 주변",
            landmark = null,
            isLoop = isLoop,
            scores = null
        )
        // 서비스에서 List<Map> 형태로 돌려주므로 이제 완벽하게 핏(Fit)이 맞습니다.
        val results = courseService.searchCourseByAI(request)
        return ResponseEntity.ok(results)
    }

    // 4. AI 전용 코스 추천 (안드로이드 AI 검색창 호출)
    @PostMapping("/ai-search")
    fun searchCourseByAI(@RequestBody request: AiSearchRequest): ResponseEntity<List<Map<String, Any>>> {
        val recommendedCourses = courseService.searchCourseByAI(request)
        return ResponseEntity.ok(recommendedCourses)
    }

    @GetMapping("/nearby")
    fun getNearbyCourses(
        @RequestParam lat: Double,
        @RequestParam lng: Double,
        @RequestParam radius: Double,
        @RequestParam sortType: String
    ): ResponseEntity<Any> {
        // 정교한 거리 필터링은 나중에 추가하고, 일단 화면에 띄우기 위해 DB의 모든 코스를 던져줍니다!
        return ResponseEntity.ok(courseService.getAllCoursesRaw())
    }
}
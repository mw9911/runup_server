package com.example.runupserver.domain.course.repository

import com.example.runupserver.domain.course.entity.Course
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface CourseRepository : JpaRepository<Course, Long> {

    // 💡 화면(지도)에 보이는 위/경도 영역(Bounding Box) 안의 코스만 싹 쓸어옵니다.
    @Query("""
        SELECT c FROM Course c 
        WHERE c.minLat >= :minLat 
          AND c.maxLat <= :maxLat 
          AND c.minLng >= :minLng 
          AND c.maxLng <= :maxLng
    """)
    fun findCoursesInBounds(
        @Param("minLat") minLat: Double,
        @Param("maxLat") maxLat: Double,
        @Param("minLng") minLng: Double,
        @Param("maxLng") maxLng: Double
    ): List<Course>
}
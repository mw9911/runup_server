package com.example.runupserver.domain.user.service

import com.example.runupserver.domain.course.dto.CourseCreateRequest
import com.example.runupserver.domain.course.dto.Node
import com.example.runupserver.domain.course.dto.Point
import com.example.runupserver.domain.course.dto.Scores
import com.example.runupserver.domain.course.repository.CourseRepository
import com.example.runupserver.domain.course.service.CourseService
import com.example.runupserver.domain.user.dto.RunRecordResponse
import com.example.runupserver.domain.user.entity.RunRecord // 🌟 엔티티 임포트 확인
import com.example.runupserver.domain.user.entity.RunRecordRequest
import com.example.runupserver.domain.user.repository.RunRecordRepository // 🌟 리포지토리 임포트 확인
import com.example.runupserver.domain.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue // 🌟 이 녀석이 핵심입니다!
import org.springframework.data.domain.PageRequest
import java.time.LocalDate
import java.time.ZoneId


@Service
@Transactional(readOnly = true)
class RunService(
    private val runRecordRepository: RunRecordRepository,
    private val userRepository: UserRepository,
    private val courseRepository: CourseRepository, // 🌟 [에러 해결] 리포지토리 주입
    private val courseService: CourseService
) {
    // 🌟 [에러 해결] JSON 파싱을 위한 매퍼 선언
    private val objectMapper = jacksonObjectMapper()
    @Transactional
    fun saveRunRecord(uid: String, request: RunRecordRequest) {
        val user = userRepository.findByUid(uid).orElseThrow { Exception("유저 없음") }

        val courseCreateRequest = CourseCreateRequest(
            courseId = null,
            distance = request.course.distance.toDouble(),
            address = request.course.landmark,
            landmark = request.course.landmark,
            locationPoints = request.course.locationPoints.map {
                Point(it.locationPoint.latitude, it.locationPoint.longitude)
            },
            scores = Scores(
                brightness = request.course.scores.brightScore.toInt(),
                safety = request.course.scores.crowdedScore.toInt(),
                flat = request.course.scores.hardScore.toInt()
            )
        )

        val savedCourseId = courseService.saveCourse(courseCreateRequest)

        val runRecord = RunRecord(
            user = user,
            recordDate = request.recordDate,
            time = request.time,
            distance = request.course.distance,
            courseId = savedCourseId
        )

        runRecordRepository.save(runRecord)
        // 🌟 [추가된 핵심 로직] 유저의 전체 통계 누적하기!
        user.totalRunningCount += 1
        user.totalRunningDistance += request.course.distance.toLong() // 거리 더하기
        user.totalRunningTime += request.time // 시간(초) 더하기

        // 변경된 유저 정보를 저장 (JPA Dirty Checking 덕분에 생략 가능하지만 명시적으로 적어줌)
        userRepository.save(user)
        println("✅ 기록 및 코스($savedCourseId) 저장 완료!")
    }

    @Transactional(readOnly = true)
    fun getMyRuns(uid: String, filter: String?, lastDate: Long?, limit: Int): List<RunRecordResponse> {

        // 🌟 1. 필터 글자를 보고 언제부터 검색할지(시작일) 계산합니다.
        val startDate = when (filter?.uppercase()) {
            "TODAY" -> LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            "WEEK" -> LocalDate.now().minusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            "MONTH" -> LocalDate.now().minusMonths(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            else -> 0L // "ALL" 이거나 값이 없으면 태초(0)부터 검색
        }

        // 🌟 2. 가져올 개수(limit)를 Pageable 객체로 만듭니다.
        val pageable = PageRequest.of(0, limit)

        // 🌟 3. DB에 시작 날짜와 끝 날짜를 모두 넘겨서 필터링된 데이터만 뽑아옵니다!
        val runs = runRecordRepository.findMyRuns(uid, lastDate ?: Long.MAX_VALUE, startDate, pageable)

        return runs.map { run ->
            val course = courseRepository.findById(run.courseId).orElse(null)

            val nodes: List<Node> = try {
                if (course != null && course.pathData.isNotEmpty()) {
                    objectMapper.readValue<List<Node>>(course.pathData)
                } else {
                    emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }

            RunRecordResponse(
                recordId = run.id!!,
                recordDate = run.recordDate,
                time = run.time,
                distance = run.distance,
                courseName = course?.title ?: "알 수 없는 코스",
                nodes = nodes
            )
        }
    }
    @Transactional
    fun deleteRunRecord(uid: String, recordId: Long) { // 이름도 헷갈리지 않게 recordId로 바꿨습니다.
        val user = userRepository.findByUid(uid).orElseThrow { Exception("유저 없음") }

        // 🌟 1. 코스 ID가 아니라, '기록 자체의 ID(PK)'로 정확하게 내 러닝 기록을 찾아옵니다!
        val runRecord = runRecordRepository.findById(recordId)
            .orElseThrow { Exception("기록을 찾을 수 없습니다.") }

        // 🌟 (안전장치) 혹시라도 남의 기록을 지우려고 하면 막습니다.
        if (runRecord.user.uid != uid) {
            throw Exception("내 기록만 삭제할 수 있습니다.")
        }

        // 2. 삭제하기 전에, 유저의 전체 통계에서 이 기록만큼 빼주기!
        user.totalRunningCount = maxOf(0, user.totalRunningCount - 1)
        user.totalRunningDistance = maxOf(0L, user.totalRunningDistance - runRecord.distance.toLong())
        user.totalRunningTime = maxOf(0, user.totalRunningTime - runRecord.time)
        userRepository.save(user)

        // 3. 기록 완전 삭제
        runRecordRepository.delete(runRecord)

        println("✅ 기록($recordId) 삭제 및 유저 통계 차감 완료!")
    }
}
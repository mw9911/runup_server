package com.example.runupserver.domain.user.controller

import com.example.runupserver.domain.user.dto.RunRecordResponse // 🌟 새로 만든 Response DTO 임포트
import com.example.runupserver.domain.user.entity.RunRecordRequest
import com.example.runupserver.domain.user.service.RunService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/runs")
class RunController(
    private val runService: RunService
) {
    // 1. 기록 저장 (POST)
    @PostMapping
    fun saveRunRecord(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestBody request: RunRecordRequest
    ): ResponseEntity<Boolean> {
        runService.saveRunRecord(uid, request)
        return ResponseEntity.ok(true)
    }

    // 🌟 [에러 해결] 내 기록 조회 (GET)
    @GetMapping
    fun getMyRuns(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestParam(required = false, defaultValue = "ALL") filter: String, // 🌟 필터 파라미터 받기
        @RequestParam(required = false) lastDate: Long?,
        @RequestParam(defaultValue = "5") limit: Int
    ): ResponseEntity<List<RunRecordResponse>> {

        // 🌟 서비스 호출 시 filter 변수를 추가로 넘겨줍니다!
        val response = runService.getMyRuns(uid, filter, lastDate, limit)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}") // URL 경로 변수명
    fun deleteRunRecord(
        @RequestHeader("X-USER-UID") uid: String,
        @PathVariable("id") recordId: Long // 🌟 안드로이드가 보낸 번호를 recordId로 받습니다!
    ): ResponseEntity<Boolean> {
        runService.deleteRunRecord(uid, recordId)
        return ResponseEntity.ok(true)
    }
}
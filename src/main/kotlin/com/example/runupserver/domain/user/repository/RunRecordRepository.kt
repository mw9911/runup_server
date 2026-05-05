package com.example.runupserver.domain.user.repository

import com.example.runupserver.domain.user.entity.RunRecord
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface RunRecordRepository : JpaRepository<RunRecord, Long> {

    // 🌟 [수정] startDate 조건과 Pageable을 추가했습니다!
    @Query("SELECT r FROM RunRecord r WHERE r.user.uid = :uid AND r.recordDate < :lastDate AND r.recordDate >= :startDate ORDER BY r.recordDate DESC")
    fun findMyRuns(
        @Param("uid") uid: String,
        @Param("lastDate") lastDate: Long,
        @Param("startDate") startDate: Long,
        pageable: Pageable
    ): List<RunRecord>
}
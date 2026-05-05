package com.example.runupserver.domain.user.repository

import com.example.runupserver.domain.user.entity.Friend
import com.example.runupserver.domain.user.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface FriendRepository : JpaRepository<Friend, Long> {

    // 1. 둘 사이에 이미 친구 요청이 오갔거나 친구 상태인지 확인 (중복 요청 방지)
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM Friend f WHERE (f.requester = :user1 AND f.receiver = :user2) OR (f.requester = :user2 AND f.receiver = :user1)")
    fun existsFriendship(@Param("user1") user1: User, @Param("user2") user2: User): Boolean

    // 2. 나에게 온 '대기 중(PENDING)'인 친구 요청 목록 조회
    @Query("SELECT f FROM Friend f WHERE f.receiver.uid = :uid AND f.status = 'PENDING'")
    fun findPendingRequests(@Param("uid") uid: String): List<Friend>

    // 3. 나의 '진짜 친구(ACCEPTED)' 목록 조회 (내가 보냈든 받았든 상관없이)
    @Query("SELECT f FROM Friend f WHERE (f.requester.uid = :uid OR f.receiver.uid = :uid) AND f.status = 'ACCEPTED'")
    fun findMyFriends(@Param("uid") uid: String): List<Friend>

    // 4. 특정 요청 찾기 (수락할 때 사용)
    fun findByRequesterUidAndReceiverUid(requesterUid: String, receiverUid: String): Friend?
}
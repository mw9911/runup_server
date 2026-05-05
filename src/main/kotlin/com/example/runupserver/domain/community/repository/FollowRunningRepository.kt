package com.example.runupserver.domain.community.repository

import com.example.runupserver.domain.community.entity.FollowRunning
import com.example.runupserver.domain.community.entity.Post
import com.example.runupserver.domain.user.entity.User
import org.springframework.data.jpa.repository.JpaRepository

interface FollowRunningRepository : JpaRepository<FollowRunning, Long> {

    // 1. 유저와 포스트로 기존 따라뛰기 기록 찾기
    fun findByUserAndPost(user: User, post: Post): FollowRunning?

    // 2. 특정 포스트의 총 따라뛰기(팔로워) 숫자 세기
    fun countByPost(post: Post): Long
}
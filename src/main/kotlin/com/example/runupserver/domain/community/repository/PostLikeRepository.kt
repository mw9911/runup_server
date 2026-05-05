package com.example.runupserver.domain.community.repository

import com.example.runupserver.domain.community.entity.PostLike
import org.springframework.data.jpa.repository.JpaRepository
interface PostLikeRepository : JpaRepository<PostLike, Long> {
    fun findByPostIdAndUserId(postId: Long, userId: Long): PostLike?
    fun existsByPostIdAndUserId(postId: Long, userId: Long): Boolean
}
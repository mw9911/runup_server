package com.example.runupserver.domain.community.repository

import com.example.runupserver.domain.community.entity.Post
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface PostRepository : JpaRepository<Post, Long> {

    // 🌟 메인 피드용 만능 필터 쿼리
    @Query("""
        SELECT p FROM Post p 
        WHERE (:lastPostId IS NULL OR p.id < :lastPostId)
        AND (:city = '' OR p.city = :city)
        AND (:district = '' OR p.district = :district)
        AND (:dong = '' OR p.dong = :dong)
        AND (
            :scope = 'ALL' 
            OR (:scope = 'MINE' AND p.user.uid = :uid) 
            OR (:scope = 'FRIENDS' AND p.user.uid IN :friendIds)
        )
        ORDER BY p.id DESC
    """)
    fun findPostsWithFilter(
        @Param("lastPostId") lastPostId: Long?,
        @Param("city") city: String,
        @Param("district") district: String,
        @Param("dong") dong: String,
        @Param("scope") scope: String,
        @Param("uid") uid: String,
        @Param("friendIds") friendIds: List<String>,
        pageable: Pageable
    ): List<Post>

    // 🌟 활동 내역 탭별 필터 쿼리 (지역 조건 추가)
    @Query("SELECT p FROM Post p WHERE p.user.uid = :uid AND (:lastId IS NULL OR p.id < :lastId) AND (:city = '' OR p.city = :city) AND (:district = '' OR p.district = :district) AND (:dong = '' OR p.dong = :dong) ORDER BY p.id DESC")
    fun findUserPosts(uid: String, lastId: Long?, city: String, district: String, dong: String, pageable: Pageable): List<Post>

    @Query("SELECT p FROM PostLike pl JOIN pl.post p WHERE pl.user.uid = :uid AND (:lastId IS NULL OR p.id < :lastId) AND (:city = '' OR p.city = :city) AND (:district = '' OR p.district = :district) AND (:dong = '' OR p.dong = :dong) ORDER BY p.id DESC")
    fun findUserLikedPosts(uid: String, lastId: Long?, city: String, district: String, dong: String, pageable: Pageable): List<Post>

    @Query("SELECT DISTINCT p FROM Comment c JOIN c.post p WHERE c.user.uid = :uid AND (:lastId IS NULL OR p.id < :lastId) AND (:city = '' OR p.city = :city) AND (:district = '' OR p.district = :district) AND (:dong = '' OR p.dong = :dong) ORDER BY p.id DESC")
    fun findUserCommentedPosts(uid: String, lastId: Long?, city: String, district: String, dong: String, pageable: Pageable): List<Post>

    @Query("SELECT p FROM FollowRunning f JOIN f.post p WHERE f.user.uid = :uid AND (:lastId IS NULL OR p.id < :lastId) AND (:city = '' OR p.city = :city) AND (:district = '' OR p.district = :district) AND (:dong = '' OR p.dong = :dong) ORDER BY p.id DESC")
    fun findUserFollowedPosts(uid: String, lastId: Long?, city: String, district: String, dong: String, pageable: Pageable): List<Post>
}
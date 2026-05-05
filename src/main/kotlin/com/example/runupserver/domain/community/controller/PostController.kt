package com.example.runupserver.domain.community.controller

import com.example.runupserver.domain.community.dto.*
import com.example.runupserver.domain.community.service.PostService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/posts") // 🌟 안드로이드 ApiService 경로와 맞춤
class PostController(
    private val postService: PostService
) {
    @GetMapping
    fun getPosts(
        @RequestHeader("X-USER-UID", required = false) uid: String?,
        @RequestParam(required = false) lastPostId: String?,
        @RequestParam(defaultValue = "3") limit: Long,
        @RequestParam(defaultValue = "ALL") scope: String,
        @RequestParam(defaultValue = "") city: String,
        @RequestParam(defaultValue = "") district: String,
        @RequestParam(defaultValue = "") dong: String,
        @RequestParam(required = false) friendIds: List<String>?
    ): ResponseEntity<List<PostResponse>> {
        val posts = postService.getPosts(uid, lastPostId, limit, scope, city, district, dong, friendIds ?: emptyList())
        return ResponseEntity.ok(posts)
    }

    // 🌟 킬러 파트: 안드로이드에서 MultiPart와 JSON을 섞어 보낼 때 완벽히 받는 방법
    @PostMapping(consumes = ["multipart/form-data"])
    fun uploadPost(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestPart("postData") request: PostCreateRequest, // 안드로이드의 gson.toJson() 데이터를 매핑
        @RequestPart(value = "locationImages", required = false) locationImages: List<MultipartFile>?,
        @RequestPart(value = "commonImages", required = false) commonImages: List<MultipartFile>?
    ): ResponseEntity<Boolean> {
        postService.createPost(uid, request, locationImages, commonImages)
        return ResponseEntity.ok(true)
    }

    @PostMapping("/{postId}/like")
    fun toggleLike(
        @RequestHeader("X-USER-UID") uid: String,
        @PathVariable postId: Long
    ): ResponseEntity<Boolean> {
        return ResponseEntity.ok(postService.toggleLike(uid, postId))
    }

    @GetMapping("/{postId}/comments")
    fun getComments(@PathVariable postId: Long): ResponseEntity<List<CommentResponse>> {
        return ResponseEntity.ok(postService.getComments(postId))
    }

    // 안드로이드 ApiService의 request: Map<String, String> 형태를 받기 위함
    @PostMapping("/{postId}/comments")
    fun addComment(
        @RequestHeader("X-USER-UID") uid: String,
        @PathVariable postId: Long,
        @RequestBody request: Map<String, String>
    ): ResponseEntity<Boolean> {
        val content = request["content"] ?: ""
        postService.addComment(uid, postId, content)
        return ResponseEntity.ok(true)
    }

    @DeleteMapping("/{postId}")
    fun deletePost(
        @RequestHeader("X-USER-UID") uid: String,
        @PathVariable postId: Long
    ): ResponseEntity<Boolean> {
        postService.deletePost(uid, postId)
        return ResponseEntity.ok(true)
    }
    @GetMapping("/user/{targetUid}")
    fun getTargetUserPosts(
        @RequestHeader("X-USER-UID", required = false) uid: String?,
        @PathVariable targetUid: String,
        @RequestParam(defaultValue = "POSTS") tabType: String,
        @RequestParam(required = false) lastPostId: String?,
        @RequestParam(defaultValue = "4") limit: Long,
        @RequestParam(defaultValue = "") city: String,
        @RequestParam(defaultValue = "") district: String,
        @RequestParam(defaultValue = "") dong: String
    ): ResponseEntity<List<PostResponse>> {
        // 🌟 이제 8개 인자를 던져도 서비스가 잘 받습니다!
        val posts = postService.getTargetUserPosts(uid, targetUid, tabType, lastPostId, limit, city, district, dong)
        return ResponseEntity.ok(posts)
    }

    @PostMapping("/{postId}/follow")
    fun followRunning(
        @RequestHeader("X-USER-UID") uid: String,
        @PathVariable postId: Long
    ): ResponseEntity<Boolean> {
        val result = postService.followRunning(uid, postId)
        return ResponseEntity.ok(result)
    }
}
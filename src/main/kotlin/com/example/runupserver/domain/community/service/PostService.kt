package com.example.runupserver.domain.community.service

import com.example.runupserver.domain.community.dto.*
import com.example.runupserver.domain.community.entity.*
import com.example.runupserver.domain.community.repository.*
import com.example.runupserver.domain.course.entity.Course
import com.example.runupserver.domain.course.repository.CourseRepository
import com.example.runupserver.domain.user.entity.NodeDto
import com.example.runupserver.domain.user.repository.RunRecordRepository
import com.example.runupserver.domain.user.repository.UserRepository
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.util.UUID

@Service
@Transactional(readOnly = true)
class PostService(
    private val postRepository: PostRepository,
    private val postLikeRepository: PostLikeRepository,
    private val commentRepository: CommentRepository,
    private val followRunningRepository: FollowRunningRepository,
    private val userRepository: UserRepository,
    private val runRecordRepository: RunRecordRepository,
    private val courseRepository: CourseRepository
    // 🚨 1. 여기서 objectMapper를 지웠습니다!
) {
    // 🌟 2. 대신 클래스 내부에서 우리가 직접 만들어 줍니다!
    private val objectMapper = ObjectMapper()
    private val loadCount = 1L
    // 1. 메인 피드 (필터 적용 버전)
    fun getPosts(
        uid: String?, lastPostId: String?, limit: Long,
        scope: String, city: String, district: String, dong: String, friendIds: List<String>
    ): List<PostResponse> {
        val cursor = lastPostId?.toLongOrNull()
        val pageable = PageRequest.of(0, limit.toInt())
        val safeFriendIds = if (friendIds.isEmpty()) listOf("dummy") else friendIds

        val posts = postRepository.findPostsWithFilter(cursor, city, district, dong, scope, uid ?: "", safeFriendIds, pageable)
        val currentUser = uid?.let { userRepository.findByUid(it).orElse(null) }

        return posts.map { convertToPostResponse(it, currentUser != null && postLikeRepository.existsByPostIdAndUserId(it.id!!, currentUser.id!!)) }
    }
    // 2. 게시글 작성
    @Transactional
    fun createPost(
        uid: String, request: PostCreateRequest,
        locationImages: List<MultipartFile>?, commonImages: List<MultipartFile>?
    ) {
        val user = userRepository.findByUid(uid).orElseThrow { Exception("유저를 찾을 수 없습니다.") }

        // 연동할 러닝 기록 찾기
        val runRecord = request.runRecord?.recordId?.let {
            runRecordRepository.findById(it).orElse(null)
        }

        val post = Post(
            user = user,
            content = request.content,
            city = request.city ?: "",
            district = request.district ?: "",
            dong = request.dong ?: "",
            runRecord = runRecord
        )

        // 로컬 이미지 저장 로직
        val saveImage = { file: MultipartFile, type: String ->
            val fileName = UUID.randomUUID().toString() + ".jpg"
            val dest = File(System.getProperty("user.dir") + "/uploads/" + fileName)
            dest.parentFile.mkdirs()
            file.transferTo(dest)
            post.addImage(PostImage(imageUrl = "/uploads/$fileName", imageType = type))
        }

        locationImages?.forEach { saveImage(it, "LOCATION") }
        commonImages?.forEach { saveImage(it, "COMMON") }

        postRepository.save(post)
    }

    // 3. 좋아요 토글
    @Transactional
    fun toggleLike(uid: String, postId: Long): Boolean {
        val user = userRepository.findByUid(uid).orElseThrow()
        val post = postRepository.findById(postId).orElseThrow()
        val existingLike = postLikeRepository.findByPostIdAndUserId(post.id!!, user.id!!)

        return if (existingLike != null) {
            postLikeRepository.delete(existingLike)
            false
        } else {
            postLikeRepository.save(PostLike(post = post, user = user))
            true
        }
    }

    // 4. 댓글 작성
    @Transactional
    fun addComment(uid: String, postId: Long, content: String) {
        val user = userRepository.findByUid(uid).orElseThrow()
        val post = postRepository.findById(postId).orElseThrow()
        commentRepository.save(Comment(post = post, user = user, content = content))
    }

    // 5. 댓글 조회
    fun getComments(postId: Long): List<CommentResponse> {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).map { c ->
            CommentResponse(
                commentId = c.id.toString(),
                postId = postId.toString(),
                userUid = c.user.uid,
                userName = c.user.nickname,
                userProfileUrl = c.user.profileImageUrl,
                content = c.content,
                createdAt = c.createdAt
            )
        }
    }

    // 6. 게시글 삭제
    @Transactional
    fun deletePost(uid: String, postId: Long) {
        val post = postRepository.findById(postId).orElseThrow()
        if (post.user.uid == uid) postRepository.delete(post)
    }

    // 2. 활동 내역 탭 (인자 8개 버전)
    fun getTargetUserPosts(
        currentUid: String?, targetUid: String, tabType: String,
        lastPostId: String?, limit: Long,
        city: String, district: String, dong: String // 🌟 3개 추가됨!
    ): List<PostResponse> {
        val cursor = lastPostId?.toLongOrNull()
        val pageable = PageRequest.of(0, limit.toInt())

        val posts = when(tabType.uppercase()) {
            "POSTS" -> postRepository.findUserPosts(targetUid, cursor, city, district, dong, pageable)
            "LIKES", "HEARTS" -> postRepository.findUserLikedPosts(targetUid, cursor, city, district, dong, pageable)
            "COMMENTS" -> postRepository.findUserCommentedPosts(targetUid, cursor, city, district, dong, pageable)
            "FOLLOWS" -> postRepository.findUserFollowedPosts(targetUid, cursor, city, district, dong, pageable)
            else -> postRepository.findUserPosts(targetUid, cursor, city, district, dong, pageable)
        }

        val currentUser = currentUid?.let { userRepository.findByUid(it).orElse(null) }
        return posts.map { convertToPostResponse(it, currentUser != null && postLikeRepository.existsByPostIdAndUserId(it.id!!, currentUser.id!!)) }
    }

    // 💡 중복 코드를 없애기 위한 변환 도우미 함수! (기존 getPosts의 변환 로직과 동일)
    private fun convertToPostResponse(post: Post, isLiked: Boolean): PostResponse {
        val rr = post.runRecord
        val parsedNodes = if (rr != null) {
            val course = courseRepository.findById(rr.courseId).orElse(null)
            if (course != null && !course.pathData.isNullOrBlank()) {
                try {
                    val rootNode = objectMapper.readTree(course.pathData)
                    val nodesList = mutableListOf<RemoteNode>()
                    if (rootNode.isArray) {
                        for (node in rootNode) {
                            val locPoint = node.get("locationPoint") ?: node
                            val lat = locPoint.get("latitude")?.asDouble() ?: locPoint.get("lat")?.asDouble()
                            val lng = locPoint.get("longitude")?.asDouble() ?: locPoint.get("lng")?.asDouble()
                            if (lat != null && lng != null) nodesList.add(RemoteNode(lat, lng))
                        }
                    }
                    nodesList
                } catch (e: Exception) { emptyList() }
            } else emptyList()
        } else emptyList()

        val runRecordResponse = rr?.let {
            val course = courseRepository.findById(rr.courseId).orElse(null)
            RunRecordResponse(
                recordId = rr.id ?: 0L,
                distance = if (rr.distance > 0) rr.distance else (course?.distance?.toInt() ?: 0),
                time = rr.time,
                recordDate = rr.recordDate,
                nodes = parsedNodes
            )
        }

        // 🌟 [핵심 마법 코드] 주소가 "/uploads"로 시작하면 앞에 AWS 서버 주소를 강제로 붙여줍니다!
        val baseUrl = "http://15.164.226.197:8080"

        val fullProfileUrl = post.user.profileImageUrl?.let {
            if (it.startsWith("/uploads")) "$baseUrl$it" else it
        }

        return PostResponse(
            postId = post.id.toString(),
            userUid = post.user.uid,
            userName = post.user.nickname,
            userProfileUrl = fullProfileUrl, // 👈 완성된 프로필 사진 주소 삽입
            content = post.content,

            // 🌟 LOCATION 사진들과 COMMON 사진들 모두 map을 돌면서 주소를 합쳐줍니다!
            locationImages = post.images.filter { it.imageType == "LOCATION" }.map {
                val fullUrl = if (it.imageUrl.startsWith("/uploads")) "$baseUrl${it.imageUrl}" else it.imageUrl
                PostImageDto(url = fullUrl)
            },
            commonImages = post.images.filter { it.imageType == "COMMON" }.map {
                if (it.imageUrl.startsWith("/uploads")) "$baseUrl${it.imageUrl}" else it.imageUrl
            },

            runRecord = runRecordResponse,
            city = post.city,
            district = post.district,
            dong = post.dong,
            likeCount = post.likes.size,
            commentCount = post.comments.size,
            isLiked = isLiked,
            createdAt = post.createdAt.toString()
        )
    }

    // PostService.kt 내부 추가
    @Transactional
    fun followRunning(uid: String, postId: Long): Boolean {
        val user = userRepository.findByUid(uid).orElseThrow { Exception("유저를 찾을 수 없습니다.") }
        val post = postRepository.findById(postId).orElseThrow { Exception("게시물을 찾을 수 없습니다.") }

        // 1. 따라뛰기(Follow) 추가/취소 로직
        val existingFollow = followRunningRepository.findByUserAndPost(user, post)
        val isFollowing = if (existingFollow != null) {
            followRunningRepository.delete(existingFollow)
            false
        } else {
            followRunningRepository.save(FollowRunning(user = user, post = post))
            true
        }

        // 🌟 2. 5회 달성 시 공식 코스(Course) DB로 편입시키는 핵심 로직!
        val followCount = followRunningRepository.countByPost(post)

        if (followCount >= loadCount && !post.isPromoted) {
            val record = post.runRecord
            if (record != null) {
                // 🚨 RunRecord에는 좌표가 없으므로, courseId를 통해 원본 코스 데이터를 불러옵니다.
                val originalCourse = courseRepository.findById(record.courseId).orElse(null)

                if (originalCourse != null) {
                    // 🌟 원본 코스의 좌표와 정보를 그대로 복사하여 '공식 추천 코스'로 새롭게 만듭니다!
                    val officialCourse = Course(
                        title = "🔥 ${post.user.nickname}님의 인기 인증 코스", // 닉네임과 함께 화려한 제목 부여
                        distance = originalCourse.distance,
                        minLat = originalCourse.minLat,
                        maxLat = originalCourse.maxLat,
                        minLng = originalCourse.minLng,
                        maxLng = originalCourse.maxLng,
                        pathData = originalCourse.pathData, // 핵심 좌표 데이터 완벽 복사!
                        isLoop = originalCourse.isLoop,
                        vectorData = originalCourse.vectorData ?: ""
                    )

                    // 🌟 우리가 관리하는 공식 Course 테이블에 당당히 인서트!
                    courseRepository.save(officialCourse)

                    // 두 번 복사되지 않게 게시물에 도장 쾅!
                    post.isPromoted = true
                    postRepository.save(post)
                }
            }
        }
        return isFollowing
    }
}
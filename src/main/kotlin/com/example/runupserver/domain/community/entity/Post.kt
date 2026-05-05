package com.example.runupserver.domain.community.entity

import com.example.runupserver.domain.user.entity.User
import com.example.runupserver.domain.user.entity.RunRecord
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "post_images")
class PostImage(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    var post: Post? = null,

    val imageUrl: String,
    val imageType: String // "LOCATION" or "COMMON"
)

@Entity
@Table(name = "post_likes")
class PostLike(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY) val post: Post,
    @ManyToOne(fetch = FetchType.LAZY) val user: User
)

@Entity
@Table(name = "comments")
class Comment(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY) val post: Post,
    @ManyToOne(fetch = FetchType.LAZY) val user: User,
    @Column(columnDefinition = "TEXT") val content: String,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "follow_runnings")
class FollowRunning(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY) val post: Post,
    @ManyToOne(fetch = FetchType.LAZY) val user: User
)
@Entity
@Table(name = "posts")
class Post(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @Column(columnDefinition = "TEXT")
    var content: String,
    @Column(nullable = false)
    var isPromoted: Boolean = false,// 공식 코스로 승격되었는지 여부
    // 위치 정보
    var city: String = "",
    var district: String = "",
    var dong: String = "",

    // 안드로이드에서 올린 RunRecord 연동 (없을 수도 있으므로 nullable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "run_record_id")
    var runRecord: RunRecord? = null,

    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    // 다중 이미지 처리를 위한 매핑
    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    var images: MutableList<PostImage> = mutableListOf()

    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    var comments: MutableList<Comment> = mutableListOf()

    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    var likes: MutableList<PostLike> = mutableListOf()

    fun addImage(image: PostImage) {
        images.add(image)
        image.post = this
    }
}
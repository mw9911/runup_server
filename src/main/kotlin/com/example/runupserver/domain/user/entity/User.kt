package com.example.runupserver.domain.user.entity

import com.example.runupserver.domain.common.entity.BaseTimeEntity
import com.example.runupserver.domain.community.entity.Comment
import com.example.runupserver.domain.community.entity.FollowRunning
import com.example.runupserver.domain.community.entity.Post
import com.example.runupserver.domain.community.entity.PostLike
import jakarta.persistence.*

@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    // 파이어베이스 UID 또는 자체 생성 고유 ID
    @Column(unique = true, nullable = false)
    val uid: String,

    @Column(nullable = false)
    var nickname: String,

    @Column(unique = true, nullable = false)
    val email: String,

    @Column(name = "profile_image_url")
    var profileImageUrl: String? = null,

    @Column(name = "goal_distance")
    var goalDistance: Int = 0,

    @Column(name = "goal_time")
    var goalTime: Int = 0,
    // 🌟 [추가] 마이페이지 전체 통계를 위한 핵심 컬럼 3개!
    @Column(name = "total_running_count")
    var totalRunningCount: Int = 0,

    @Column(name = "total_running_distance")
    var totalRunningDistance: Long = 0L,

    @Column(name = "total_running_time")
    var totalRunningTime: Int = 0, // 초 단위 저장

    // 🌟 여기서부터 추가된 핵심 연결 고리입니다! (@OneToMany)
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL])
    val posts: MutableList<Post> = mutableListOf(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL])
    val postLikes: MutableList<PostLike> = mutableListOf(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL])
    val comments: MutableList<Comment> = mutableListOf(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL])
    val followRunnings: MutableList<FollowRunning> = mutableListOf(),
// 🌟 친구 신청을 한 기록들 (내가 requester인 경우)
    @OneToMany(mappedBy = "requester", cascade = [CascadeType.REMOVE], orphanRemoval = true)
    val sentFriendRequests: MutableList<Friend> = mutableListOf(),

// 🌟 친구 신청을 받은 기록들 (내가 receiver인 경우)
    @OneToMany(mappedBy = "receiver", cascade = [CascadeType.REMOVE], orphanRemoval = true)
    val receivedFriendRequests: MutableList<Friend> = mutableListOf(),

    // 🌟 유저 삭제 시 연결된 러닝 기록도 함께 삭제되도록 설정합니다.
    @OneToMany(mappedBy = "user", cascade = [CascadeType.REMOVE], orphanRemoval = true)
    val runRecords: MutableList<RunRecord> = mutableListOf()


) : BaseTimeEntity() // BaseTimeEntity 상속으로 createdAt 자동 적용
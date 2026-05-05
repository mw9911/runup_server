package com.example.runupserver.domain.user.entity

import com.example.runupserver.domain.common.entity.BaseTimeEntity
import jakarta.persistence.*

@Entity
@Table(
    name = "friends",
    // 똑같은 사람에게 친구 요청을 중복해서 보낼 수 없도록 차단
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["requester_id", "receiver_id"])
    ]
)
class Friend(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id") // DB 컬럼명과 일치
    val requester: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id") // DB 컬럼명과 일치
    val receiver: User,

    // 현재 친구 상태 (대기 중인지, 수락했는지)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: FriendStatus = FriendStatus.PENDING

) : BaseTimeEntity()

enum class FriendStatus {
    PENDING,  // 친구 요청 보내고 대기 중
    ACCEPTED  // 친구 수락 완료 (진짜 친구)
}


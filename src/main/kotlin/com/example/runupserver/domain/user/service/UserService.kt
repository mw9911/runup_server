package com.example.runupserver.domain.user.service

import com.example.runupserver.domain.user.entity.Friend
import com.example.runupserver.domain.user.entity.User
import com.example.runupserver.domain.user.repository.FriendRepository
import com.example.runupserver.domain.user.repository.UserRepository
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.util.UUID
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
@Service
@Transactional(readOnly = true) // 💡 기본적으로 읽기 전용으로 설정하여 DB 조회 속도를 높입니다.
class UserService(
    private val userRepository: UserRepository,
    private val friendRepository: FriendRepository
) {

    // 1. 이메일 중복 체크
    fun checkEmail(email: String): Boolean {
        // 이미 존재하면 true, 아니면 false를 반환합니다.
        return userRepository.existsByEmail(email)
    }

    // 2. 회원가입 (데이터가 변경되므로 @Transactional을 덮어씌웁니다)
    @Transactional
    fun registerUser(email: String, pw: String) {
        if (checkEmail(email)) {
            throw IllegalArgumentException("이미 가입된 이메일입니다.")
        }

        // 파이어베이스 Auth를 대체할 자체 고유 ID(UID) 생성
        val newUid = UUID.randomUUID().toString()

        val newUser = User(
            uid = newUid,
            email = email,
            nickname = "런업러너", // 기본 닉네임
            // 🚨 실제 서비스 런칭 시에는 Spring Security의 BCrypt를 사용해 비밀번호를 꼭 암호화해야 합니다!
        )
        userRepository.save(newUser)
    }

    // 3. 내 정보 조회
    fun getMyUserData(uid: String): User {
        return userRepository.findByUid(uid)
            .orElseThrow { IllegalArgumentException("존재하지 않는 유저입니다.") }
    }

    // 4. 이름 변경
    @Transactional
    fun updateUserName(uid: String, newName: String) {
        val user = getMyUserData(uid) // 유저를 먼저 찾고
        user.nickname = newName       // 이름만 바꾸면 끝!

        // 💡 JPA의 '더티 체킹(Dirty Checking)' 기능 덕분에,
        // 여기서 userRepository.save()를 호출하지 않아도 트랜잭션이 끝날 때 DB가 알아서 업데이트됩니다!
    }
    @Transactional
    fun deleteUserAccount(uid: String) {
        // 🌟 .orElseThrow 를 사용하면 Optional 상자를 열어서 진짜 User를 꺼내줍니다!
        val user = userRepository.findByUid(uid)
            .orElseThrow { IllegalArgumentException("존재하지 않는 유저입니다.") }

        userRepository.delete(user)
    }
    // 5. 목표 수정
    @Transactional
    fun updateUserGoal(uid: String, goalDistance: Int, goalTime: Int) {
        val user = getMyUserData(uid)
        user.goalDistance = goalDistance
        user.goalTime = goalTime
    }

    // 💡 로그인 로직 (반환형을 String으로 변경)
    fun loginUser(email: String, pw: String): String {
        val user = userRepository.findByEmail(email)
            .orElseThrow { IllegalArgumentException("이메일을 확인해주세요.") }
        // TODO: 비밀번호 검증
        return user.uid // 로그인 성공 시 유저의 UID를 던져줍니다.
    }

    // 💡 이미지 업로드 (S3나 로컬 저장소 로직이 들어갈 곳)
    @Transactional
    fun uploadProfileImage(uid: String, file: MultipartFile): String {
        val user = getMyUserData(uid)
        // 실제로는 파일을 저장하고 그 URL을 반환해야 합니다.
        val fakeUrl = "https://your-server.com/profiles/${uid}.jpg"
        user.profileImageUrl = fakeUrl
        return fakeUrl
    }

    // 💡 친구 신청 로직
    @Transactional
    fun sendFriendRequest(myUid: String, targetEmail: String) {
        val me = getMyUserData(myUid)
        val target = userRepository.findByEmail(targetEmail)
            .orElseThrow { IllegalArgumentException("상대방을 찾을 수 없습니다.") }

        if (friendRepository.existsFriendship(me, target)) {
            throw IllegalArgumentException("이미 친구이거나 요청 중입니다.")
        }

        val friendRequest = Friend(requester = me, receiver = target)
        friendRepository.save(friendRequest)
    }

    // 💡 친구 수락
    @Transactional
    fun acceptFriendRequest(myUid: String, requesterUid: String) {
        val friendRequest = friendRepository.findByRequesterUidAndReceiverUid(requesterUid, myUid)
            ?: throw IllegalArgumentException("존재하지 않는 친구 요청입니다.")

        // 상태를 ACCEPTED로 변경 (더티 체킹으로 자동 업데이트 됨)
        friendRequest.status = com.example.runupserver.domain.user.entity.FriendStatus.ACCEPTED
    }
    // 💡 나에게 온 친구 요청 목록 보기
    fun getPendingRequests(myUid: String): List<Map<String, String>> {
        val requests = friendRepository.findPendingRequests(myUid)
        return requests.map {
            mapOf(
                "uid" to it.requester.uid,
                "nickname" to it.requester.nickname,
                "profileImageUrl" to (it.requester.profileImageUrl ?: "")
            )
        }
    }
    // 💡 내 진짜 친구 목록 보기
    fun getMyFriendList(myUid: String): List<Map<String, String>> {
        val friendships = friendRepository.findMyFriends(myUid)

        // 내가 requester면 receiver 정보를, 내가 receiver면 requester 정보를 반환
        return friendships.map { friend ->
            val actualFriend = if (friend.requester.uid == myUid) friend.receiver else friend.requester
            mapOf(
                "uid" to actualFriend.uid,
                "nickname" to actualFriend.nickname,
                "profileImageUrl" to (actualFriend.profileImageUrl ?: "")
            )
        }
    }


    // 이메일로 유저 검색
    fun searchUserByEmail(email: String): Map<String, String> {
        // 🌟 1. 입력받은 이메일의 앞뒤 공백을 무조건 제거합니다! (trim)
        val trimmedEmail = email.trim()

        // 🌟 2. 대소문자를 무시하고 검색하는 findByEmailIgnoreCase를 사용합니다.
        val user = userRepository.findByEmailIgnoreCase(trimmedEmail)
            .orElseThrow { Exception("유저를 찾을 수 없습니다.") }

        return mapOf(
            "uid" to user.uid,
            "nickname" to user.nickname,
            "profileImageUrl" to (user.profileImageUrl ?: "")
        )
    }

    // 친구 삭제 및 거절 (양방향 모두 체크해서 삭제)
    @Transactional
    fun deleteFriendOrRequest(myUid: String, targetUid: String) {
        val f1 = friendRepository.findByRequesterUidAndReceiverUid(myUid, targetUid)
        val f2 = friendRepository.findByRequesterUidAndReceiverUid(targetUid, myUid)
        if (f1 != null) friendRepository.delete(f1)
        if (f2 != null) friendRepository.delete(f2)
    }

    // 💡 구글 로그인 로직 (반환형을 String으로 변경)
    @Transactional
    fun processGoogleLogin(idToken: String): String {
        // 1. Google ID Token 검증기 설정
        val verifier = GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory())
            // 🚨 Google Cloud Console에서 발급받은 '웹 클라이언트 ID'를 여기에 입력하세요.
            .setAudience(listOf("300166627266-1gkmlpd8g490d8se60jb79nh1vkv0b1c.apps.googleusercontent.com","119763044034-7fmna97qp33hgoke2a7f0ogpm2i8ssj3.apps.googleusercontent.com"))
            .build()

        // 2. 토큰 검증 및 데이터 추출
        val idTokenObj: GoogleIdToken? = try {
            verifier.verify(idToken)
        } catch (e: Exception) {
            throw IllegalArgumentException("구글 토큰 검증 중 오류가 발생했습니다.")
        }

        if (idTokenObj == null) {
            throw IllegalArgumentException("유효하지 않은 구글 토큰입니다.")
        }

        val payload: GoogleIdToken.Payload = idTokenObj.payload

        // 🌟 실제 사용자 정보 추출
        val email = payload.email // 실제 구글 이메일
        val nickname = payload["name"] as? String ?: "구글러너"
        val profileImageUrl = payload["picture"] as? String

        // 3. DB 확인 및 가입/로그인 처리
        val userOptional = userRepository.findByEmail(email)

        return if (userOptional.isEmpty) {
            // 신규 유저 가입
            val newUid = "google_${UUID.randomUUID().toString().substring(0, 8)}"
            val newUser = User(
                uid = newUid,
                email = email,
                nickname = nickname,
                profileImageUrl = profileImageUrl
            )
            userRepository.save(newUser)
            newUid
        } else {
            // 기존 유저 로그인 (UID 반환)
            userOptional.get().uid
        }
    }

    // 💡 여러 유저의 요약 정보 가져오기 (프로필 클릭 시 팝업용 데이터)
    fun getUsersSummary(uidList: List<String>): List<Map<String, Any>> {
        return uidList.mapNotNull { uid ->
            val user = userRepository.findByUid(uid).orElse(null)
            if (user != null) {
                mapOf(
                    "userId" to user.uid,
                    "userEmail" to user.email,
                    "userName" to user.nickname,
                    "userProfileUrl" to (user.profileImageUrl ?: ""),
                    "goalDistance" to user.goalDistance,
                    "goalTime" to user.goalTime
                )
            } else null
        }
    }

    // UserService.kt 하단에 추가
    fun getUserActivityStats(uid: String): Map<String, Any> {
        val user = userRepository.findByUid(uid).orElseThrow { Exception("유저 없음") }

        // 유저가 작성한 글, 좋아요 한 글, 댓글 단 글, 따라뛰기 한 글의 ID 리스트를 집계합니다.
        return mapOf(
            "userName" to user.nickname,
            "uploadPostIds" to user.posts.map { it.id.toString() },
            "likePostIds" to user.postLikes.map { it.post.id.toString() },
            "commentPostIds" to user.comments.map { it.post.id.toString() }.distinct(),
            "followPostIds" to user.followRunnings.map { it.post.id.toString() }
        )
    }
}
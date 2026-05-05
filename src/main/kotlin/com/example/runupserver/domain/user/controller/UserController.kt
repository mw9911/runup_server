package com.example.runupserver.domain.user.controller

import com.example.runupserver.domain.user.dto.*
import com.example.runupserver.domain.user.service.UserService
import org.springframework.boot.context.properties.bind.Bindable.mapOf
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/user") // 안드로이드의 apiService와 경로를 맞춥니다.
class UserController(
    private val userService: UserService
) {

    @GetMapping("/check-email")
    fun checkEmail(@RequestParam email: String): ResponseEntity<Boolean> {
        val isAvailable = !userService.checkEmail(email)
        return ResponseEntity.ok(isAvailable)
    }

    // 🌟 1. 회원가입 (Map으로 받아서 안드로이드의 userEmail과 이름 맞추기 + true 반환)
    @PostMapping("/register")
    fun registerUser(@RequestBody request: Map<String, String>): ResponseEntity<Boolean> {
        val email = request["userEmail"] ?: throw IllegalArgumentException("이메일이 없습니다.")
        val pw = request["userPassword"] ?: throw IllegalArgumentException("비밀번호가 없습니다.")
        userService.registerUser(email, pw)
        return ResponseEntity.ok(true)
    }

    // 🌟 2. 로그인 (Map으로 받아서 안드로이드의 userEmail과 이름 맞추기)
    @PostMapping("/login")
    fun loginUser(@RequestBody request: Map<String, String>): ResponseEntity<Map<String, String>> {
        val email = request["userEmail"] ?: throw IllegalArgumentException("이메일이 없습니다.")
        val pw = request["userPassword"] ?: throw IllegalArgumentException("비밀번호가 없습니다.")
        val uid = userService.loginUser(email, pw)
        return ResponseEntity.ok(mapOf("uid" to uid))
    }
    // 🌟 3. 목표 조회 API (새로 추가!)
    @GetMapping("/goal")
    fun getUserGoal(@RequestHeader("X-USER-UID") uid: String): ResponseEntity<Map<String, Int>> {
        val user = userService.getMyUserData(uid)
        return ResponseEntity.ok(
            mapOf(
                "goalDistance" to user.goalDistance,
                "goalTime" to user.goalTime
            )
        )
    }
    @GetMapping("/me")
    fun getMyUserData(@RequestHeader("X-USER-UID") uid: String): ResponseEntity<UserResponse> {
        val user = userService.getMyUserData(uid)
        return ResponseEntity.ok(UserResponse.from(user))
    }

    @PatchMapping("/name") // REST 규약상 일부 수정은 PATCH가 적절합니다.
    fun updateUserName(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestParam name: String
    ): ResponseEntity<Boolean> {
        userService.updateUserName(uid, name)
        return ResponseEntity.ok(true)
    }
    @DeleteMapping("/account")
    fun deleteAccount(
        @RequestHeader("X-USER-UID") uid: String
    ): ResponseEntity<Boolean> {
        userService.deleteUserAccount(uid)
        return ResponseEntity.ok(true)
    }
    @PatchMapping("/goal")
    fun updateUserGoal(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestParam distance: Int, // 안드로이드의 @Query("distance") 이름과 맞춤
        @RequestParam time: Int      // 안드로이드의 @Query("time") 이름과 맞춤
    ): ResponseEntity<Boolean> {
        // 기존 request.goalDistance 대신 바로 distance를 넘겨줍니다.
        userService.updateUserGoal(uid, distance, time)
        return ResponseEntity.ok(true)
    }

    // 💡 이미지 업로드 추가 (MultipartBody 대응)
    @PostMapping("/profile-image")
    fun uploadProfileImage(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestPart("profileImage") file: MultipartFile
    ): ResponseEntity<String> {
        val imageUrl = userService.uploadProfileImage(uid, file)
        return ResponseEntity.ok(imageUrl)
    }

    @PostMapping("/google")
    fun signInWithGoogle(@RequestBody request: Map<String, String>): ResponseEntity<Map<String, String>> {
        val idToken = request["idToken"] ?: throw IllegalArgumentException("토큰이 없습니다.")
        val uid = userService.processGoogleLogin(idToken)
        return ResponseEntity.ok(mapOf("uid" to uid)) // 🔹 JSON 형태로 감싸서 반환
    }

    // 1. 친구 요청 보내기
    @PostMapping("/friends/request")
    fun requestFriend(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestParam targetEmail: String
    ): ResponseEntity<Boolean> {
        userService.sendFriendRequest(uid, targetEmail)
        return ResponseEntity.ok(true)
    }

    // 2. 친구 요청 수락하기
    @PostMapping("/friends/accept")
    fun acceptFriend(
        @RequestHeader("X-USER-UID") uid: String,
        @RequestParam requesterUid: String
    ): ResponseEntity<Boolean> {
        userService.acceptFriendRequest(uid, requesterUid)
        return ResponseEntity.ok(true)
    }

    // 3. 나에게 온 대기 중인 요청 목록
    @GetMapping("/friends/pending")
    fun getPendingRequests(@RequestHeader("X-USER-UID") uid: String): ResponseEntity<List<Map<String, String>>> {
        return ResponseEntity.ok(userService.getPendingRequests(uid))
    }

    // 4. 내 친구 목록 조회
    @GetMapping("/friends")
    fun getFriends(@RequestHeader("X-USER-UID") uid: String): ResponseEntity<List<Map<String, String>>> {
        return ResponseEntity.ok(userService.getMyFriendList(uid))
    }

    @GetMapping("/search")
    fun searchUser(@RequestParam("email") email: String): ResponseEntity<Map<String, String>> {
        // 서비스의 수정된 함수를 호출합니다.
        return ResponseEntity.ok(userService.searchUserByEmail(email))
    }

    @DeleteMapping("/friends/{targetUid}")
    fun deleteFriend(
        @RequestHeader("X-USER-UID") uid: String,
        @PathVariable targetUid: String
    ): ResponseEntity<Boolean> {
        userService.deleteFriendOrRequest(uid, targetUid)
        return ResponseEntity.ok(true)
    }

    // 💡 프로필 팝업용 유저 요약 정보 조회 API
    @PostMapping("/summary")
    fun getUsersSummary(@RequestBody uidList: List<String>): ResponseEntity<List<Map<String, Any>>> {
        return ResponseEntity.ok(userService.getUsersSummary(uidList))
    }
    @GetMapping("/activity-stats/{uid}")
    fun getUserActivityStats(@PathVariable uid: String): ResponseEntity<Map<String, Any>> {
        return ResponseEntity.ok(userService.getUserActivityStats(uid))
    }
}
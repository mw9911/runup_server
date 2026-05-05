package com.example.runupserver.domain.common.service

import com.amazonaws.services.s3.AmazonS3Client
import com.amazonaws.services.s3.model.CannedAccessControlList
import com.amazonaws.services.s3.model.ObjectMetadata
import com.amazonaws.services.s3.model.PutObjectRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.IOException
import java.util.UUID

@Service
class S3Service(
    private val amazonS3Client: AmazonS3Client,

    @Value("\${cloud.aws.s3.bucket}")
    private val bucket: String
) {

    // 💡 안드로이드에서 받은 파일을 S3에 올리고, URL을 반환하는 함수
    fun uploadFile(file: MultipartFile): String {
        // 1. 파일 이름이 겹치지 않도록 UUID(고유 식별자)를 붙여줍니다.
        // 예: "my_photo.jpg" -> "123e4567-e89b-12d3..._my_photo.jpg"
        val originalFileName = file.originalFilename ?: "empty_file"
        val uniqueFileName = "${UUID.randomUUID()}_$originalFileName"

        // 2. 파일의 크기와 타입을 S3에게 알려주기 위한 메타데이터 생성
        val metadata = ObjectMetadata().apply {
            contentLength = file.size
            contentType = file.contentType
        }

        try {
            // 3. AWS S3에 파일 업로드 실행!
            // withCannedAcl: 누구나 이 URL로 이미지를 볼 수 있도록 읽기 권한(PublicRead) 부여
            amazonS3Client.putObject(
                PutObjectRequest(bucket, uniqueFileName, file.inputStream, metadata)
                    .withCannedAcl(CannedAccessControlList.PublicRead)
            )
        } catch (e: IOException) {
            throw IllegalArgumentException("이미지 업로드에 실패했습니다.", e)
        }

        // 4. 업로드된 이미지의 공개 URL 주소를 생성해서 반환
        return amazonS3Client.getUrl(bucket, uniqueFileName).toString()
    }

    // (선택) 여러 장의 사진을 한 번에 올릴 때 사용하는 편의 함수
    fun uploadFiles(files: List<MultipartFile>): List<String> {
        return files.map { uploadFile(it) }
    }

    // (선택) S3에서 파일 삭제하기 (게시글 삭제 시 사진도 지울 때 사용)
    fun deleteFile(fileUrl: String) {
        // URL에서 파일 이름만 추출해서 S3에서 삭제
        val fileName = fileUrl.substringAfterLast("/")
        amazonS3Client.deleteObject(bucket, fileName)
    }
}
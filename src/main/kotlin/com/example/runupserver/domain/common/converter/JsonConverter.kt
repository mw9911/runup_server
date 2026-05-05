package com.example.runupserver.domain.common.converter

import com.example.runupserver.domain.user.entity.NodeDto // 👈 패키지 경로에 맞게 임포트!
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import java.util.Collections.emptyList

@Converter
class PointListConverter : AttributeConverter<List<NodeDto>, String> {
    private val mapper = ObjectMapper()

    // 1. 엔티티(List)를 DB(String)로 저장할 때
    override fun convertToDatabaseColumn(attribute: List<NodeDto>?): String {
        if (attribute == null || attribute.isEmpty()) return "[]"
        return try {
            mapper.writeValueAsString(attribute) // 리스트를 JSON 텍스트로 압축!
        } catch (e: Exception) {
            "[]"
        }
    }

    // 2. DB(String)에서 엔티티(List)로 꺼내올 때
    override fun convertToEntityAttribute(dbData: String?): List<NodeDto> {
        if (dbData.isNullOrEmpty() || dbData == "[]") return emptyList()
        return try {
            // 텍스트를 다시 리스트로 예쁘게 풀어서 반환!
            mapper.readValue(dbData, object : TypeReference<List<NodeDto>>() {})
        } catch (e: Exception) {
            emptyList()
        }
    }
}
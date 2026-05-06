package com.idrsys.ailis.fotst.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.fotst.application.dto.response.ErrEntry
import com.idrsys.ailis.fotst.application.dto.response.TransformResult
import com.idrsys.ailis.fotst.application.dto.response.external.SalesIfFieldInfoResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ExcelTransformService(
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(ExcelTransformService::class.java)

    fun transform(
        rowData: ExcelRowData,
        fieldInfos: List<SalesIfFieldInfoResponse>
    ): TransformResult {
        val payload = mutableMapOf<String, Any?>()
        val tstItems = mutableListOf<Map<String, String>>()
        val refItems = mutableListOf<Map<String, String>>()
        val errors = mutableListOf<ErrEntry>()

        for (fieldInfo in fieldInfos) {
            val colIdx = fieldInfo.colIdx
            if (colIdx == null || colIdx < 1) continue

            val cellValue = rowData.cells[colIdx]
            if (cellValue.isNullOrBlank()) continue

            val fieldName = fieldInfo.ifFieldNm ?: "필드"

            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    val path = fieldInfo.targetPath ?: continue
                    if (path.contains('|')) {
                        val paths = path.split('|')
                        val groups = extractRegexGroups(cellValue, fieldInfo.ifFieldExps)
                        if (groups.isEmpty()) {
                            errors.add(ErrEntry("INVALID_DATA", "${fieldName}의 데이터가 잘못되었습니다.", listOf(fieldName)))
                        } else {
                            paths.forEachIndexed { i, p ->
                                val groupVal = groups.getOrNull(i)
                                if (!groupVal.isNullOrBlank()) setNestedValue(payload, p, groupVal)
                            }
                        }
                    } else {
                        val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldName)
                        if (validationError != null) errors.add(validationError)
                        val existing = getNestedValue(payload, path)
                        val merged = if (existing != null) "$existing\n$finalValue" else finalValue
                        setNestedValue(payload, path, merged)
                    }
                }
                "CT_REF" -> {
                    val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldName)
                    if (validationError != null) errors.add(validationError)
                    fieldInfo.statDtlCd?.let { refCd ->
                        refItems.add(mapOf("refCd" to refCd, "refCont" to finalValue))
                    }
                }
                "CT_TST" -> {
                    val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldName)
                    if (validationError != null) errors.add(validationError)
                    tstItems.add(mapOf("tstCd" to finalValue, "spcmCd" to ""))
                }
            }
        }

        if (tstItems.isNotEmpty()) payload["tstItems"] = tstItems
        if (refItems.isNotEmpty()) payload["refItems"] = refItems

        val payloadJson = objectMapper.writeValueAsString(payload)
        val procStatCd = if (errors.isEmpty()) "VALID_OK" else "VALID_FAIL"
        val errEntries = if (errors.isEmpty()) null else errors

        return TransformResult(payloadJson, procStatCd, errEntries)
    }

    private fun validateAndNormalize(
        value: String,
        ifFieldExps: String?,
        fieldName: String
    ): Pair<String, ErrEntry?> {
        if (ifFieldExps.isNullOrBlank()) return Pair(value, null)

        val cleanedExps = ifFieldExps.trim()

        // 키-값 매핑 형식: "A→B,C→D" — 값 변환에 사용 (예: M→GD_M,F→GD_F)
        if (cleanedExps.contains('→')) {
            val mappings = cleanedExps.split(',').mapNotNull { entry ->
                val parts = entry.split('→')
                if (parts.size == 2) parts[0].trim() to parts[1].trim() else null
            }.toMap()
            val trimmedValue = value.trim()
            val mapped = mappings[trimmedValue]
            return if (mapped != null) {
                Pair(mapped, null)
            } else {
                Pair(value, ErrEntry("INVALID_VALUE", "${fieldName}의 값($trimmedValue)이 허용된 값이 아닙니다.", listOf(fieldName, trimmedValue)))
            }
        }

        // 정규식 패턴
        return try {
            val regex = Regex(cleanedExps)
            val trimmedValue = value.trim()
            val matchResult = regex.find(trimmedValue)

            if (matchResult != null) {
                val normalizedValue = if (matchResult.groupValues.size == 2 &&
                    matchResult.groupValues[1] != matchResult.value) {
                    matchResult.groupValues[1]
                } else {
                    matchResult.value
                }
                Pair(normalizedValue, null)
            } else {
                Pair(value, ErrEntry("INVALID_DATA", "${fieldName}의 데이터가 잘못되었습니다.", listOf(fieldName)))
            }
        } catch (e: Exception) {
            log.warn("정규식 처리 오류 (필드: $fieldName, 패턴: $cleanedExps): ${e.message}")
            Pair(value, ErrEntry("VALIDATION_FAILED", "${fieldName}의 데이터 검증 중 오류가 발생했습니다.", listOf(fieldName)))
        }
    }

    private fun extractRegexGroups(value: String, pattern: String?): List<String> {
        if (pattern.isNullOrBlank()) return listOf(value)
        return try {
            val matchResult = Regex(pattern.trim()).find(value.trim()) ?: return emptyList()
            matchResult.groupValues.drop(1).filter { it.isNotEmpty() }
        } catch (e: Exception) {
            log.warn("정규식 캡처 오류 (패턴: $pattern): ${e.message}")
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun getNestedValue(map: Map<String, Any?>, path: String): Any? {
        val parts = path.split(".")
        var current: Map<String, Any?> = map
        for (i in 0 until parts.size - 1) {
            current = (current[parts[i]] as? Map<String, Any?>) ?: return null
        }
        return current[parts.last()]
    }

    @Suppress("UNCHECKED_CAST")
    private fun setNestedValue(map: MutableMap<String, Any?>, path: String, value: Any?) {
        val parts = path.split(".")
        var current: MutableMap<String, Any?> = map

        for (i in 0 until parts.size - 1) {
            val part = parts[i]
            current = current.getOrPut(part) { mutableMapOf<String, Any?>() } as MutableMap<String, Any?>
        }

        current[parts.last()] = value
    }
}

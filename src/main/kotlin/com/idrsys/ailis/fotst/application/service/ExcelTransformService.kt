package com.idrsys.ailis.fotst.application.service

import com.fasterxml.jackson.databind.ObjectMapper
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
        val errors = mutableListOf<String>()

        for (fieldInfo in fieldInfos) {
            val colIdx = fieldInfo.colIdx
            if (colIdx == null || colIdx < 1) continue

            val cellValue = rowData.cells[colIdx]
            if (cellValue.isNullOrBlank()) continue

            val (finalValue, validationError) = validateAndNormalize(
                cellValue,
                fieldInfo.ifFieldExps,
                fieldInfo.ifFieldNm ?: "필드"
            )

            if (validationError != null) errors.add(validationError)

            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    fieldInfo.targetPath?.let { path ->
                        setNestedValue(payload, path, finalValue)
                    }
                }
                "CT_REF" -> {
                    fieldInfo.statDtlCd?.let { refCd ->
                        refItems.add(mapOf("refCd" to refCd, "refCont" to finalValue))
                    }
                }
                "CT_TST" -> {
                    tstItems.add(mapOf("tstCd" to finalValue, "spcmCd" to ""))
                }
            }
        }

        if (tstItems.isNotEmpty()) payload["tstItems"] = tstItems
        if (refItems.isNotEmpty()) payload["refItems"] = refItems

        val payloadJson = objectMapper.writeValueAsString(payload)
        val procStatCd = if (errors.isEmpty()) "VALID_OK" else "VALID_FAIL"
        val errMsg = if (errors.isEmpty()) null else errors.joinToString("; ")

        return TransformResult(payloadJson, procStatCd, errMsg)
    }

    private fun validateAndNormalize(
        value: String,
        ifFieldExps: String?,
        fieldName: String
    ): Pair<String, String?> {
        if (ifFieldExps.isNullOrBlank()) return Pair(value, null)

        return try {
            val cleanedPattern = ifFieldExps.trim()
            val regex = Regex(cleanedPattern)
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
                Pair(value, "${fieldName}의 데이터가 잘못되었습니다.")
            }
        } catch (e: Exception) {
            log.warn("정규식 처리 오류 (필드: $fieldName, 패턴: $ifFieldExps): ${e.message}")
            Pair(value, "${fieldName}의 데이터 검증 중 오류가 발생했습니다.")
        }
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

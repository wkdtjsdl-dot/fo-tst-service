package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoBatchCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.fotst.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.fotst.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.fotst.application.usecase.ExcelReqInfoUseCase
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import com.idrsys.ailis.fotst.domain.model.ExcelReqInfo
import com.idrsys.ailis.fotst.shared.mapper.ExcelInfoMapper
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Service
@Transactional(readOnly = true)
class ExcelReqInfoService(
    private val excelReqInfoCustomRepository: ExcelReqInfoCustomRepository,
    private val excelReqInfoRepository: ExcelReqInfoRepository,
    private val excelInfoMapper: ExcelInfoMapper,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val tstRequestUseCase: TstRequestUseCase,
    private val excelInfoRepository: ExcelInfoRepository,
    private val spcmCustomRepository: SpcmCustomRepository
) : ExcelReqInfoUseCase {

    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    override fun getFilesByCustCd(custCd: String, reqCreateYn: Boolean?, fromDt: LocalDate?, toDt: LocalDate?): Flow<ExcelInfoResponse> {
        return excelReqInfoCustomRepository.findFilesByCustCd(custCd, reqCreateYn, fromDt, toDt)
            .map { excelInfoMapper.toResponse(it) }
    }

    override suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo> {
        return excelReqInfoCustomRepository.findRowsByExcelInfoId(excelInfoId)
    }

    @Transactional
    override suspend fun batchSave(command: ExcelReqInfoBatchCommand, userId: String): List<ExcelReqInfoRowInfo> {
        val now = LocalDateTime.now()

        for (rowCommand in command.rows) {
            val tstReqDt = rowCommand.tstReqDt ?: LocalDate.now()
            val payloadJson = ExcelReqInfo.createPayload(rowCommand.payload)

            val existing = excelReqInfoRepository.findByExcelInfoIdAndRowNo(command.excelInfoId, rowCommand.rowNo)
            if (existing != null) {
                existing.updateBatchInfo(tstReqDt, payloadJson, userId)
                excelReqInfoRepository.save(existing)
            } else {
                val newRow = ExcelReqInfo(
                    excelInfoId = command.excelInfoId,
                    tstReqDt = tstReqDt,
                    rowNo = rowCommand.rowNo,
                    procStatCd = "VALID_OK",
                    payload = payloadJson,
                    creator = userId,
                    createDtime = now,
                    updater = userId,
                    updateDtime = now
                )
                excelReqInfoRepository.save(newRow)
            }
        }

        return excelReqInfoCustomRepository.findRowsByExcelInfoId(command.excelInfoId)
    }

    @Transactional
    override suspend fun registerExcelRequest(
        command: ExcelReqInfoRegisterCommand,
        creator: String
    ): TstRequestSaveResponse {
        val custInfo = salesServicePort.getCustList(custCds = listOf(command.custCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${command.custCd})의 영업소코드를 찾을 수 없습니다.")

        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        val tstReqDt = LocalDate.now()
        val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

        val convertedTstItems = command.tstItems.map { item ->
            val custTstCd = item.tstCd
            val tstCdResponse = salesServicePort.getTstCdByCustTstCd(command.custCd, custTstCd)
            val internalTstCd = tstCdResponse?.tstCd
                ?: throw UserDefinedException("TST_CD_NOT_FOUND", "고객검사코드($custTstCd)에 매핑된 내부검사코드를 찾을 수 없습니다.")

            val spcmCd = spcmCustomRepository.findRepresentativeSpcmCdByTstCd(internalTstCd)

            TstItemSaveCommand(
                tstCd = internalTstCd,
                spcmCd = spcmCd
            )
        }

        val patBday = parsePatBday(command.patBday)

        val saveCommand = TstRequestSaveCommand(
            custCd = command.custCd,
            directAcctCd = command.directAcctCd,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqPathCd = "RITP_HPEX",
            tstReqDivCd = command.tstReqDivCd,
            tstReqStatCd = command.tstReqStatCd,
            patNm = command.patNm,
            patRrn1 = command.patRrn1,
            patGenderCd = command.patGenderCd,
            patBday = patBday,
            patAge = command.patAge,
            hospChartNo = command.hospChartNo,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            mediSbjtNm = command.mediSbjtNm,
            drNm = command.drNm,
            sikRoom = command.sikRoom,
            spcmTakeDt = command.spcmTakeDt,
            spcmStatCd = "SPCM_ST_S00",
            tstItems = convertedTstItems,
            refItems = command.refItems?.map { ref ->
                RefItemSaveCommand(
                    refCd = ref.refCd,
                    refCont = ref.refCont
                )
            },
            hstCd = "HST_C",
            hstMemo = "엑셀의뢰등록"
        )

        val result = tstRequestUseCase.saveTstRequest(saveCommand, creator)

        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        excelInfo.markAsReqCreated(creator)
        excelInfoRepository.save(excelInfo)

        return result
    }

    companion object {
        private val DATE_FORMATTERS = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("yyyy.MM.dd"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.BASIC_ISO_DATE
        )
    }

    private fun parsePatBday(raw: String?): LocalDate? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()

        if (trimmed.length == 6 && trimmed.all { it.isDigit() }) {
            return try {
                val yy = trimmed.substring(0, 2).toInt()
                val prefix = if (yy <= 30) "20" else "19"
                LocalDate.parse("$prefix$trimmed", DateTimeFormatter.BASIC_ISO_DATE)
            } catch (e: DateTimeParseException) {
                throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
            }
        }

        if (trimmed.length == 8 && trimmed.all { it.isDigit() }) {
            return try {
                LocalDate.parse(trimmed, DateTimeFormatter.BASIC_ISO_DATE)
            } catch (e: DateTimeParseException) {
                throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
            }
        }

        for (formatter in DATE_FORMATTERS) {
            try {
                return LocalDate.parse(trimmed, formatter)
            } catch (e: DateTimeParseException) {
                // try next
            }
        }

        throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
    }
}

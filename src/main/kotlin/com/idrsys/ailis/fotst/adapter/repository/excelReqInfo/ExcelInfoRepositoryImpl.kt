package com.idrsys.ailis.fotst.adapter.repository.excelReqInfo

import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ExcelInfoDataRepository : CoroutineCrudRepository<ExcelInfo, String>

@Repository
class ExcelInfoRepositoryImpl(
    private val excelInfoDataRepository: ExcelInfoDataRepository
) : ExcelInfoRepository {

    override suspend fun save(excelInfo: ExcelInfo): ExcelInfo {
        return excelInfoDataRepository.save(excelInfo)
    }

    override suspend fun findById(id: String): ExcelInfo? {
        return excelInfoDataRepository.findById(id)
    }

    override suspend fun deleteById(id: String) {
        return excelInfoDataRepository.deleteById(id)
    }
}

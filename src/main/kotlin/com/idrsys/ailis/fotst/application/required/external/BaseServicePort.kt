package com.idrsys.ailis.fotst.application.required.external

import com.idrsys.ailis.fotst.application.dto.response.inner.BaseAttachedFileResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseDepartmentResponse

interface BaseServicePort {
    suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse?
    suspend fun getAttachedFilesByGroupId(groupId: String): List<BaseAttachedFileResponse>?
    suspend fun downloadFile(attachedFileId: String): ByteArray
    suspend fun logicallyDeleteAttachedFileGroup(groupId: String)
}

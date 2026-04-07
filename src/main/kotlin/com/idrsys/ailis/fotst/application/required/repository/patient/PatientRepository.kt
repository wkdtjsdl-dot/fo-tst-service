package com.idrsys.ailis.fotst.application.required.repository.patient

import com.idrsys.ailis.fotst.domain.model.Patient

interface PatientRepository {
    suspend fun save(patient: Patient): Patient
    suspend fun findById(id: String): Patient?
    suspend fun deleteById(id: String)
}

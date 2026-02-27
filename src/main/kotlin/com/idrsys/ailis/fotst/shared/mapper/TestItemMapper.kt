package com.idrsys.ailis.fotst.shared.mapper

import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
abstract class TestItemMapper {
    abstract fun toSimpleResponse(info: TestItemSimpleInfo): TestItemSimpleResponse
}

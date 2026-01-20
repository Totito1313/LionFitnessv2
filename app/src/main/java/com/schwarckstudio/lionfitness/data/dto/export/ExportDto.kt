package com.schwarckstudio.lionfitness.data.dto.export

import kotlinx.serialization.Serializable

@Serializable
enum class ExportType {
    ROUTINE,
    WEEKLY_ROUTINE,
    PROGRAM
}

@Serializable
sealed class ExportDto {
    abstract val exportType: ExportType
    abstract val schemaVersion: Int
}

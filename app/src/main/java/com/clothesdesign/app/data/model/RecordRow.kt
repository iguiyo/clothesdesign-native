package com.clothesdesign.app.data.model

import androidx.room.Embedded

/** 报工记录 + 关联的款式名/工序名，供列表展示 */
data class RecordRow(
    @Embedded val record: WorkRecord,
    val styleName: String?,
    val processName: String?
)

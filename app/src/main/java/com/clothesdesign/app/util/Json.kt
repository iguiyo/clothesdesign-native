package com.clothesdesign.app.util

import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.data.model.StyleProcess
import com.clothesdesign.app.data.model.WorkRecord
import org.json.JSONObject

/** 实体 ↔ JSONObject，用于备份导出/导入 */
object Json {
    fun Style.toJson() = JSONObject().apply {
        put("id", id); put("style_no", styleNo); put("style_name", styleName)
        put("sample_img", sampleImg); put("remark", remark); put("createTime", createTime)
        put("isDeleted", isDeleted); put("deleteTime", deleteTime)
    }

    fun styleFromJson(o: JSONObject) = Style(
        id = o.optLong("id", 0L),
        styleNo = o.optString("style_no", ""),
        styleName = o.optString("style_name", ""),
        sampleImg = o.optString("sample_img").ifEmpty { null },
        remark = o.optString("remark").ifEmpty { null },
        createTime = o.optString("createTime", ""),
        isDeleted = o.optInt("isDeleted", 0),
        deleteTime = o.optString("deleteTime").ifEmpty { null }
    )

    fun Process.toJson() = JSONObject().apply {
        put("id", id); put("process_name", processName); put("time_price", timePrice)
        put("createTime", createTime); put("isDeleted", isDeleted); put("deleteTime", deleteTime)
    }

    fun processFromJson(o: JSONObject) = Process(
        id = o.optLong("id", 0L),
        processName = o.optString("process_name", ""),
        timePrice = o.optLong("time_price", 0L),
        createTime = o.optString("createTime", ""),
        isDeleted = o.optInt("isDeleted", 0),
        deleteTime = o.optString("deleteTime").ifEmpty { null }
    )

    fun StyleProcess.toJson() = JSONObject().apply {
        put("id", id); put("style_id", styleId); put("process_id", processId)
        put("piece_price", piecePrice); put("sort_no", sortNo); put("createTime", createTime)
        put("isDeleted", isDeleted); put("deleteTime", deleteTime)
    }

    fun linkFromJson(o: JSONObject) = StyleProcess(
        id = o.optLong("id", 0L),
        styleId = o.optLong("style_id", 0L),
        processId = o.optLong("process_id", 0L),
        piecePrice = o.optLong("piece_price", 0L),
        sortNo = o.optInt("sort_no", 0),
        createTime = o.optString("createTime").ifEmpty { null },
        isDeleted = o.optInt("isDeleted", 0),
        deleteTime = o.optString("deleteTime").ifEmpty { null }
    )

    fun WorkRecord.toJson() = JSONObject().apply {
        put("id", id); put("record_type", recordType); put("style_id", styleId)
        put("process_id", processId); put("piece_num", pieceNum); put("work_hour", workHour)
        put("unit_price", unitPrice); put("photo_paths", photoPaths); put("total_money", totalMoney)
        put("subsidy", subsidy); put("deduct", deduct); put("recordTime", recordTime)
        put("remark", remark); put("isDeleted", isDeleted); put("deleteTime", deleteTime)
    }

    fun recordFromJson(o: JSONObject) = WorkRecord(
        id = o.optLong("id", 0L),
        recordType = o.optInt("record_type", 1),
        styleId = if (o.isNull("style_id")) null else o.optLong("style_id"),
        processId = if (o.isNull("process_id")) null else o.optLong("process_id"),
        pieceNum = o.optDouble("piece_num", 0.0),
        workHour = o.optDouble("work_hour", 0.0),
        unitPrice = o.optLong("unit_price", 0L),
        photoPaths = o.optString("photo_paths", "[]"),
        totalMoney = o.optLong("total_money", 0L),
        subsidy = o.optLong("subsidy", 0L),
        deduct = o.optLong("deduct", 0L),
        recordTime = o.optString("recordTime", ""),
        remark = o.optString("remark").ifEmpty { null },
        isDeleted = o.optInt("isDeleted", 0),
        deleteTime = o.optString("deleteTime").ifEmpty { null }
    )
}

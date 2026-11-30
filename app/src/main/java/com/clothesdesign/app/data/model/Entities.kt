package com.clothesdesign.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** 服装款式 */
@Entity(tableName = "style")
data class Style(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "style_no") val styleNo: String,
    @ColumnInfo(name = "style_name") val styleName: String,
    @ColumnInfo(name = "sample_img") val sampleImg: String? = null,
    @ColumnInfo(name = "remark") val remark: String? = null,
    @ColumnInfo(name = "createTime") val createTime: String,
    @ColumnInfo(name = "isDeleted") val isDeleted: Int = 0,
    @ColumnInfo(name = "deleteTime") val deleteTime: String? = null
)

/** 工序基础表（计时单价在此统一维护） */
@Entity(tableName = "process")
data class Process(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "process_name") val processName: String,
    @ColumnInfo(name = "time_price") val timePrice: Long = 0L,
    @ColumnInfo(name = "createTime") val createTime: String,
    @ColumnInfo(name = "isDeleted") val isDeleted: Int = 0,
    @ColumnInfo(name = "deleteTime") val deleteTime: String? = null
)

/** 款式-工序关联表（计件单价一款一价，互不共用） */
@Entity(
    tableName = "style_process",
    indices = [
        androidx.room.Index(value = ["style_id", "isDeleted"]),
        androidx.room.Index(value = ["process_id", "isDeleted"])
    ]
)
data class StyleProcess(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "style_id") val styleId: Long,
    @ColumnInfo(name = "process_id") val processId: Long,
    @ColumnInfo(name = "piece_price") val piecePrice: Long = 0L,
    @ColumnInfo(name = "sort_no") val sortNo: Int = 0,
    @ColumnInfo(name = "createTime") val createTime: String? = null,
    @ColumnInfo(name = "isDeleted") val isDeleted: Int = 0,
    @ColumnInfo(name = "deleteTime") val deleteTime: String? = null
)

/**
 * 报工记录表
 * record_type: 1=计件 2=计时 3=补贴/扣款调整
 * 金额字段（unit_price / total_money / subsidy / deduct）一律存「分」
 * photo_paths：JSON 数组字符串
 */
@Entity(
    tableName = "work_record",
    indices = [
        androidx.room.Index(value = ["isDeleted", "recordTime"]),
        androidx.room.Index(value = ["style_id"]),
        androidx.room.Index(value = ["process_id"])
    ]
)
data class WorkRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "record_type") val recordType: Int = 1,
    @ColumnInfo(name = "style_id") val styleId: Long? = null,
    @ColumnInfo(name = "process_id") val processId: Long? = null,
    @ColumnInfo(name = "piece_num") val pieceNum: Double = 0.0,
    @ColumnInfo(name = "work_hour") val workHour: Double = 0.0,
    @ColumnInfo(name = "unit_price") val unitPrice: Long = 0L,
    @ColumnInfo(name = "photo_paths") val photoPaths: String = "[]",
    @ColumnInfo(name = "total_money") val totalMoney: Long = 0L,
    @ColumnInfo(name = "subsidy") val subsidy: Long = 0L,
    @ColumnInfo(name = "deduct") val deduct: Long = 0L,
    @ColumnInfo(name = "recordTime") val recordTime: String,
    @ColumnInfo(name = "remark") val remark: String? = null,
    @ColumnInfo(name = "isDeleted") val isDeleted: Int = 0,
    @ColumnInfo(name = "deleteTime") val deleteTime: String? = null
)

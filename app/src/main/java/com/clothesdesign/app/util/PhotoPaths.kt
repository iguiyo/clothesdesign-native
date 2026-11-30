package com.clothesdesign.app.util

import org.json.JSONArray

/** 图片路径 JSON 数组与 List<String> 互转，与现有 uni-app 版 photo_paths 字段格式一致 */
object PhotoPaths {
    fun parse(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun serialize(paths: List<String>): String {
        val arr = JSONArray()
        paths.forEach { arr.put(it) }
        return arr.toString()
    }
}

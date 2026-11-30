package com.clothesdesign.app.util

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/** 二维码内的每日小计 */
data class QrDayStat(val date: String, val num: Double, val hours: Double, val net: Long)

/** 统计二维码载荷（金额单位：分） */
data class StatsQrPayload(
    val rangeLabel: String,   // 今日 / 昨日 / 本周 / 本月 / 自定义
    val start: String,
    val end: String,
    val genAt: String,
    val num: Double,          // 计件件数
    val hours: Double,        // 计时工时
    val workMoney: Long,
    val subsidy: Long,
    val deduct: Long,
    val net: Long,
    val count: Int,
    val days: List<QrDayStat>
)

/**
 * 统计二维码编解码。
 * 格式：CLOTHESSTATS|V1| + Base64URL(GZIP(JSON))
 * 只有带此前缀且 JSON 校验通过的码才会被识别，其它二维码一律拒绝，
 * 满足「仅能识别本软件导出的二维码」。
 */
object StatsQr {
    private const val PREFIX = "CLOTHESSTATS|V1|"
    private const val MAX_LEN = 2800   // QR ECC-L 最大容量约 2953 字节，留出余量

    fun encode(p: StatsQrPayload): String {
        val withDays = PREFIX + b64(gzip(toJson(p, true).toByteArray(Charsets.UTF_8)))
        if (withDays.length <= MAX_LEN || p.days.isEmpty()) return withDays
        // 明细太长放不下：仅保留汇总
        return PREFIX + b64(gzip(toJson(p, false).toByteArray(Charsets.UTF_8)))
    }

    fun decode(raw: String?): StatsQrPayload? {
        if (raw.isNullOrBlank() || !raw.startsWith(PREFIX)) return null
        return try {
            val bytes = gunzip(
                Base64.decode(raw.substring(PREFIX.length), Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
            )
            val o = JSONObject(String(bytes, Charsets.UTF_8))
            if (o.optString("kind") != "stats" || o.optInt("ver") != 1) return null
            val days = mutableListOf<QrDayStat>()
            o.optJSONArray("days")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val d = arr.getJSONObject(i)
                    days.add(QrDayStat(d.optString("d"), d.optDouble("n", 0.0), d.optDouble("h", 0.0), d.optLong("m", 0L)))
                }
            }
            StatsQrPayload(
                rangeLabel = o.optString("range"),
                start = o.optString("start"),
                end = o.optString("end"),
                genAt = o.optString("genAt"),
                num = o.optDouble("num", 0.0),
                hours = o.optDouble("hours", 0.0),
                workMoney = o.optLong("workMoney", 0L),
                subsidy = o.optLong("subsidy", 0L),
                deduct = o.optLong("deduct", 0L),
                net = o.optLong("net", 0L),
                count = o.optInt("count", 0),
                days = days
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun toJson(p: StatsQrPayload, withDays: Boolean): String {
        val o = JSONObject()
            .put("kind", "stats")
            .put("ver", 1)
            .put("range", p.rangeLabel)
            .put("start", p.start)
            .put("end", p.end)
            .put("genAt", p.genAt)
            .put("num", p.num)
            .put("hours", p.hours)
            .put("workMoney", p.workMoney)
            .put("subsidy", p.subsidy)
            .put("deduct", p.deduct)
            .put("net", p.net)
            .put("count", p.count)
        if (withDays) {
            val arr = JSONArray()
            p.days.forEach { d ->
                arr.put(JSONObject().put("d", d.date).put("n", d.num).put("h", d.hours).put("m", d.net))
            }
            o.put("days", arr)
        }
        return o.toString()
    }

    private fun b64(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)

    private fun gzip(bytes: ByteArray): ByteArray = ByteArrayOutputStream().use { out ->
        GZIPOutputStream(out).use { it.write(bytes) }
        out.toByteArray()
    }

    private fun gunzip(bytes: ByteArray): ByteArray =
        GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes() }
}

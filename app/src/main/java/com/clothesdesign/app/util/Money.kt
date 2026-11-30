package com.clothesdesign.app.util

/** 金额工具：数据库中所有金额以「分」为整数存储，展示时换算为元 */
object Money {
    fun yuanToFen(yuan: Double): Long = Math.round(yuan * 100)

    fun yuanToFen(yuan: String): Long {
        val n = yuan.toDoubleOrNull() ?: return 0L
        return Math.round(n * 100)
    }

    fun fenToYuan(fen: Long): Double = fen / 100.0

    /** 分 → 元字符串，固定两位小数 */
    fun moneyText(fen: Long): String = "%.2f".format(fenToYuan(fen))

    /** 元字符串（输入框展示，去掉多余的 0） */
    fun yuanInputText(fen: Long): String {
        val v = fenToYuan(fen)
        return if (v == v.toLong().toDouble()) v.toLong().toString() else "%.2f".format(v)
    }

    /** 计件工资：单价（分/件） × 件数 */
    fun calcPieceMoney(piecePrice: Long, pieceNum: Double): Long {
        if (piecePrice == 0L || pieceNum == 0.0) return 0L
        return Math.round(piecePrice * pieceNum)
    }

    /** 计时工资：单价（分/小时） × 工时 */
    fun calcHourMoney(timePrice: Long, hours: Double): Long {
        if (timePrice == 0L || hours == 0.0) return 0L
        return Math.round(timePrice * hours)
    }
}

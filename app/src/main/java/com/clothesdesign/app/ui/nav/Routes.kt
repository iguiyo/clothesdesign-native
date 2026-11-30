package com.clothesdesign.app.ui.nav

object Routes {
    const val HOME = "home"
    const val RECORD = "record"
    const val STATS = "stats"
    const val MINE = "mine"

    const val STYLE_LIST = "style_list"
    const val STYLE_EDIT = "style_edit/{id}"      // id=-1 表示新增
    const val STYLE_DETAIL = "style_detail/{id}"

    const val PROCESS_LIST = "process_list"
    const val PROCESS_EDIT = "process_edit/{id}"  // id=-1 表示新增

    const val PIECE_WORK = "piece_work"
    const val TIME_WORK = "time_work"
    const val ADJUST = "adjust"                   // 补贴/扣款录入

    const val RECORD_DETAIL = "record_detail/{id}"

    const val SCAN = "scan"                 // 扫一扫识别统计二维码
    const val SCAN_RESULT = "scan_result"   // 扫码结果展示

    const val RECYCLE = "recycle"
    const val BACKUP = "backup"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val GUIDE = "guide"

    fun styleEdit(id: Long = -1L) = "style_edit/$id"
    fun styleDetail(id: Long) = "style_detail/$id"
    fun processEdit(id: Long = -1L) = "process_edit/$id"
    fun recordDetail(id: Long) = "record_detail/$id"
}

/** 扫码结果临时传递（二维码内容可能很长，不走路由参数） */
object ScanBus {
    @Volatile var raw: String? = null
}

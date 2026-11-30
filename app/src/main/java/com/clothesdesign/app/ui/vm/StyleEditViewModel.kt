package com.clothesdesign.app.ui.vm

import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.di.AppContainer

class StyleEditViewModel : BaseViewModel() {
    private val repo = AppContainer.styleRepo

    var editingId: Long? = null
        private set
    val styleNo = androidx.compose.runtime.mutableStateOf("")
    val styleName = androidx.compose.runtime.mutableStateOf("")
    val remark = androidx.compose.runtime.mutableStateOf("")
    val sampleImg = androidx.compose.runtime.mutableStateOf<String?>(null)

    fun load(id: Long?) {
        editingId = id
        if (id == null) return
        launch {
            val s = repo.getById(id) ?: return@launch
            styleNo.value = s.styleNo
            styleName.value = s.styleName
            remark.value = s.remark ?: ""
            sampleImg.value = s.sampleImg
        }
    }

    fun setSampleImg(path: String?) { sampleImg.value = path }

    fun save(onDone: () -> Unit) {
        val no = styleNo.value.trim()
        val name = styleName.value.trim()
        if (name.isEmpty()) { uiMsg.value = "请填写款式名称"; return }
        launch {
            val id = editingId
            if (id == null) {
                repo.create(no, name, sampleImg.value, remark.value.trim().ifEmpty { null })
            } else {
                val old = repo.getById(id) ?: Style(id, no, name, sampleImg.value, remark.value, "")
                repo.update(old.copy(styleNo = no, styleName = name, sampleImg = sampleImg.value, remark = remark.value.trim().ifEmpty { null }))
            }
            onDone()
        }
    }
}

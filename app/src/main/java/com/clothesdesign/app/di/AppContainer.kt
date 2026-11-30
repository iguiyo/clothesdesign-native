package com.clothesdesign.app.di

import com.clothesdesign.app.data.repository.ProcessRepository
import com.clothesdesign.app.data.repository.StyleRepository
import com.clothesdesign.app.data.repository.WorkRecordRepository

/** 极简依赖容器：单例仓储，供各 ViewModel 直接取用 */
object AppContainer {
    val styleRepo by lazy { StyleRepository() }
    val processRepo by lazy { ProcessRepository() }
    val recordRepo by lazy { WorkRecordRepository() }
}

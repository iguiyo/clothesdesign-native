# 保留数据库实体（Room 反射/字段映射）
-keep class com.clothesdesign.app.data.model.** { *; }

# 保留 Room 生成的实现类
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# 保留 Kotlin 元数据（Coil / 协程反射相关）
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

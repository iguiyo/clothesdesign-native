# 服装统计

一款纯本地离线的服装计件 / 计时工资记账 Android 应用。所有数据只保存在手机本机，不上传云端，也不需要注册登录。

当前版本：**v1.0.9**

## 功能

- **计件报工**：直接填写款式名、工序名、单件价格和件数，自动计算本次工资，不需要提前建档。
- **计时报工**：直接填写工作内容、时薪和工时，自动计算工资。
- **补录历史**：报工时可选择记录日期（默认今天），忘记记的可以补录到以前的日期。
- **补贴 / 扣款**：可在报工记录中附带，也可单独录入。
- **记录管理**：按日期区间筛选、计件/计时分开查看、按天分组，可修改件数、工时、单价、补贴、扣款、照片和备注。
- **每日实发折线图**：选「本周 / 本月」时显示每日实发趋势，无坐标轴，点击任意点查看当天详细。
- **统计与 Excel 导出**：按今日 / 本周 / 本月或自定义日期统计实发、工资、补贴、扣款，计件与计时可分开看，并可导出 `.xlsx` 表格，用 Excel / WPS 直接打开。
- **统计二维码导出 / 扫一扫**：统计页可把「今日 / 昨日 / 本周 / 本月」的统计汇总（含每日实发）生成为二维码，可保存到相册或分享；「我的 → 扫一扫」相机扫码或从相册识别，仅识别本软件导出的统计二维码，其它码一律拒绝，扫码结果只读展示、不改动本机数据。
- **回收站**：删除的记录、款式、工序会先进入回收站，可恢复或永久删除。
- **JSON 备份与恢复**：一键生成本机备份文件，可分享到网盘 / 电脑；换机后导入恢复。
- **照片**：报工记录可拍照或从相册添加图片。
- **款式管理 / 工序库**：可选的整理工具；报工时手输的名称也会自动归档成款式、工序，便于以后统一修改单价。

## 技术栈

- 语言：Kotlin
- UI：Jetpack Compose + Material3
- 数据库：Room（kapt 编译）
- 导航：Navigation Compose
- 图片加载：Coil
- 最低系统：Android 7.0（API 24），目标 API 35

## 构建

在 Windows PowerShell 中执行：

```powershell
$env:JAVA_HOME='D:\clothesdesign\jdk'
$env:GRADLE_USER_HOME='D:\clothesdesign\.gradle'
.\gradlew.bat assembleDebug
```

Debug 安装包输出在 `app\build\outputs\apk\debug\app-debug.apk`。

构建 release 包需要先设置签名密码环境变量（密码不会写入工程文件）：

```powershell
$env:JAVA_HOME='D:\clothesdesign\jdk'
$env:GRADLE_USER_HOME='D:\clothesdesign\.gradle'
$env:CLOTHES_STORE_PASS='你的密钥库密码'
$env:CLOTHES_KEY_PASS='你的密钥密码'
.\gradlew.bat assembleRelease
```

未设置密码时 release 不签名，debug 构建不受影响。

## 目录结构

```
app/src/main/java/com/clothesdesign/app/
├── data/      Room 数据库、表实体、DAO、仓库
├── di/        简单的依赖容器
├── ui/        Compose 页面、组件、导航、主题、ViewModel
└── util/      金额、日期、图片、JSON、分享等工具
```

## 数据说明

- 全部业务数据保存在本机 Room 数据库（`clothes.db`），应用未申请网络权限。
- 金额（单价、工资、补贴、扣款）均以「分」为整数存储，显示时换算为元，避免小数误差。
- 删除是「进回收站」而非立即清除；在回收站中永久删除才会真正移除，记录关联的照片文件也会一并删除。
- 照片保存在应用私有目录，备份 JSON 只包含数据库内容，照片文件不随备份导出。
- 卸载应用或更换手机前，请先在「备份与恢复」中导出备份并妥善保存。

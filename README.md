# 轻记账（Personal Ledger）

一个基于 Java、XML 布局和 SQLite 的 Android 个人支出记账 App。

## 功能

- 新增账单：支持金额校验、消费类别选择、备注填写，并自动记录当前时间。
- 账单列表：按时间倒序展示账单，包含分类、备注、时间和金额。
- 删除账单：支持长按或左右滑动后确认删除。
- 条件筛选：支持按消费类别、账单月份单独或组合筛选。
- 统计分析：按分类汇总支出金额，并用进度条展示消费占比。
- 本地持久化：使用 Android 原生 SQLite 保存数据，重启应用后数据不丢失。

## 技术栈

- Java
- Android XML Layout
- RecyclerView
- SQLiteOpenHelper / SQLite
- Gradle

## 运行方式

使用 Android Studio 打开项目根目录，等待 Gradle 同步完成后，选择 `app` 配置运行即可。

项目配置：

- `minSdk`: 24
- `targetSdk`: 35
- `compileSdk`: 35

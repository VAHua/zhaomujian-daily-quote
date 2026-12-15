# 朝暮笺 · A Word｜一言 · 每日一句 · 每日一言 · 桌面小组件

[![Download APK](https://img.shields.io/badge/Download-APK-brightgreen?style=for-the-badge&logo=android)](https://github.com/VAHua/zhaomujian-daily-quote/releases/latest)
[![GitHub stars](https://img.shields.io/github/stars/VAHua/zhaomujian-daily-quote?style=social)](https://github.com/VAHua/zhaomujian-daily-quote)

一个以「每日一言」为主题的 Android 应用：**Spine Still 银盐档案风格**（冷灰纸感、全高竖向书脊、黑白颗粒剧照、零圆角发丝框与菱形 NOW PLAYING 徽章）、接入 Hitokoto 公共接口，提供 **7 种桌面小组件**（含纯透明、可自定义文字颜色与对齐的样式），支持定时自动刷新，也支持轻触桌面组件换句，并会自动检查 GitHub Release 新版本。

> 关键词：一言、每日一句、每日一言、每日文案、句子收藏、Android 桌面小组件、Hitokoto、Jetpack Compose、Spine Still。
>
> English: A Spine Still archive-style Android daily-quote app with 7 home-screen widgets, Hitokoto API, local favorites, and customizable typography. Daily Quote · Android Widgets · Jetpack Compose.

- 应用名：**朝暮笺**
- 包名：`io.vahuaer.word`
- 作者：**酷安：苏格拉没有底寻雾启示**
- GitHub：[VAHua/zhaomujian-daily-quote](https://github.com/VAHua/zhaomujian-daily-quote)
- 下载：[最新 APK Release](https://github.com/VAHua/zhaomujian-daily-quote/releases/latest)

## 预览

| 今日 | 桌面小组件 | 桌面效果 |
| --- | --- | --- |
| <img src="docs/today.png" width="240" /> | <img src="docs/widgets.png" width="240" /> | <img src="docs/home.png" width="240" /> |

| 深色首页 | 深色小组件页 | 关于页 |
| --- | --- | --- |
| <img src="docs/today_dark.png" width="240" /> | <img src="docs/widgets_dark.png" width="240" /> | <img src="docs/about.png" width="240" /> |

<br />

<img src="docs/settings.png" width="240" alt="组件字号、阴影与对齐设置" />
&nbsp;&nbsp;
<img src="docs/favorites.png" width="240" alt="本地收藏夹" />

## 功能

- **每日一句**：打开应用自动拉取，支持手动「换一句」
- **7 种桌面小组件**：经典 / 墨色 / 极简 / 流光 / 宣纸 / 玻璃 / 透明
- **纯透明组件**：无背景，只显示句子，可按开关显示作者与更新时间；文字颜色可自定义（预设色 + RGB 调色盘）
- **所有样式可缩到很小**：最小高度 50dp（透明样式 44dp）；普通样式缩小时自动隐藏标题、时间、作者并收紧留白，透明样式仍按开关显示作者/时间
- **轻触换句 / 双击收藏**：点一下桌面组件换一句，双击当前句子加入收藏夹
- **同步 / 独立模式**：同步时所有组件共享同一句；独立时每个组件保存自己的句子，点哪个只换哪个
- **组件字号**：句子字号与作者/来源字号可分别调节，支持恢复自动
- **文字阴影**：一键开关组件文字的阴影效果
- **句子对齐**：可选靠左 / 居中 / 靠右，实时作用到桌面组件
- **本地收藏**：遇到喜欢的句子点一下小爱心，收藏只保存在本机，不需要服务器
- **左右滑动切换**：在页面空白处左右滑动即可切换今日 / 收藏 / 小组件 / 设置
- **轻量动效**：换句滑动淡入、页面切换、按压反馈，减少生硬切换
- **自动定时刷新**：15 分钟 / 30 分钟 / 1 小时 / 3 小时 / 6 小时 / 12 小时 / 24 小时
- **自动检查更新**：启动时自动请求 GitHub 最新 Release，与当前版本号比较；发现新版本时弹出提示并可前往下载 APK。「设置 → 软件更新」与「关于」页也支持手动检查更新，已是最新版本或网络失败都有明确状态提示
- **内容筛选**：文学、诗词、哲学、影视、网易云、动画、游戏、网络
- **显示开关**：作者出处、更新时间对所有样式生效（包括透明样式）
- **一键钉到桌面**：小组件页点「添加」，部分桌面也支持长按空白处添加
- **离线兜底**：网络不可用时展示内置古诗词，联网后自动更新
- **关于页**：应用图标、版本、作者、数据来源，以及微信 / 支付宝资助入口
- **Spine Still 档案风格**：冷灰纸色 + 黑白颗粒剧照、全高竖向书脊、零圆角 1pt 石墨发丝框、方形按压反馈与菱形 NOW PLAYING 徽章；自动跟随系统深色模式
- **统一设计 Token**：颜色、字体、字号、间距、圆角、描边与动效集中在 `SpineStillTokens.kt`，页面与组件统一读取

## 技术栈

| 层 | 选型 |
| --- | --- |
| 语言 / UI | Kotlin + Jetpack Compose + Material 3（Spine Still 自定义设计系统） |
| 小组件 | 原生 `RemoteViews` + 7 个 `AppWidgetProvider` |
| 定时任务 | WorkManager（PeriodicWorkRequest） |
| 数据 | SharedPreferences 缓存 + 设置存储 |
| 网络 | `HttpURLConnection` + `org.json`（不引额外网络库） |
| 最低版本 | Android 8.0（API 26），targetSdk 34 |

## 小组件样式

| 样式 | 视觉 | 特点 |
| --- | --- | --- |
| 经典 | 奶油纸卡片 + 棕色小字 | 圆角、细腻描边，适合浅色壁纸 |
| 墨色 | 深墨底 + 鎏金线条 | 左侧竖线 + 衬线正文，安静有分量 |
| 极简 | 半透明底 + 文字阴影 | 只留句子和留白，跟随深色模式 |
| 流光 | 紫蓝渐变 + 无衬线字 | 年轻、醒目，适合深色壁纸 |
| 宣纸 | 做旧纸色 + 朱砂「言」印 | 古书页气质 |
| 玻璃 | 深色半透明渐变 | 百搭，白色文字带柔和层次 |
| 透明 | 完全透明 | 只有文字，轻触换句；颜色与对齐可自定义 |

所有样式都在 `app/src/main/res/layout/widget_*.xml`，视觉资源在 `drawable/bg_widget_*.xml`。每个样式对应 `Providers.kt` 中的一个 `AppWidgetProvider`，在启动器的小组件列表里是独立条目。

### 透明组件的文字颜色与显示

在「设置 → 透明组件文字颜色」中选择预设色，或打开 RGB 调色盘自定义。设置会立即同步到桌面上所有透明组件。作者与更新时间会跟随文字颜色，并受「小组件显示」中的两个开关控制。深色壁纸建议浅色字，浅色壁纸建议深色字。

> 轻触小组件换一句，300ms 内再次轻触即双击收藏当前句子；需要打开应用请点桌面上的「朝暮笺」图标。

## 收藏

在今日页点句子下方的小爱心即可收藏，再点一次取消收藏；也可以直接双击桌面小组件收藏当前句子。收藏夹在底部「收藏」标签页：

- 收藏内容只保存在本机 SharedPreferences 中，不上传服务器
- 显示原句、作者出处和收藏日期
- 支持复制、分享、取消收藏
- 最多保留 200 条，新的排在前面

### 句子对齐

在「设置 → 句子对齐」中选择靠左、居中或靠右，句子与作者会立即更新到所有桌面组件；更新时间保持在右上角。

### 字号与阴影

在「设置 → 组件字号与阴影」中：

- 句子字号：11–24sp，可恢复“自动”（跟随当前样式）
- 作者/来源字号：7–14sp，可恢复“自动”
- 文字阴影：切换组件使用带阴影 / 无阴影的布局

### 同步与独立模式

在「设置 → 组件句子」中选择：

- **同步同一句**：所有组件始终显示同一条缓存句子，点任意组件会一起换句
- **各自独立**：每个组件保存自己的句子；切换时会立即为每个组件取一句，点某个组件只更新它，自动刷新也会分别取句

> 独立模式下组件数量越多，单次自动刷新消耗的网络请求越多。

## 刷新机制

1. **自动刷新**：`WidgetScheduler.schedule()` 用 WorkManager 注册唯一周期任务，间隔来自设置，最短 15 分钟（系统限制）。同步模式取一句共享，独立模式为每个组件分别取句。
2. **轻触刷新 / 双击收藏**：点击任意小组件，等待 300ms 双击窗口后刷新；若窗口内再次点击，则取消刷新并把当前句子加入本地收藏。同步模式刷新全部组件，独立模式只更新被点的组件。
3. **应用内刷新**：`AppViewModel.refresh()` 更新应用缓存；同步模式同步全部组件，独立模式为每个组件分别取句。
4. **添加/调整小组件**：`onUpdate` 先用缓存立即渲染；若缓存超过 30 分钟、不存在，或独立模式下新组件还没有自己的句子，再排一次性 WorkManager 任务补句。
5. **紧凑高度**：渲染器根据 `OPTION_APPWIDGET_MIN_HEIGHT` 判断尺寸，低于 84dp 时隐藏顶栏与作者、收紧 padding，只保留句子；透明样式仍尊重作者/时间开关。
6. **接口去重**：独立模式会为每次请求增加随机参数，并避免一次批量刷新中出现重复句子。
7. **系统省电**：Doze / 厂商省电策略可能推迟后台刷新；手动刷新不受影响。

## 目录结构

```
app/src/main/java/io/vahuaer/word/
├── AWordApp.kt                 # Application，启动时注册周期任务
├── MainActivity.kt
├── data/
│   ├── Quote.kt                # 句子、设置、离线句子
│   ├── QuoteRepository.kt      # Hitokoto 请求
│   ├── Stores.kt               # 缓存 / 设置 SharedPreferences
│   ├── Updates.kt              # GitHub Release 更新检测与记录
│   └── Favorites.kt            # 本地收藏存储
├── ui/
│   ├── AppViewModel.kt
│   ├── AWordRoot.kt            # 竖向书脊、底部导航、左右滑动、关于页切换
│   ├── components/             # 发丝框、按钮、选择框、开关、滑块、剧照、菱形徽章
│   ├── screens/                # 今日、收藏、小组件、设置、关于
│   └── theme/                  # SpineStillTokens.kt 统一 Token 与主题入口
├── widget/
│   ├── WidgetStyle.kt          # 7 种样式元数据
│   ├── Providers.kt            # 7 个 AppWidgetProvider
│   ├── BaseQuoteWidgetProvider.kt
│   ├── WidgetRenderer.kt       # RemoteViews 渲染 / 尺寸适配
│   ├── WidgetScheduler.kt      # WorkManager 调度
│   └── WidgetPin.kt            # requestPinAppWidget
└── work/RefreshWorker.kt       # 周期刷新任务
```

## 设计系统

界面遵循 **Spine Still** 银盐档案风格（规范见根目录 [`DESIGN.md`](DESIGN.md)）：

- 所有界面保留左侧 40dp 全高竖向书脊，包含顶部小菱形、0.75dp 墨色竖线与竖排刊名
- 今日页使用程序化生成的黑白颗粒剧照，带暗角与唯一一枚 `NOW / PLAYING` 菱形徽章；换句时剧照构图随之变化
- 冷灰画布 `#EBEAE8` / 深色 `#161616`，仅用墨色、石墨、锡灰、银灰的明度层级，不引入彩色强调色
- 标题使用粗窄体大写，事实与元数据使用小号无衬线体与等宽数字；正文保持常规句式大小写
- 全界面零圆角、零投影：1dp 石墨发丝框、0.5dp 银灰分隔线、按压时填充 Well 色或反色
- 颜色、排版、间距、描边与动效 Token 统一维护在 `app/src/main/java/io/vahuaer/word/ui/theme/SpineStillTokens.kt`，各页面与小组件预览共享同一套组件

## 支持作者

关于页里内置了微信 / 支付宝两种资助入口：切换渠道后显示对应收款码，旁边写有“如果你喜欢这个软件，欢迎资助作者”的文案。金额随意，纯粹是给喜欢这个应用的人一个表达心意的入口。

## 图标

根目录的 `zhao.ico` 是原始设计稿；已提取为 `drawable-nodpi/ic_launcher_foreground.png`，并搭配渐变背景生成自适应图标。

根目录的 `wechat.png`、`alipay.jpg` 是资助收款码原图；已压缩为 `drawable-nodpi/qr_wechat.png`、`qr_alipay.png` 并被关于页引用。

## 构建

```bash
# 需要 JDK 17 与 Android SDK 34
./gradlew assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

> 构建需要 JDK 17。如果系统默认 JDK 不是 17，请在 Android Studio 的 Gradle JDK 中选择 17，或设置 `JAVA_HOME` 后再执行构建。

可直接安装的 debug APK：[GitHub Releases](https://github.com/VAHua/zhaomujian-daily-quote/releases/latest)。

## 支持这个项目

如果朝暮笺帮到了你，欢迎点一个 ⭐ Star、分享给朋友，或通过 App 的关于页请作者喝一杯咖啡。

## 接口

- [Hitokoto 一言](https://hitokoto.cn)：`https://v1.hitokoto.cn/?encode=json&charset=utf-8&c=d&c=i`
- 无需 API Key
- 句子版权归原作者所有

## 可继续扩展

- 收藏分组与搜索
- 小组件点击句子直接复制
- 字体选择（楷体、宋体）
- 每日 0 点固定换句（AlarmManager 对齐午夜）
- 横向 / 方形小组件的专属排版

<div align="center">
  <img src="app/src/main/res/drawable/img_launcher_art_clean.png" alt="墨韵正音 App Icon" width="112" />
  <h1>墨韵正音 · Moyun Zhengyin</h1>
  <p><strong>温润新中式墨韵风格的中文普通话发音纠偏与跟读训练 Android 应用</strong></p>

  <p>
    <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-2E6F5E?style=flat-square" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4-B83B2A?style=flat-square" />
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-2F4858?style=flat-square" />
    <img alt="Min SDK" src="https://img.shields.io/badge/minSdk-24%20(Android%207.0+)-C27D2C?style=flat-square" />
    <img alt="Target SDK" src="https://img.shields.io/badge/targetSdk-36-2F4858?style=flat-square" />
    <a href="https://github.com/chloe6888/moyunzhengyin/releases"><img alt="Release" src="https://img.shields.io/badge/Version-v1.0.0-B83B2A?style=flat-square" /></a>
    <img alt="License" src="https://img.shields.io/badge/License-MIT-2E6F5E?style=flat-square" />
  </p>

  <p>
    <a href="#核心功能">核心功能</a> ·
    <a href="#课程体系与墨韵徽章">课程与徽章</a> ·
    <a href="#新中式视觉规范">视觉设计</a> ·
    <a href="#技术架构与目录">技术架构</a> ·
    <a href="#本地构建与发版">构建与发版</a> ·
    <a href="https://github.com/chloe6888/moyunzhengyin/releases">下载安装包</a> ·
    <a href="./CHANGELOG.md">更新日志</a>
  </p>

  <img src="app/src/main/res/drawable/img_ink_hero_banner_1797497781052.jpg" alt="墨韵正音水墨主视觉" width="760" />
</div>

---

## 项目简介

**墨韵正音（Moyun Zhengyin）** 是一款专注于中文普通话易混声韵母与声调纠偏的 Android 原生应用，重点攻克 **`h / f` 声母混淆**（如湖/福、花/发）、**平翘舌（`z/c/s` vs `zh/ch/sh`）**、**鼻边音（`n/l`）**、**前后鼻音（`in/ing`、`en/eng`）** 以及 **四声调值与绕口令语流** 等常见发音痛点。

应用以「宣纸暖白 · 朱砂红 · 黛青」新中式墨韵视觉为基底，结合真实录音对比、动态声道舌位图解、五维个人发音能力雷达图、每日三关打卡闯关与高清海报分享，让日常普通话正音训练直观、有趣且可持续。

---

## 核心功能

| 模块 | 功能亮点 |
| :--- | :--- |
| **52 节分阶正音课程** | 涵盖 `h/f` 专项（18 节）、平翘舌与鼻边音（18 节）、四声与绕口令（16 节），支持子分类筛选与 ≥85 分达标追踪。 |
| **自定义词句练声本** | 自由输入日常易错词、人名或发言稿句段，自动注音并标注重点声韵，随时加入专属练声清单。 |
| **沉浸式跟读工作台** | 真实麦克风录音（`MediaRecorder`）与波形回放（`MediaPlayer`），支持中文 TTS **1.0x 常速 / 0.7x 慢速**标准跟读对比。 |
| **多维语音诊断与逐字纠偏** | 输出**声母、韵母、声调、流利度**四维得分与朱砂印章评级，点击任意汉字即可查看口型发力建议与分步矫正方案。 |
| **交互式口型舌位与调值图解** | 基于 Compose `Canvas` 绘制动态声道舌位气流示意图（`h/f`、`zh/z`、`n/l`、前后鼻音）与五度标记法声调曲线。 |
| **五维个人发音能力雷达图** | 实时汇总历史练习记录，以动态五边形雷达图可视化呈现**声母、韵母、声调、流利度、辨析力**掌握度，支持点击薄弱维度直达专项训练。 |
| **每日三关闯关与墨韵徽章** | 每日按日期自动生成三道综合闯关（辨音开声 → 声韵精练 → 绕口终试），累计连续打卡解锁 6 枚新中式印章徽章。 |
| **高清打卡分享海报** | 内置「宣纸暖白」与「青墨描金」两套 1080×1620 离屏渲染海报模板，融合雷达图与自选印章，零存储权限一键系统分享。 |
| **专属弱项错题本** | 一键收藏薄弱词句，按发音分类集中复习巩固，练熟后可随时移出错题本。 |

---

## 课程体系与墨韵徽章

### 专项课程分布（共 52 节）
- **h / f 易混声母专项（18 节）**：单音节最小对立对（湖/福、花/发、回/飞等）→ 双音节混合辨析 → 高频易错词组 → 情境短句与综合检验。
- **平翘舌与鼻边音专项（18 节）**：`z/zh`、`c/ch`、`s/sh` 舌尖前后切换、`n/l` 鼻腔/边音对比、`in/ing` 与 `en/eng` 归音强化。
- **四声调值与绕口令实战（16 节）**：五度调值定调、上声变调、轻声儿化、经典普通话绕口令（含《化肥会挥发》《四是四十是十》等）节奏进阶。

### 6 枚新中式墨韵徽章

| 徽章名称 | 印章篆文 | 风格色系 | 解锁条件 |
| :--- | :---: | :---: | :--- |
| **初试啼声** | 初试 | 朱砂红 | 完成首次每日三关闯关打卡 |
| **三日润墨** | 润墨 | 黛青墨 | 连续打卡满 3 天 |
| **七日清音** | 清音 | 青玉绿 | 连续打卡满 7 天 |
| **半月琢玉** | 琢玉 | 赭石金 | 连续打卡满 14 天 |
| **三十成章** | 成章 | 朱砂描金 | 连续打卡满 30 天 |
| **字正腔圆** | 腔圆 | 朱砂红 | 单次每日三关闯关均分达到 90 分及以上 |

---

## 新中式视觉规范

应用同时支持**宣纸暖白（浅色）**与**深色砚台（深色）** Material 3 主题，并严格遵循 Edge-to-Edge 与 48dp 最小触控热区无障碍规范：

| 色彩语义 | 色值 | 视觉意象 |
| :--- | :---: | :--- |
| Primary 主色 | `#B83B2A` | 朱砂印泥（核心按钮、评分印章、重点音节高亮） |
| Secondary 辅色 | `#2F4858` | 黛青松烟（课程次级操作、雷达图轮廓、图解标注） |
| Tertiary 强调色 | `#2E6F5E` | 青玉翠色（达标状态、高分通过、发音准确提示） |
| Accent 点缀色 | `#C27D2C` | 赭石暖金（流利度指标、徽章描金、进阶提示） |
| Background 背景 | `#F8F4EC` | 宣纸暖白（低眩光阅读背景，减轻长时间练声眼疲劳） |

---

## 技术架构与目录

- **语言与界面**：Kotlin + Jetpack Compose + Material Design 3 + 内置思源宋体（`Noto Serif SC`）与 `Plus Jakarta Sans`
- **架构模式**：MVVM + 单向数据流（`ViewModel` + `StateFlow`）
- **本地存储**：Room SQLite（当前 Schema v4，包含 `MIGRATION_1_2`、`MIGRATION_2_3`、`MIGRATION_3_4` 无损数据迁移）
- **音频引擎**：`MediaRecorder`（AAC 录音）+ `MediaPlayer`（本机回放）+ `TextToSpeech`（中文常速/慢速示范）
- **海报分享**：Android `Bitmap` / `Canvas` 离屏高清渲染 + `FileProvider`（仅读写应用私有缓存目录，**无需申请任何存储权限**）

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # 主入口、自适应底部导航与页面编排
├── audio/
│   └── AudioCoachEngine.kt          # 录音采集、回放与中文 1.0x / 0.7x TTS 示范引擎
├── data/
│   ├── ai/
│   │   └── PronunciationAiRepository.kt # 发音诊断与自定义注音接口层（本地示例实现）
│   ├── curriculum/
│   │   ├── CuratedCurriculum.kt     # 52 节分阶正音专项课程数据
│   │   └── DailyChallengeEngine.kt  # 每日三关确定性编排与 6 枚墨韵徽章引擎
│   ├── local/                       # Room 数据库（v4）、DAO、实体与迁移脚本
│   ├── model/                       # 课程分类、练声单元、逐字诊断模型
│   └── repository/                  # 本地数据仓库与 SQL 全量统计聚合层
├── share/
│   └── InkPosterGenerator.kt        # 1080×1620 新中式打卡海报生成器与系统分享
└── ui/
    ├── MoyunViewModel.kt            # 全局 UI 状态管理、雷达统计与闯关流转
    ├── components/                  # 五维雷达图、声道舌位图解、调值曲线、印章组件
    ├── screens/                     # 练声首页、练声工作台、每日闯关、错题本、练声档案
    └── theme/                       # 宣纸暖白 / 深色砚台配色与字体排版系统
```

---

## 权限与隐私说明

| 权限 | 用途 | 申请方式 |
| :--- | :--- | :--- |
| `android.permission.RECORD_AUDIO` | 跟读练习时录制你的发音以便本机回放与评测 | 仅在点击录音时动态申请，拒绝后仍可正常听示范与看图解 |
| 存储权限 | **无需申请** | 打卡海报生成于应用私有缓存并通过 `FileProvider` 安全分享 |

> **离线说明**：当前版本所有练习流水、五维能力雷达统计、弱项错题本与每日闯关徽章均保存在本地 Room 数据库中，发音评测默认运行于本地示范诊断模式，开箱即可离线体验；代码已预留诊断接口层，后续可按需接入云端语音大模型与跨设备同步。

---

## 本地构建与发版

### 环境要求
- Android Studio Ladybug（或更高版本）
- JDK 17（编译目标兼容性为 Java 11）
- Android SDK：`compileSdk 36` / `targetSdk 36` / `minSdk 24`

### 本地编译与测试

```bash
# 1. 克隆项目
git clone https://github.com/chloe6888/moyunzhengyin.git
cd moyunzhengyin

# 2. 编译 Debug APK
./gradlew assembleDebug

# 3. 运行本地单元测试
./gradlew :app:testDebugUnitTest
```

构建产物路径：`app/build/outputs/apk/debug/app-debug.apk`

### GitHub 自动构建与发布 Release

仓库已配置 [`.github/workflows/release.yml`](./.github/workflows/release.yml) 自动化工作流，支持两种方式生成带 APK 安装包的 GitHub Release：

1. **网页端一键触发**：进入仓库 [Actions → Build and Release Android APK](https://github.com/chloe6888/moyunzhengyin/actions)，点击 **Run workflow** 并输入版本号（如 `v1.0.0`）运行。
2. **推送版本标签触发**：
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
工作流运行完成后，将自动在 [Releases](https://github.com/chloe6888/moyunzhengyin/releases) 页面生成对应版本并附上 `MoyunZhengyin-v1.0.0.apk` 下载文件。

---

## 版本记录与开源协议

- 完整版本更新日志请查看 [CHANGELOG.md](./CHANGELOG.md)。
- 本项目采用 [MIT License](https://opensource.org/licenses/MIT) 开源。

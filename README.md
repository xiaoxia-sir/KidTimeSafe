# KidTimeSafe — 儿童时间管控 APP 开发文档

> 版本：v2.1
> 更新日期：2026-02-12
> 状态：设计阶段

## 一、项目概述

### 1.1 产品定位
一款面向家长的儿童手机使用管控 APP。通过**自定义 Launcher（儿童桌面）** 创建独立的儿童空间，孩子必须**答题解锁**才能使用手机，使用时间到自动锁定。核心理念：**"答题赢时间，学习换娱乐"**。

### 1.2 目标用户
- 有学龄前 / 小学阶段儿童的家长
- 希望控制孩子手机使用时间并引导学习的家庭

### 1.3 核心功能
- **儿童空间**：自定义 Launcher，只显示白名单 APP，孩子无法退出
- **答题解锁**：进入儿童空间前必须完成答题（数学/语文/英语），支持快速答题和试卷两种模式
- **分数换时长**：试卷模式下，按得分自动分配使用时长，分数越高玩得越久
- **题库管理**：内置预置题库，家长可手动添加题目或导入试卷文件
- **家长管理**：配置白名单、答题规则、查看使用记录

### 1.4 技术路线
**纯客户端方案，无需后端服务器，无需 ADB / Root。**

家长安装 APP 后，通过权限引导页面完成设置，全程在手机上操作。

## 二、技术栈

### 2.1 基本信息
- **开发语言**：Kotlin
- **最低版本**：Android 8.0（API 26）
- **目标版本**：Android 14（API 34）
- **架构模式**：MVVM + Clean Architecture
- **构建工具**：Gradle 8.x + AGP 8.x

### 2.2 核心依赖

| 库 | 用途 |
|---|------|
| Jetpack Compose | UI 框架 |
| Room | 本地数据库（题库、使用记录） |
| DataStore | 配置存储（替代 SharedPreferences） |
| Hilt | 依赖注入 |
| WorkManager | 后台定时任务 |
| Coroutines + Flow | 异步编程 |
| MPAndroidChart | 使用记录图表 |
| Gson / Moshi | JSON 解析（题库导入导出） |

### 2.3 关键系统 API

| API | 用途 |
|-----|------|
| LauncherActivity | 自定义桌面（儿童空间核心） |
| AccessibilityService | 辅助功能，拦截系统设置等操作 |
| DeviceAdminReceiver | 设备管理员，防止 APP 被卸载 |
| UsageStatsManager | 获取 APP 使用时长统计 |
| PackageManager | 获取已安装 APP 列表 |
| WindowManager | 悬浮窗锁定界面 |
| ForegroundService | 后台保活，维持计时和监控 |

## 三、权限设计

### 3.1 权限清单

| 权限 | 类型 | 用途 |
|------|------|------|
| 设为默认桌面 | 用户手动设置 | 儿童空间核心，按 Home 回到 APP |
| 辅助功能 | 用户手动开启 | 拦截打开设置、切换桌面等行为 |
| 设备管理员 | 用户手动激活 | 防止 APP 被卸载 |
| 悬浮窗权限 | 用户手动授权 | 显示锁定界面覆盖层 |
| 使用情况访问 | 用户手动授权 | 统计 APP 使用时长 |
| 前台服务 | Manifest 声明 | 维持计时和后台监控 |
| 开机自启 | Manifest 声明 | 开机恢复儿童空间 |
| 存储权限 | 运行时申请 | 导入/导出题库文件 |

### 3.2 权限引导流程
APP 首次启动进入**权限引导页**，以分步图文方式引导家长完成设置：

```
第 1 步：设为默认桌面
  → 调用 RoleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
  → 系统弹窗让用户选择默认桌面

第 2 步：开启辅助功能
  → 跳转 Settings.ACTION_ACCESSIBILITY_SETTINGS
  → 用户找到本 APP 并开启

第 3 步：激活设备管理员
  → 调用 DevicePolicyManager 发送激活 Intent
  → 用户确认激活

第 4 步：悬浮窗权限
  → 跳转 Settings.ACTION_MANAGE_OVERLAY_PERMISSION
  → 用户开启

第 5 步：使用情况访问权限
  → 跳转 Settings.ACTION_USAGE_ACCESS_SETTINGS
  → 用户开启
```

每一步完成后自动检测并进入下一步，全部完成后进入家长端首页。

## 四、功能模块设计

### 4.1 启动流程

```
APP 启动
  │
  ├── 首次安装？
  │     └── 是 → 权限引导 → 设置家长密码 → 进入家长端
  │
  ├── 当前是儿童空间模式？
  │     └── 是 → 恢复儿童空间（答题页 或 计时中页面）
  │
  └── 否 → 家长密码验证 → 进入家长端
```

### 4.2 家长端

#### 4.2.1 密码管理
- **设置密码**：6 位数字 PIN 码
- **加密方式**：PBKDF2 + 随机盐值，存储在 DataStore 中
- **防暴力破解**：连续 5 次错误锁定 10 分钟
- **修改密码**：需先验证原密码

#### 4.2.2 白名单 APP 管理
- 展示手机已安装的第三方 APP 列表（排除系统核心 APP）
- 每个 APP 显示图标 + 名称 + 勾选框
- 支持搜索和分类筛选
- 至少选择 1 个 APP 才能保存
- 存储在 DataStore 中（包名列表）

#### 4.2.3 答题模式设置

家长可选择两种解锁模式：

**模式一：快速答题模式**
- **年龄段**：3-6 岁 / 7-9 岁 / 10-12 岁
- **题目类型**：数学 / 语文 / 英语（可多选）
- **每次题量**：1-10 题，滑动条选择
- **难度**：基础 / 进阶
- **全部答对才能解锁**，解锁后获得固定时长
- 答错可重试，无次数限制

**模式二：试卷模式（分数换时长）**
- 家长选择或导入一份试卷
- 孩子完成试卷，系统自动评分
- 根据分数对应不同使用时长，例如（100 分试卷）：
  - 0-59 分 → 不能玩
  - 60-69 分 → 10 分钟
  - 70-79 分 → 20 分钟
  - 80-89 分 → 30 分钟
  - 90-99 分 → 40 分钟
  - 100 分 → 50 分钟
- **分数段和时长完全可自定义**，家长可自由添加/修改规则

#### 4.2.4 题库管理

**题目来源：**
- **预置题库**：APP 自带基础题库，安装即可用
- **手动添加**：家长在 APP 内录入题目（输入题目 → 输入选项 → 选择正确答案 → 设置分值 → 保存）
- **导入文件**：从手机导入 JSON 格式的试卷文件
- **导出分享**：家长可导出自己创建的题库/试卷，分享给其他家长

**导入文件格式示例（JSON）：**
```json
{
  "title": "二年级数学期中测试",
  "totalScore": 100,
  "questions": [
    {
      "content": "12 + 8 = ?",
      "type": "math",
      "options": ["18", "20", "22", "24"],
      "answer": "20",
      "score": 5
    }
  ]
}
```

**试卷管理：**
- 家长可创建多份试卷，选择当前启用的试卷
- 支持编辑、删除、复制已有试卷
- 试卷列表显示：名称、总分、题目数量、创建时间

#### 4.2.5 时长设置
- **快速答题模式**：固定时长，默认 30 分钟，范围 5-120 分钟
- **试卷模式**：通过分数-时长规则自动计算
- 可设置每日累计上限

#### 4.2.6 使用记录
- **答题记录**：每次答题的正确率、用时、错题详情
- **使用记录**：每次进入儿童空间的时长、使用了哪些 APP
- **统计图表**：按日 / 周 / 月查看趋势（MPAndroidChart）

#### 4.2.7 紧急联系人
- 设置一个紧急联系人手机号
- 儿童在锁定页面可通过特定手势（如长按 5 秒）拨打

### 4.3 儿童端

#### 4.3.1 答题解锁

**快速答题模式流程：**

```
显示答题页面（卡通风格，标题"答题赢时间"）
  ↓
根据家长设置从题库随机抽题
  ↓
孩子逐题作答 → 全部完成后提交
  ↓
├── 全部答对 → 播放"真棒!"动画 + 音效 → 进入儿童空间 → 开始倒计时（固定时长）
└── 有错题 → 震动反馈 + 提示"再试一次" → 可重新答题
```

**试卷模式流程：**

```
显示试卷页面（显示试卷名称、总分、题目数量）
  ↓
孩子逐题作答（显示当前进度，如 "第 3/20 题"）
  ↓
全部完成 → 点击交卷
  ↓
系统自动评分 → 显示得分（动画展示）
  ↓
├── 达到最低分数线 → 根据分数-时长规则计算时长 → 进入儿童空间
│     例：考了 85 分 → "太棒了！获得 30 分钟游戏时间！"
└── 未达到最低分数线 → "加油！再努力一下吧~" → 可选择重新答题
```

**错题记录**：两种模式下答错的题目都自动存入 `WrongQuestion` 表，家长端可查看。

#### 4.3.2 儿童空间（自定义 Launcher）

**核心实现：**

1. **注册为 Launcher**
   在 AndroidManifest.xml 中声明：
   ```xml
   <activity android:name=".child.ChildLauncherActivity">
       <intent-filter>
           <action android:name="android.intent.action.MAIN" />
           <category android:name="android.intent.category.HOME" />
           <category android:name="android.intent.category.DEFAULT" />
       </intent-filter>
   </activity>
   ```

2. **儿童桌面界面**
   - 顶部：倒计时显示（大字体，如"剩余 29:59"）
   - 中部：白名单 APP 图标网格（图标 80dp，间距 16dp）
   - 底部："退出空间"按钮（需输入家长密码）
   - 隐藏系统状态栏和导航栏（沉浸式全屏）

3. **按 Home 键** → 系统调用默认 Launcher → 就是本 APP → 回到儿童桌面 ✅

#### 4.3.3 防逃逸机制

| 孩子的操作 | 防护方式 |
|-----------|----------|
| 按 Home 键 | APP 就是默认 Launcher，回到儿童桌面 |
| 按返回键 | Activity 重写 onBackPressed()，不响应 |
| 下拉通知栏 | WindowManager 添加覆盖层拦截 |
| 打开系统设置 | AccessibilityService 检测并自动跳回 |
| 切换默认桌面 | AccessibilityService 拦截设置页面操作 |
| 卸载 APP | DeviceAdminReceiver 阻止卸载 |
| 强杀进程 | ForegroundService + WorkManager 自动重启 |
| 重启手机 | BOOT_COMPLETED 广播接收器，开机恢复儿童空间 |

#### 4.3.4 时间到锁定

```
倒计时结束
  ↓
退出儿童空间中的 APP
  ↓
显示锁定页（全屏卡通插画 + "时间到啦，休息一下吧~"）
  ↓
├── 家长输入密码 → 进入家长端
└── 孩子点击"再玩一会" → 重新答题 → 解锁新一轮时间
```

### 4.4 错题本
- 自动记录每次答错的题目
- 家长端可查看，支持按类型、年龄段筛选
- 支持"重做错题"功能

## 五、数据库设计

### 5.1 Room 数据库表

**Question（题目表，用于快速答题模式和独立题库）**
```
id: Long (PK, 自增)
type: String (math / chinese / english)
ageGroup: String (3-6 / 7-9 / 10-12)
difficulty: String (basic / advanced)
content: String (题目内容)
options: String (JSON 数组)
answer: String (正确答案)
imageRes: Int? (配图资源 ID，可空)
source: String (preset / custom，预置或家长自建)
```

**Exam（试卷表）**
```
id: Long (PK, 自增)
title: String (试卷名称，如 "二年级数学期中测试")
totalScore: Int (试卷总分，如 100)
source: String (preset / custom / imported)
createdAt: Long (创建时间戳)
isActive: Boolean (是否为当前启用的试卷)
```

**ExamQuestion（试卷题目表）**
```
id: Long (PK, 自增)
examId: Long (FK → Exam.id)
content: String (题目内容)
type: String (math / chinese / english)
options: String (JSON 数组)
answer: String (正确答案)
score: Int (该题分值，如 5 分)
imageRes: Int? (配图资源 ID，可空)
sortOrder: Int (题目顺序)
```

**ScoreTimeRule（分数-时长规则表）**
```
id: Long (PK, 自增)
examId: Long (FK → Exam.id，可空则为全局规则)
minScore: Int (最低分，如 60)
maxScore: Int (最高分，如 69)
rewardMinutes: Int (奖励时长，如 10 分钟)
```

**WrongQuestion（错题本）**
```
id: Long (PK, 自增)
questionContent: String (题目内容，冗余存储避免依赖)
questionOptions: String (选项 JSON)
correctAnswer: String (正确答案)
childAnswer: String (孩子的答案)
questionType: String (题目类型)
sourceType: String (quiz / exam，来自快速答题还是试卷)
timestamp: Long
```

**QuizRecord（答题/考试记录）**
```
id: Long (PK, 自增)
mode: String (quiz / exam，快速答题或试卷模式)
examId: Long? (试卷模式时关联的试卷 ID)
totalQuestions: Int
correctCount: Int
totalScore: Int? (试卷模式的总分)
earnedScore: Int? (试卷模式的得分)
rewardMinutes: Int (获得的游戏时长)
durationSeconds: Int (答题用时)
timestamp: Long
```

**SessionRecord（使用记录）**
```
id: Long (PK, 自增)
startTime: Long
endTime: Long
allowedMinutes: Int
actualMinutes: Int
appsUsed: String (JSON, 包名 + 使用时长)
```

### 5.2 DataStore 存储项

```
parentPinHash: String          // 家长密码 PBKDF2 哈希
parentPinSalt: String          // 盐值
isInChildMode: Boolean         // 当前是否在儿童空间
whitelistPackages: Set<String> // 白名单 APP 包名

// 答题模式配置
unlockMode: String             // 解锁模式：quiz（快速答题）/ exam（试卷）

// 快速答题模式配置
ageGroup: String               // 年龄段
questionTypes: Set<String>     // 题目类型
questionCount: Int             // 每次题量
difficulty: String             // 难度
quizFixedMinutes: Int          // 快速答题模式固定时长

// 试卷模式配置
activeExamId: Long             // 当前启用的试卷 ID

// 通用配置
dailyLimitMinutes: Int         // 每日累计上限
emergencyContact: String       // 紧急联系人号码
remainingSeconds: Long         // 当前剩余秒数（用于恢复）
```

## 六、项目结构

```
com.kidtimesafe
├── app/                          # Application 类、Hilt 配置
├── data/
│   ├── db/                       # Room 数据库、Entity、DAO
│   ├── datastore/                # DataStore 存储
│   └── repository/               # 数据仓库
├── domain/
│   ├── model/                    # 业务模型
│   └── usecase/                  # 用例（答题逻辑、计时逻辑等）
├── ui/
│   ├── parent/                   # 家长端页面
│   │   ├── password/             # 密码设置/验证
│   │   ├── whitelist/            # 白名单管理
│   │   ├── quiz_setting/         # 答题模式设置
│   │   ├── exam_manage/          # 试卷管理（创建/编辑/导入/导出）
│   │   ├── question_manage/      # 题库管理（添加/编辑题目）
│   │   ├── score_rule/           # 分数-时长规则设置
│   │   ├── time_setting/         # 时长设置
│   │   └── records/              # 使用记录
│   ├── child/                    # 儿童端页面
│   │   ├── launcher/             # 儿童桌面 Launcher
│   │   ├── quiz/                 # 快速答题页面
│   │   ├── exam/                 # 试卷答题页面
│   │   ├── score/                # 评分结果页面
│   │   └── lock/                 # 锁定页面
│   └── setup/                    # 权限引导页
├── service/
│   ├── ChildModeService.kt      # 前台服务（计时、监控）
│   ├── AppGuardService.kt       # 辅助功能服务（拦截系统操作）
│   └── BootReceiver.kt          # 开机广播接收器
└── util/                         # 工具类（加密、时间格式等）
```

## 七、UI 设计规范

### 7.1 儿童端
- **风格**：卡通、圆润、活泼
- **主色**：#FF9E43（橙色）
- **辅色**：#4CAF50（绿色）
- **字体**：大号圆润字体，最小 18sp
- **按钮**：最小 56dp 触摸区域，明确点击反馈
- **交互**：配合动画和音效（答对鼓励、答错提示）

### 7.2 家长端
- **风格**：简洁、清晰
- **主色**：#2196F3（蓝色）
- **布局**：卡片式功能入口，操作路径简短
- **适配**：手机竖屏为主

## 八、开发计划

### 第一阶段：基础框架（2 周）
- 项目搭建（MVVM + Hilt + Room + Compose）
- 家长密码设置 / 验证
- 权限引导页面
- DataStore 配置模块

### 第二阶段：家长端功能（3 周）
- 白名单 APP 管理
- 答题模式设置（快速答题 + 试卷模式）
- 题库管理（手动添加题目）
- 试卷管理（创建/编辑/导入/导出试卷）
- 分数-时长规则设置
- 时长设置页面
- 紧急联系人设置

### 第三阶段：儿童端核心（3 周）
- 题库数据库 + 预置题目 + 预置试卷
- 快速答题页面 + 解锁逻辑
- 试卷答题页面 + 评分 + 分数换时长逻辑
- 自定义 Launcher 儿童桌面
- 倒计时 + 锁定页面

### 第四阶段：防护机制（2 周）
- AccessibilityService 辅助功能拦截
- DeviceAdminReceiver 防卸载
- ForegroundService 保活
- 开机自启恢复
- 防逃逸全面测试

### 第五阶段：记录与优化（2 周）
- 使用记录统计
- 错题本功能
- 图表展示
- UI 细节打磨 + 动画音效

### 第六阶段：测试与发布（1 周）
- 主流机型兼容性测试（小米/华为/OPPO/vivo/三星）
- 性能优化（内存、电量）
- 应用商店上架准备

**总计约 13 周。**

## 九、注意事项

### 9.1 品牌适配
不同厂商系统对后台服务、自启动、辅助功能有不同限制：
- **小米**：需引导用户关闭"电池优化"、开启"自启动"
- **华为**：需引导进入"电池管理"设置为"不限制"
- **OPPO/vivo**：需引导加入"省电白名单"
- APP 内提供各品牌的图文适配指南

### 9.2 安全性
- 家长密码使用 PBKDF2 + 随机盐值哈希存储
- DataStore 中的敏感数据使用 EncryptedDataStore
- 儿童空间内不暴露文件管理、浏览器等高风险 APP（即使在白名单中也建议家长注意）

### 9.3 用户体验
- 权限引导必须清晰易懂，每步配图说明
- 儿童端交互要充分考虑低龄用户，按钮大、文字少、反馈明确
- 锁定页面不能让孩子焦虑，用温和友好的提示语

### 9.4 合规性
- 遵守《个人信息保护法》中关于未成年人信息保护的要求
- 应用商店上架需提供隐私政策
- 不收集、不上传任何用户数据（纯本地方案）

# MoeLedger - 企业级个人财务管理APP

> 一个功能完整、架构清晰的Android个人财务管理应用

## 项目简介

MoeLedger 是一款基于 Kotlin + Jetpack Compose 开发的企业级个人财务管理APP，采用 Clean Architecture 架构，支持多主题、多语言、云同步等功能。

## 技术栈

| 类别 | 技术 |
|------|------|
| 开发语言 | Kotlin 2.x |
| UI框架 | Jetpack Compose |
| 架构模式 | Clean Architecture + MVVM |
| 依赖注入 | Hilt |
| 本地数据库 | Room |
| 网络请求 | Retrofit + OkHttp |
| 序列化 | Kotlinx Serialization |
| 导航 | Navigation Compose |
| 图片加载 | Coil |
| 异步处理 | Coroutines + Flow |
| 分页 | Paging 3 |

## 项目结构

```
MoeLedger/
├── app/                              # 应用模块
├── core/                             # 核心模块
│   ├── common/                       # 通用工具
│   ├── data/                         # 数据层公共组件
│   ├── domain/                       # 领域层公共组件
│   ├── database/                     # Room 数据库
│   ├── network/                      # 网络层
│   ├── ui/                           # UI 组件
│   └── plugin/                       # 插件化核心
├── feature/                          # 功能模块
│   ├── auth/                         # 认证模块
│   ├── home/                         # 首页模块
│   ├── transaction/                  # 交易模块
│   ├── category/                     # 分类模块
│   ├── account/                      # 账户模块
│   ├── budget/                       # 预算模块
│   ├── debt/                         # 债务模块
│   ├── report/                       # 报告模块
│   ├── stats/                        # 统计模块
│   ├── ai/                           # AI分析模块
│   ├── export/                       # 导入导出模块
│   ├── settings/                     # 设置模块
│   └── sync/                         # 云同步模块
├── plugin-registry/                  # 插件注册表
├── buildSrc/                         # 构建配置
└── gradle/                           # Gradle 配置
```

## 功能模块

### 核心功能
- ✅ 收入/支出/转账记录
- ✅ 多账户管理
- ✅ 分类管理 (300+ 图标)
- ✅ 标签系统
- ✅ 图片附件
- ✅ 位置记录
- ✅ 多货币支持

### 借贷管理
- ✅ 借款记录
- ✅ 还款管理
- ✅ 债权/债务追踪
- ✅ 逾期提醒
- ✅ 利息计算

### 预算管理
- ✅ 分类预算
- ✅ 预算追踪
- ✅ 超支预警
- ✅ 预算分析

### 数据分析
- ✅ 日/周/月/季/年统计
- ✅ 分类统计
- ✅ 标签统计
- ✅ 资产趋势
- ✅ 现金流分析
- ✅ 交互图表

### AI 分析
- ✅ 消费习惯分析
- ✅ 异常检测
- ✅ 预算建议
- ✅ 债务风险分析
- ✅ 资产健康评分
- ✅ 多AI Provider支持

### 报告系统
- ✅ 月度/季度/年度报告
- ✅ PDF 生成
- ✅ 图表可视化
- ✅ 分享/打印

### 数据管理
- ✅ 微信/支付宝账单导入
- ✅ 数据导出
- ✅ GitHub/Gitee 云备份
- ✅ 增量同步

## 快速开始

### 环境要求

- Android Studio Hedgehog 2023.1.1+
- JDK 21
- Android SDK 35

### 安装步骤

1. 克隆项目
```bash
git clone https://github.com/your-username/MoeLedger.git
```

2. 配置 API Keys
```properties
# local.properties
GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret
GITEE_CLIENT_ID=your_gitee_client_id
GITEE_CLIENT_SECRET=your_gitee_client_secret
OPENAI_API_KEY=your_openai_api_key
```

3. 同步项目
```bash
./gradlew sync
```

4. 运行应用

## 架构说明

### Clean Architecture

```
┌─────────────────────────────────────────────┐
│                 Presentation Layer           │
│  ┌──────────┐    ┌──────────────┐          │
│  │   UI     │◄───│  ViewModel   │          │
│  │ (Compose)│    │  (StateFlow) │          │
│  └──────────┘    └──────┬───────┘          │
│                         │                   │
├─────────────────────────┼───────────────────┤
│                 Domain Layer                │
│  ┌──────────────┐    ┌──────────────┐      │
│  │   UseCase    │◄───│   Model      │      │
│  └──────┬───────┘    └──────────────┘      │
│         │                                   │
├─────────┼───────────────────────────────────┤
│                 Data Layer                   │
│  ┌──────────────┐    ┌──────────────┐      │
│  │ Repository   │───►│ Local/Remote │      │
│  │  Impl        │    │ DataSource   │      │
│  └──────────────┘    └──────────────┘      │
└─────────────────────────────────────────────┘
```

### 数据流

```
UI (Compose) → ViewModel → UseCase → Repository → DataSource
     ↑                                        ↓
     └──────────── StateFlow/Flow ←───────────┘
```

## 测试

### 单元测试

```bash
./gradlew testDebugUnitTest
```

### 仪器化测试

```bash
./gradlew connectedDebugAndroidTest
```

### 代码质量

```bash
./gradlew lintDebug
./gradlew detekt
./gradlew ktlintCheck
```

## CI/CD

项目使用 GitHub Actions 进行持续集成和部署：

- **代码检查**: Lint、Detekt、Ktlint
- **单元测试**: JUnit + MockK + Turbine
- **构建**: Debug/Release APK
- **发布**: Google Play

## 主题支持

- 🌸 樱花粉 (默认)
- 🍦 奶油风
- 🍵 抹茶绿
- 🌤️ 天空蓝
- 🐱 猫咪主题
- 🐰 兔兔主题

## 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 LICENSE 文件了解详情

## 联系方式

- 项目主页: https://github.com/your-username/MoeLedger
- 问题反馈: https://github.com/your-username/MoeLedger/issues

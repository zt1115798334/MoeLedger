# AI Module - 智能分析模块

## 目录结构

```
feature/ai/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/ai/
    ├── presentation/                          # 表现层
    │   ├── AiUiState.kt                      # UI状态定义
    │   ├── AiViewModel.kt                    # ViewModel
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── AiModels.kt                   # 领域模型
    │   ├── repository/
    │   │   └── AiRepository.kt               # Repository接口
    │   └── usecase/
    │       └── AiUseCases.kt                 # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── local/
    │   │   ├── entity/
    │   │   │   └── AiEntities.kt             # Room Entity
    │   │   └── dao/
    │   │       └── AiDao.kt                  # Room DAO
    │   ├── remote/
    │   │   ├── api/
    │   │   │   └── AiApi.kt                  # Retrofit API
    │   │   └── dto/
    │   │       └── AiDtos.kt                 # 网络DTO
    │   └── repository/
    │       ├── AiRepositoryImpl.kt           # Repository实现
    │       └── AiProviders.kt                # AI Provider实现
    │
    ├── prompt/                                # Prompt模板
    │   └── PromptTemplates.kt                # Prompt模板管理
    │
    ├── di/                                    # 依赖注入
    │   └── AiModule.kt                       # Hilt Module
    │
    └── navigation/                            # 导航
        └── AiNavigation.kt                   # 导航图
```

## 支持的 AI Provider

| Provider | 模型 | 特点 |
|----------|------|------|
| OpenAI | GPT-4, GPT-3.5 | 最强大，成本较高 |
| DeepSeek | deepseek-chat | 性价比高，中文优化 |
| Claude | claude-3-opus | 安全性高，分析能力强 |
| Gemini | gemini-pro | Google生态，多模态 |

## 功能模块

### 1. 消费习惯分析

- 消费模式识别
- 固定/可变支出分析
- 消费趋势分析
- 周期性消费检测

### 2. 分类分析

- 各分类支出占比
- 分类支出趋势
- 主要消费商户
- 分类对比分析

### 3. 异常消费检测

- 大额消费检测
- 异常时间消费
- 异常频率消费
- 新商户消费
- 分类突增检测

### 4. 月度总结

- 收支概览
- 储蓄率分析
- 每日消费趋势
- 与上月对比
- 综合评分

### 5. 年度总结

- 年度收支概览
- 月度趋势分析
- 年度大额支出
- 年度成就
- 综合评分

### 6. 预算建议

- 总预算建议
- 各分类预算建议
- 预算调整理由
- 节省潜力分析

### 7. 债务风险分析

- 债务收入比
- 各债务风险评估
- 利息支出分析
- 还款能力评估

### 8. 资产健康评分

- 流动性评分
- 分散度评分
- 增长性评分
- 稳定性评分
- 综合健康评分

## 架构设计

### 统一 AI Provider 架构

```
┌─────────────────────────────────────────────┐
│                 AI Provider                  │
│  ┌──────────┐    ┌──────────────┐          │
│  │ OpenAI   │    │   Provider   │          │
│  │ DeepSeek │◄───│   Interface  │          │
│  │ Claude   │    │              │          │
│  │ Gemini   │    └──────┬───────┘          │
│  └──────────┘           │                   │
│                         │                   │
├─────────────────────────┼───────────────────┤
│                 Repository                  │
│  ┌──────────────┐    ┌──────────────┐      │
│  │ AiRepository │◄───│   Model      │      │
│  │  Impl        │    └──────────────┘      │
│  └──────┬───────┘                           │
│         │                                   │
├─────────┼───────────────────────────────────┤
│                 UseCase                     │
│  ┌──────────────┐    ┌──────────────┐      │
│  │  Analyze     │    │  Generate    │      │
│  │  UseCases    │    │  UseCases    │      │
│  └──────────────┘    └──────────────┘      │
└─────────────────────────────────────────────┘
```

### Provider 接口

```kotlin
interface AiProvider {
    suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig? = null
    ): MoeResult<AiResponse>
    
    suspend fun isAvailable(): Boolean
}
```

### Provider 实现

```kotlin
class OpenAiProvider @Inject constructor(
    private val api: OpenAiApi
) : AiProvider {
    override suspend fun chat(
        messages: List<ChatMessage>,
        config: AiConfig?
    ): MoeResult<AiResponse> {
        // OpenAI API 调用
    }
}
```

## Prompt 模板

### 系统提示

```kotlin
const val SYSTEM_PROMPT = """
你是一个专业的个人财务分析AI助手。
你的任务是帮助用户分析消费习惯、提供财务建议、识别异常消费等。
"""
```

### 分析提示

```kotlin
fun spendingHabitPrompt(
    transactions: String,
    period: String
): String {
    return """
请分析以下${period}的消费数据，提供消费习惯分析报告。
消费数据：
$transactions
...
"""
}
```

## 数据流

```
用户输入
    │
    ▼
选择分析类型
    │
    ▼
准备数据
    │
    ▼
构建 Prompt
    │
    ▼
调用 AI Provider
    │
    ▼
解析响应
    │
    ▼
生成分析结果
    │
    ▼
显示结果
```

## 配置管理

### AI 配置

```kotlin
data class AiConfig(
    val provider: AiProvider,
    val apiKey: String,
    val baseUrl: String? = null,
    val model: String? = null,
    val maxTokens: Int = 2000,
    val temperature: Float = 0.7f
)
```

### Provider 配置

| Provider | 默认模型 | Base URL |
|----------|---------|----------|
| OpenAI | gpt-4 | https://api.openai.com/ |
| DeepSeek | deepseek-chat | https://api.deepseek.com/ |
| Claude | claude-3-opus-20240229 | https://api.anthropic.com/ |
| Gemini | gemini-pro | https://generativelanguage.googleapis.com/ |

## 导航

```kotlin
// 路由定义
object AiRoutes {
    const val AI_MAIN = "ai"
    const val AI_ANALYSIS = "ai/analysis"
    const val AI_RESULT = "ai/result"
    const val AI_CHAT = "ai/chat"
    const val AI_HISTORY = "ai/history"
    const val AI_SETTINGS = "ai/settings"
}

// 导航扩展函数
fun NavController.navigateToAi() {
    navigate(AiRoutes.AI_MAIN)
}

fun NavController.navigateToAiAnalysis() {
    navigate(AiRoutes.AI_ANALYSIS)
}

fun NavController.navigateToAiResult() {
    navigate(AiRoutes.AI_RESULT)
}
```

## 测试

### 单元测试

```kotlin
class AiRepositoryTest {
    private lateinit var repository: AiRepository
    private lateinit var openAiProvider: OpenAiProvider
    
    @Before
    fun setup() {
        openAiProvider = mock()
        repository = AiRepositoryImpl(mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock())
    }
    
    @Test
    fun `analyze spending habit success`() = runTest {
        whenever(openAiProvider.chat(any(), any())).thenReturn(
            MoeResult.Success(AiResponse(content = "{}"))
        )
        
        val result = repository.analyze(
            type = AnalysisType.SPENDING_HABIT,
            params = mapOf("transactions" to "test", "period" to "本月")
        )
        
        assertTrue(result is MoeResult.Success)
    }
}
```

## 注意事项

1. **API Key 安全**: API Key 使用 EncryptedSharedPreferences 存储
2. **成本控制**: 记录 Token 使用量，控制成本
3. **错误处理**: 完善的错误处理和用户提示
4. **缓存策略**: 缓存分析结果，避免重复请求
5. **速率限制**: 处理 API 速率限制
6. **隐私保护**: 用户数据不存储在 AI 服务端

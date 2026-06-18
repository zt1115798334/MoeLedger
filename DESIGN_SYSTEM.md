# MoeLedger 可爱风格设计系统

> 版本: 1.0.0  
> 风格: 萌系 · 治愈系 · 卡通风 · 二次元风  
> 设计日期: 2026-06-12

---

## 1. Design Token

### 1.1 颜色令牌

```kotlin
// ==========================================
// 基础颜色令牌 (不透明度变体)
// ==========================================

object MoeTokens {
    // ---- 品牌色 ----
    val BrandPrimary = Color(0xFFFF85A2)        // 粉粉主色
    val BrandSecondary = Color(0xFFFFB7C5)      // 奶油粉
    val BrandTertiary = Color(0xFFFFC4D6)       // 浅粉
    
    // ---- 语义色 ----
    val Success = Color(0xFF8BC7A3)             // 薄荷绿
    val Warning = Color(0xFFFFD48A)             // 奶油黄
    val Error = Color(0xFFFF9B9B)              // 软红
    val Info = Color(0xFF8AC4FF)               // 天空蓝
    
    // ---- 中性色 ----
    val Neutral50 = Color(0xFFFFFBFE)
    val Neutral100 = Color(0xFFF8F4F6)
    val Neutral200 = Color(0xFFF0EBEE)
    val Neutral300 = Color(0xFFE5DFE3)
    val Neutral400 = Color(0xFFD0C8CE)
    val Neutral500 = Color(0xFFB0A6AE)
    val Neutral600 = Color(0xFF8A7E85)
    val Neutral700 = Color(0xFF6A5E65)
    val Neutral800 = Color(0xFF4A3E45)
    val Neutral900 = Color(0xFF2E2430)
    val Neutral950 = Color(0xFF1A1218)
    
    // ---- 装饰色 ----
    val Peach = Color(0xFFFFD4B8)
    val Lavender = Color(0xFFD4B8FF)
    val Mint = Color(0xFFB8FFD4)
    val Lemon = Color(0xFFFFFFB8)
    val BabyBlue = Color(0xFFB8D4FF)
    val Coral = Color(0xFFFFB8B8)
}
```

### 1.2 间距令牌

```kotlin
object MoeSpacing {
    val xs = 4.dp      // 极小
    val sm = 8.dp      // 小
    val md = 12.dp     // 中小
    val lg = 16.dp     // 中
    val xl = 20.dp     // 中大
    val xxl = 24.dp    // 大
    val xxxl = 32.dp   // 特大
    val huge = 48.dp   // 巨大
    val massive = 64.dp // 超大
}
```

### 1.3 圆角令牌

```kotlin
object MoeRadius {
    val none = 0.dp
    val xs = 6.dp       // 按钮、输入框
    val sm = 10.dp      // 卡片、标签
    val md = 16.dp      // 大卡片、底部栏
    val lg = 24.dp      // 弹窗、全屏卡片
    val xl = 32.dp      // 特殊装饰
    val full = 100.dp   // 圆形
}
```

### 1.4 阴影令牌

```kotlin
object MoeShadow {
    // 柔和阴影 (萌系特色)
    val sm = BoxShadow(
        color = Color(0x0D000000),  // 5% 黑色
        blurRadius = 8.dp,
        offsetY = 2.dp
    )
    
    val md = BoxShadow(
        color = Color(0x14000000),  // 8% 黑色
        blurRadius = 16.dp,
        offsetY = 4.dp
    )
    
    val lg = BoxShadow(
        color = Color(0x1A000000),  // 10% 黑色
        blurRadius = 24.dp,
        offsetY = 6.dp
    )
    
    // 品牌色阴影 (更可爱)
    val brandSm = BoxShadow(
        color = BrandPrimary.copy(alpha = 0.15f),
        blurRadius = 8.dp,
        offsetY = 2.dp
    )
    
    val brandMd = BoxShadow(
        color = BrandPrimary.copy(alpha = 0.2f),
        blurRadius = 16.dp,
        offsetY = 4.dp
    )
}
```

### 1.5 动画令牌

```kotlin
object MoeAnimation {
    // 时长
    val instant = 100
    val fast = 200
    val normal = 300
    val slow = 500
    val verySlow = 800
    
    // 缓动曲线 - 弹性 (萌系特色)
    val bouncyIn = spring(
        dampingRatio = 0.6f,
        stiffness = 300f
    )
    
    val bouncyOut = spring(
        dampingRatio = 0.6f,
        stiffness = 200f
    )
    
    val bouncyInOut = spring(
        dampingRatio = 0.7f,
        stiffness = 250f
    )
    
    // 柔和缓动
    val smoothIn = tween<Float>(
        durationMillis = normal,
        easing = FastOutSlowInEasing
    )
    
    val smoothOut = tween<Float>(
        durationMillis = normal,
        easing = FastOutSlowInEasing
    )
    
    // 果冻效果 (Q弹)
    val jelly = spring(
        dampingRatio = 0.4f,
        stiffness = 180f
    )
    
    // 摇晃效果
    val wobble = keyframes<Float> {
        durationMillis = 500
        0f at 0 using LinearEasing
        -15f at 50 using FastOutSlowInEasing
        15f at 100 using FastOutSlowInEasing
        -10f at 150 using FastOutSlowInEasing
        10f at 200 using FastOutSlowInEasing
        -5f at 250 using FastOutSlowInEasing
        5f at 300 using FastOutSlowInEasing
        0f at 350 using FastOutSlowInEasing
    }
}
```

---

## 2. Color Scheme

### 2.1 浅色模式通用色板

```kotlin
// ==========================================
// 浅色模式
// ==========================================

val MoeLightColors = lightColorScheme(
    // 主色
    primary = Color(0xFFFF85A2),           // 粉粉
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE4EB),
    onPrimaryContainer = Color(0xFF5C1A2A),
    
    // 次色
    secondary = Color(0xFFFFB7C5),
    onSecondary = Color(0xFF5C1A2A),
    secondaryContainer = Color(0xFFFFF0F3),
    onSecondaryContainer = Color(0xFF5C1A2A),
    
    // 第三色
    tertiary = Color(0xFF8BC7A3),
    onTertiary = Color(0xFF1A3D2A),
    tertiaryContainer = Color(0xFFE8F5EE),
    onTertiaryContainer = Color(0xFF1A3D2A),
    
    // 错误
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    
    // 背景
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF2E2430),
    
    // 表面
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF2E2430),
    surfaceVariant = Color(0xFFF8F4F6),
    onSurfaceVariant = Color(0xFF6A5E65),
    
    // 轮廓
    outline = Color(0xFFD0C8CE),
    outlineVariant = Color(0xFFF0EBEE),
    
    // 反色表面
    inverseSurface = Color(0xFF4A3E45),
    inverseOnSurface = Color(0xFFF8F4F6),
    inversePrimary = Color(0xFFFFB7C5),
    
    // 阴影
    surfaceTint = Color(0xFFFF85A2),
    
    // 发光
    surfaceDim = Color(0xFFF0EBEE),
    surfaceBright = Color(0xFFFFFBFE),
    
    // 容器色调
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF8FA),
    surfaceContainer = Color(0xFFFFF0F3),
    surfaceContainerHigh = Color(0xFFFFE4EB),
    surfaceContainerHighest = Color(0xFFFFD4DE)
)
```

### 2.2 深色模式通用色板

```kotlin
// ==========================================
// 深色模式
// ==========================================

val MoeDarkColors = darkColorScheme(
    // 主色
    primary = Color(0xFFFFB7C5),
    onPrimary = Color(0xFF5C1A2A),
    primaryContainer = Color(0xFF8A3A52),
    onPrimaryContainer = Color(0xFFFFE4EB),
    
    // 次色
    secondary = Color(0xFFFFD4DE),
    onSecondary = Color(0xFF5C1A2A),
    secondaryContainer = Color(0xFF8A5A6A),
    onSecondaryContainer = Color(0xFFFFF0F3),
    
    // 第三色
    tertiary = Color(0xFFA8DFBF),
    onTertiary = Color(0xFF1A3D2A),
    tertiaryContainer = Color(0xFF3D6A50),
    onTertiaryContainer = Color(0xFFE8F5EE),
    
    // 错误
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    
    // 背景
    background = Color(0xFF1A1218),
    onBackground = Color(0xFFF8F4F6),
    
    // 表面
    surface = Color(0xFF1A1218),
    onSurface = Color(0xFFF8F4F6),
    surfaceVariant = Color(0xFF2E2430),
    onSurfaceVariant = Color(0xFFD0C8CE),
    
    // 轮廓
    outline = Color(0xFF6A5E65),
    outlineVariant = Color(0xFF4A3E45),
    
    // 反色表面
    inverseSurface = Color(0xFFF8F4F6),
    inverseOnSurface = Color(0xFF2E2430),
    inversePrimary = Color(0xFFFF85A2),
    
    // 阴影
    surfaceTint = Color(0xFFFFB7C5),
    
    // 发光
    surfaceDim = Color(0xFF1A1218),
    surfaceBright = Color(0xFF2E2430),
    
    // 容器色调
    surfaceContainerLowest = Color(0xFF120C14),
    surfaceContainerLow = Color(0xFF1A1218),
    surfaceContainer = Color(0xFF221C24),
    surfaceContainerHigh = Color(0xFF2E2430),
    surfaceContainerHighest = Color(0xFF3A303C)
)
```

### 2.3 主题色板

```kotlin
// ==========================================
// 奶油风 (Cream)
// ==========================================

object CreamTheme {
    val primary = Color(0xFFFFF5E6)          // 奶油白
    val primaryContainer = Color(0xFFFFE8C8) // 奶油黄
    val accent = Color(0xFFFFD48A)           // 蜂蜜黄
    val secondary = Color(0xFFF5E6D0)        // 焦糖色
    val text = Color(0xFF6B5340)             // 巧克力棕
    val background = Color(0xFFFFFDF8)       // 暖白
    val surface = Color(0xFFFFF8F0)          // 奶油表面
    val card = Color(0xFFFFF0E0)             // 卡片色
    val decorative = Color(0xFFFFE0C0)       // 装饰色
}

// ==========================================
// 樱花粉 (Sakura)
// ==========================================

object SakuraTheme {
    val primary = Color(0xFFFF85A2)          // 樱花粉
    val primaryContainer = Color(0xFFFFE4EB) // 浅粉
    val accent = Color(0xFFFFB7C5)           // 腮红粉
    val secondary = Color(0xFFFFC4D6)        // 草莓奶
    val text = Color(0xFF5C1A2A)             // 深玫红
    val background = Color(0xFFFFFBFE)       // 纯白
    val surface = Color(0xFFFFF0F3)          // 粉白
    val card = Color(0xFFFFE8ED)             // 卡片色
    val decorative = Color(0xFFFFD4DE)       // 装饰色
}

// ==========================================
// 抹茶绿 (Matcha)
// ==========================================

object MatchaTheme {
    val primary = Color(0xFF8BC7A3)          // 抹茶绿
    val primaryContainer = Color(0xFFE8F5EE) // 薄荷白
    val accent = Color(0xFFA8DFBF)           // 翡翠绿
    val secondary = Color(0xFFB8E0C8)        // 豆沙绿
    val text = Color(0xFF1A3D2A)             // 深绿
    val background = Color(0xFFF8FFFB)       // 冷白
    val surface = Color(0xFFF0F8F3)          // 薄荷表面
    val card = Color(0xFFE8F0EB)             // 卡片色
    val decorative = Color(0xFFD4E8DB)       // 装饰色
}

// ==========================================
// 天空蓝 (Sky)
// ==========================================

object SkyTheme {
    val primary = Color(0xFF8AC4FF)          // 天空蓝
    val primaryContainer = Color(0xFFE0F0FF) // 浅蓝
    val accent = Color(0xFF6BB3FF)           // 海洋蓝
    val secondary = Color(0xFFB8D4FF)        // 婴儿蓝
    val text = Color(0xFF1A3A5C)             // 深蓝
    val background = Color(0xFFF8FBFF)       // 冷白
    val surface = Color(0xFFF0F4FF)          // 蓝白
    val card = Color(0xFFE8EFF8)             // 卡片色
    val decorative = Color(0xFFD4E0F0)       // 装饰色
}

// ==========================================
// 猫咪主题 (Cat)
// ==========================================

object CatTheme {
    val primary = Color(0xFFFFD48A)          // 猫咪黄
    val primaryContainer = Color(0xFFFFF0D4) // 浅黄
    val accent = Color(0xFFFF9B6A)           // 橘猫色
    val secondary = Color(0xFFFFC48A)        // 奶茶色
    val text = Color(0xFF5C4A2A)             // 深棕
    val background = Color(0xFFFFFDF8)       // 暖白
    val surface = Color(0xFFFFF8F0)          // 猫咪表面
    val card = Color(0xFFFFF0E0)             // 卡片色
    val decorative = Color(0xFFFFE8D0)       // 装饰色
    val catEar = Color(0xFFD4A06A)           // 猫耳色
    val catNose = Color(0xFFFFB8B8)          // 猫鼻色
    val catWhisker = Color(0xFFB0A6AE)       // 猫须色
}

// ==========================================
// 兔兔主题 (Bunny)
// ==========================================

object BunnyTheme {
    val primary = Color(0xFFFFB8D4)          // 兔兔粉
    val primaryContainer = Color(0xFFFFE8F0) // 浅粉
    val accent = Color(0xFFFF85A2)           // 耳朵粉
    val secondary = Color(0xFFFFD4E0)        // 奶油粉
    val text = Color(0xFF5C2A3A)             // 深粉
    val background = Color(0xFFFFFBFE)       // 纯白
    val surface = Color(0xFFFFF0F5)          // 兔兔表面
    val card = Color(0xFFFFE8ED)             // 卡片色
    val decorative = Color(0xFFFFD4DE)       // 装饰色
    val bunnyEar = Color(0xFFFFB8D4)         // 兔耳色
    val bunnyTail = Color(0xFFFFF0F5)        // 兔尾色
    val bunnyNose = Color(0xFFFFB8B8)        // 兔鼻色
}
```

---

## 3. Typography

### 3.1 字体栈

```kotlin
// ==========================================
// 字体定义
// ==========================================

object MoeType {
    // 中文字体
    val cnFontFamily = FontFamily(
        Font(R.font.noto_sans_sc_light, FontWeight.Light),
        Font(R.font.noto_sans_sc_regular, FontWeight.Normal),
        Font(R.font.noto_sans_sc_medium, FontWeight.Medium),
        Font(R.font.noto_sans_sc_bold, FontWeight.Bold),
    )
    
    // 英文字体 (圆体更可爱)
    val enFontFamily = FontFamily(
        Font(R.font.quicksand_light, FontWeight.Light),
        Font(R.font.quicksand_regular, FontWeight.Normal),
        Font(R.font.quicksand_medium, FontWeight.Medium),
        Font(R.font.quicksand_semibold, FontWeight.SemiBold),
        Font(R.font.quicksand_bold, FontWeight.Bold),
    )
    
    // 数字字体 (清晰可读)
    val numberFontFamily = FontFamily(
        Font(R.font.dm_sans_regular, FontWeight.Normal),
        Font(R.font.dm_sans_medium, FontWeight.Medium),
        Font(R.font.dm_sans_bold, FontWeight.Bold),
    )
}
```

### 3.2 排版系统

```kotlin
// ==========================================
// Material3 Typography
// ==========================================

val MoeTypography = Typography(
    // ---- 标题 ----
    displayLarge = TextStyle(
        fontFamily = MoeType.enFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp,
        color = Color.Unspecified
    ),
    
    displayMedium = TextStyle(
        fontFamily = MoeType.enFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    
    displaySmall = TextStyle(
        fontFamily = MoeType.enFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    
    headlineLarge = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    
    headlineMedium = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    
    headlineSmall = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    
    // ---- 标题 ----
    titleLarge = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    
    titleMedium = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    
    titleSmall = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    
    // ---- 正文 ----
    bodyLarge = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    
    bodyMedium = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    
    bodySmall = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    
    // ---- 标签 ----
    labelLarge = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    
    labelMedium = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    
    labelSmall = TextStyle(
        fontFamily = MoeType.cnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

// ==========================================
// 金额专用排版
// ==========================================

object MoeAmountType {
    val amountLarge = TextStyle(
        fontFamily = MoeType.numberFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-1).sp
    )
    
    val amountMedium = TextStyle(
        fontFamily = MoeType.numberFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    )
    
    val amountSmall = TextStyle(
        fontFamily = MoeType.numberFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    )
    
    val amountTiny = TextStyle(
        fontFamily = MoeType.numberFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )
}
```

---

## 4. Shape

### 4.1 形状系统

```kotlin
// ==========================================
// Material3 Shape
// ==========================================

val MoeShapes = Shapes(
    // 无形状
    none = RoundedCornerShape(0.dp),
    
    // 超小圆角 - 按钮、标签
    extraSmall = RoundedCornerShape(6.dp),
    
    // 小圆角 - 卡片、输入框
    small = RoundedCornerShape(12.dp),
    
    // 中圆角 - 大卡片、弹窗
    medium = RoundedCornerShape(16.dp),
    
    // 大圆角 - 全屏卡片
    large = RoundedCornerShape(24.dp),
    
    // 超大圆角 - 特殊装饰
    extraLarge = RoundedCornerShape(32.dp)
)

// ==========================================
// 萌系特殊形状
// ==========================================

object MoeSpecialShapes {
    // 胶囊形状 - 按钮
    val capsule = RoundedCornerShape(50.dp)
    
    // 面包形状 - 卡片
    val bread = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    
    // 云朵形状 - 装饰
    val cloud = RoundedCornerShape(24.dp)
    
    // 软糖形状 - 标签
    val gummy = RoundedCornerShape(8.dp)
    
    // 气泡形状 - 提示框
    val bubble = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    
    // 猫爪形状
    val catPaw = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomEnd = 24.dp,
        bottomStart = 24.dp
    )
    
    // 兔耳形状
    val bunnyEar = RoundedCornerShape(
        topStart = 24.dp,
        topEnd = 24.dp,
        bottomStart = 16.dp,
        bottomEnd = 16.dp
    )
}
```

### 4.2 形状应用指南

```kotlin
// ==========================================
// 形状使用规范
// ==========================================

/*
组件类型          推荐圆角        示例
----------------------------------------------
按钮 (小)        6dp            操作按钮、标签按钮
按钮 (大)        50dp (胶囊)    主要操作按钮
卡片 (小)        12dp           列表项、网格项
卡片 (大)        16dp           详情卡片、统计卡片
输入框            12dp           文本输入、搜索框
弹窗              24dp           对话框、底部弹窗
底部栏            24dp           底部导航栏
头像              50dp           用户头像
图标容器          12dp           图标背景
标签              8dp            分类标签、状态标签
*/
```

---

## 5. Icon Style

### 5.1 图标风格

```kotlin
// ==========================================
// 萌系图标风格
// ==========================================

object MoeIconStyle {
    // 圆润线条
    val strokeWidth = 1.5.dp
    
    // 图标尺寸
    val sizeSmall = 16.dp
    val sizeMedium = 24.dp
    val sizeLarge = 32.dp
    val sizeExtraLarge = 48.dp
    
    // 图标颜色
    val iconColor = MaterialTheme.colorScheme.onSurface
    val iconTint = MaterialTheme.colorScheme.primary
    val iconMuted = MaterialTheme.colorScheme.onSurfaceVariant
    
    // 图标类型
    val default = RoundedCornerShape(12.dp)
    val filled = RoundedCornerShape(12.dp)
    val outlined = RoundedCornerShape(12.dp)
}
```

### 5.2 装饰图标

```kotlin
// ==========================================
// 萌系装饰元素
// ==========================================

object MoeDecorations {
    // 星星
    @Composable
    fun Star(
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.primary,
        size: Dp = 24.dp
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            modifier = modifier.size(size),
            tint = color
        )
    }
    
    // 爱心
    @Composable
    fun Heart(
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.error,
        size: Dp = 24.dp
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            modifier = modifier.size(size),
            tint = color
        )
    }
    
    // 闪光
    @Composable
    fun Sparkle(
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.primary,
        size: Dp = 24.dp
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            modifier = modifier.size(size),
            tint = color
        )
    }
    
    // 云朵
    @Composable
    fun Cloud(
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.surfaceVariant,
        size: Dp = 24.dp
    ) {
        Icon(
            imageVector = Icons.Filled.Cloud,
            contentDescription = null,
            modifier = modifier.size(size),
            tint = color
        )
    }
}
```

### 5.3 功能图标

```kotlin
// ==========================================
// 功能图标映射
// ==========================================

object MoeIcons {
    // 支出分类
    val food = Icons.Filled.Restaurant       // 餐饮
    val transport = Icons.Filled.DirectionsCar  // 交通
    val shopping = Icons.Filled.ShoppingBag   // 购物
    val entertainment = Icons.Filled/movie     // 娱乐
    val housing = Icons.Filled.Home           // 住房
    val medical = Icons.Filled.LocalHospital  // 医疗
    val education = Icons.Filled.School       // 教育
    val travel = Icons.Filled.Flight          // 旅行
    val social = Icons.Filled.People          // 社交
    val digital = Icons.Filled.PhoneAndroid   // 数码
    
    // 收入分类
    val salary = Icons.Filled.AccountBalance  // 工资
    val bonus = Icons.Filled.EmojiEvents      // 奖金
    val investment = Icons.Filled.TrendingUp   // 投资
    val freelance = Icons.Filled.Work          // 兼职
    
    // 账户类型
    val cash = Icons.Filled.Payments          // 现金
    val bank = Icons.Filled.AccountBalance    // 银行
    val creditCard = Icons.Filled.CreditCard  // 信用卡
    val alipay = Icons.Filled.AccountBalanceWallet  // 支付宝
    val wechat = Icons.Filled.Chat            // 微信
    
    // 操作
    val add = Icons.Filled.Add                // 添加
    val edit = Icons.Filled.Edit              // 编辑
    val delete = Icons.Filled.Delete          // 删除
    val search = Icons.Filled.Search          // 搜索
    val filter = Icons.Filled.FilterList      // 筛选
    val sort = Icons.Filled.Sort              // 排序
    val share = Icons.Filled.Share            // 分享
    val export = Icons.Filled.FileDownload    // 导出
    val import_ = Icons.Filled.FileUpload     // 导入
    
    // 导航
    val home = Icons.Filled.Home              // 首页
    val stats = Icons.Filled.BarChart         // 统计
    val addTransaction = Icons.Filled.AddCircle  // 记账
    val budget = Icons.Filled.Savings         // 预算
    val profile = Icons.Filled.Person         // 我的
}
```

---

## 6. 动效方案

### 6.1 页面转场

```kotlin
// ==========================================
// 页面转场动画
// ==========================================

object MoeTransitions {
    // ---- 底部弹出 ----
    val slideUp = slideInVertically(
        initialOffsetY = { it / 3 },
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    ) + fadeIn(
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    )
    
    val slideDown = slideOutVertically(
        targetOffsetY = { it / 3 },
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    ) + fadeOut(
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    )
    
    // ---- 缩放弹出 (弹跳) ----
    val scaleIn = scaleIn(
        initialScale = 0.8f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 300f
        )
    ) + fadeIn(
        animationSpec = tween(200)
    )
    
    val scaleOut = scaleOut(
        targetScale = 0.8f,
        animationSpec = tween(200)
    ) + fadeOut(
        animationSpec = tween(200)
    )
    
    // ---- 左右滑动 ----
    val slideFromRight = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    )
    
    val slideToLeft = slideOutHorizontally(
        targetOffsetX = { -it / 3 },
        animationSpec = tween(300, easing = FastOutSlowInEasing)
    )
}
```

### 6.2 交互反馈

```kotlin
// ==========================================
// 交互反馈动画
// ==========================================

object MoeFeedback {
    // ---- 按压缩放 (Q弹) ----
    @Composable
    fun pressAnimation(
        interaction: Interaction
    ): Dp by animateDpAsState(
        targetValue = when (interaction) {
            is PressInteraction.Press -> 0.95f.dp
            is PressInteraction.Release -> 1f.dp
            is PressInteraction.Cancel -> 1f.dp
            else -> 1f.dp
        },
        animationSpec = spring(
            dampingRatio = 0.4f,
            stiffness = 400f
        )
    )
    
    // ---- 点击波纹 (可爱圆点) ----
    @Composable
    fun ripple(
        color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    ): RippleConfiguration = RippleConfiguration(
        color = color,
        rippleAlpha = RippleAlpha(
            pressedAlpha = 0.3f,
            focusedAlpha = 0.2f,
            draggedAlpha = 0.15f,
            hoveredAlpha = 0.1f
        )
    )
    
    // ---- 摇晃效果 (错误提示) ----
    @Composable
    fun shake(
        shakeState: Animatable<Float, AnimationVector1D>
    ) {
        LaunchedEffect(Unit) {
            shakeState.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 500
                    0f at 0 using LinearEasing
                    -15f at 50 using FastOutSlowInEasing
                    15f at 100 using FastOutSlowInEasing
                    -10f at 150 using FastOutSlowInEasing
                    10f at 200 using FastOutSlowInEasing
                    -5f at 250 using FastOutSlowInEasing
                    5f at 300 using FastOutSlowInEasing
                    0f at 350 using FastOutSlowInEasing
                }
            )
        }
    }
    
    // ---- 浮动效果 (呼吸) ----
    @Composable
    fun breathe(): Float {
        val infiniteTransition = rememberInfiniteTransition()
        return infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        ).value
    }
    
    // ---- 弹跳效果 ----
    @Composable
    fun bounce(): Float {
        val infiniteTransition = rememberInfiniteTransition()
        return infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 12f,
            animationSpec = infiniteRepeatable(
                animation = spring(
                    dampingRatio = 0.3f,
                    stiffness = 200f
                ),
                repeatMode = RepeatMode.Reverse
            )
        ).value
    }
    
    // ---- 旋转闪光 ----
    @Composable
    fun sparkleRotation(): Float {
        val infiniteTransition = rememberInfiniteTransition()
        return infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        ).value
    }
}
```

### 6.3 列表动画

```kotlin
// ==========================================
// 列表动画
// ==========================================

object MoeListAnimations {
    // ---- 交错出现 ----
    @Composable
    fun staggeredAppear(
        index: Int,
        visible: Boolean
    ) {
        val offsetY by animateDpAsState(
            targetValue = if (visible) 0.dp else 50.dp,
            animationSpec = spring(
                dampingRatio = 0.6f,
                stiffness = 200f
            ),
            label = "offsetY"
        )
        
        val alpha by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = tween(
                durationMillis = 300,
                delayMillis = index * 50
            ),
            label = "alpha"
        )
        
        Modifier
            .offset(y = offsetY)
            .graphicsLayer { this.alpha = alpha }
    }
    
    // ---- 滑动删除 ----
    @Composable
    fun swipeToDelete(
        onSwipe: () -> Unit
    ) {
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = {
                if (it == SwipeToDismissBoxValue.EndToStart) {
                    onSwipe()
                    true
                } else {
                    false
                }
            }
        )
        
        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                // 删除背景 (红色 + 垃圾桶图标)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.error)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.onError
                    )
                }
            }
        )
    }
}
```

---

## 7. Compose Theme 代码

### 7.1 主题管理器

```kotlin
// ==========================================
// 主题枚举
// ==========================================

enum class MoeThemeStyle(
    val displayName: String,
    val lightColors: ColorScheme,
    val darkColors: ColorScheme,
    val isDark: Boolean = false
) {
    // 默认主题
    SAKURA("樱花粉", SakuraLightColors, SakuraDarkColors),
    CREAM("奶油风", CreamLightColors, CreamDarkColors),
    MATCHA("抹茶绿", MatchaLightColors, MatchaDarkColors),
    SKY("天空蓝", SkyLightColors, SkyDarkColors),
    CAT("猫咪主题", CatLightColors, CatDarkColors),
    BUNNY("兔兔主题", BunnyLightColors, BunnyDarkColors)
}

// ==========================================
// 主题状态管理
// ==========================================

class MoeThemeState {
    var currentTheme by mutableStateOf(MoeThemeStyle.SAKURA)
        private set
    
    var isDarkMode by mutableStateOf(false)
        private set
    
    val currentColorScheme: ColorScheme
        @Composable get() {
            val systemDarkMode = isSystemInDarkTheme()
            val isDark = isDarkMode || systemDarkMode
            return if (isDark) {
                currentTheme.darkColors
            } else {
                currentTheme.lightColors
            }
        }
    
    fun setTheme(theme: MoeThemeStyle) {
        currentTheme = theme
    }
    
    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
    }
    
    fun setDarkMode(dark: Boolean) {
        isDarkMode = dark
    }
}

// ==========================================
// 主题提供者
// ==========================================

val LocalMoeTheme = compositionLocalOf { MoeThemeState() }

@Composable
fun MoeLedgerTheme(
    themeState: MoeThemeState = remember { MoeThemeState() },
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalMoeTheme provides themeState) {
        MaterialTheme(
            colorScheme = themeState.currentColorScheme,
            typography = MoeTypography,
            shapes = MoeShapes,
            content = content
        )
    }
}
```

### 7.2 各主题颜色定义

```kotlin
// ==========================================
// 樱花粉主题
// ==========================================

val SakuraLightColors = lightColorScheme(
    primary = Color(0xFFFF85A2),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE4EB),
    onPrimaryContainer = Color(0xFF5C1A2A),
    secondary = Color(0xFFFFB7C5),
    onSecondary = Color(0xFF5C1A2A),
    secondaryContainer = Color(0xFFFFF0F3),
    onSecondaryContainer = Color(0xFF5C1A2A),
    tertiary = Color(0xFFFFC4D6),
    onTertiary = Color(0xFF5C1A2A),
    tertiaryContainer = Color(0xFFFFE8ED),
    onTertiaryContainer = Color(0xFF5C1A2A),
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF2E2430),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF2E2430),
    surfaceVariant = Color(0xFFFFF0F3),
    onSurfaceVariant = Color(0xFF6A5E65),
    outline = Color(0xFFE5DFE3),
    outlineVariant = Color(0xFFF8F4F6),
    inverseSurface = Color(0xFF4A3E45),
    inverseOnSurface = Color(0xFFF8F4F6),
    inversePrimary = Color(0xFFFFB7C5),
    surfaceTint = Color(0xFFFF85A2),
    surfaceDim = Color(0xFFF0EBEE),
    surfaceBright = Color(0xFFFFFBFE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF8FA),
    surfaceContainer = Color(0xFFFFF0F3),
    surfaceContainerHigh = Color(0xFFFFE4EB),
    surfaceContainerHighest = Color(0xFFFFD4DE)
)

val SakuraDarkColors = darkColorScheme(
    primary = Color(0xFFFFB7C5),
    onPrimary = Color(0xFF5C1A2A),
    primaryContainer = Color(0xFF8A3A52),
    onPrimaryContainer = Color(0xFFFFE4EB),
    secondary = Color(0xFFFFD4DE),
    onSecondary = Color(0xFF5C1A2A),
    secondaryContainer = Color(0xFF8A5A6A),
    onSecondaryContainer = Color(0xFFFFF0F3),
    tertiary = Color(0xFFFFC4D6),
    onTertiary = Color(0xFF5C1A2A),
    tertiaryContainer = Color(0xFF8A5A6A),
    onTertiaryContainer = Color(0xFFFFE8ED),
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    background = Color(0xFF1A1218),
    onBackground = Color(0xFFF8F4F6),
    surface = Color(0xFF1A1218),
    onSurface = Color(0xFFF8F4F6),
    surfaceVariant = Color(0xFF2E2430),
    onSurfaceVariant = Color(0xFFD0C8CE),
    outline = Color(0xFF6A5E65),
    outlineVariant = Color(0xFF4A3E45),
    inverseSurface = Color(0xFFF8F4F6),
    inverseOnSurface = Color(0xFF2E2430),
    inversePrimary = Color(0xFFFF85A2),
    surfaceTint = Color(0xFFFFB7C5),
    surfaceDim = Color(0xFF1A1218),
    surfaceBright = Color(0xFF2E2430),
    surfaceContainerLowest = Color(0xFF120C14),
    surfaceContainerLow = Color(0xFF1A1218),
    surfaceContainer = Color(0xFF221C24),
    surfaceContainerHigh = Color(0xFF2E2430),
    surfaceContainerHighest = Color(0xFF3A303C)
)

// ==========================================
// 奶油风主题
// ==========================================

val CreamLightColors = lightColorScheme(
    primary = Color(0xFFFFD48A),
    onPrimary = Color(0xFF5C4A2A),
    primaryContainer = Color(0xFFFFF0D4),
    onPrimaryContainer = Color(0xFF5C4A2A),
    secondary = Color(0xFFF5E6D0),
    onSecondary = Color(0xFF5C4A2A),
    secondaryContainer = Color(0xFFFFF8F0),
    onSecondaryContainer = Color(0xFF5C4A2A),
    tertiary = Color(0xFFFFE0C0),
    onTertiary = Color(0xFF5C4A2A),
    tertiaryContainer = Color(0xFFFFF5E6),
    onTertiaryContainer = Color(0xFF5C4A2A),
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    background = Color(0xFFFFFDF8),
    onBackground = Color(0xFF4A3E2E),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF4A3E2E),
    surfaceVariant = Color(0xFFFFF8F0),
    onSurfaceVariant = Color(0xFF8A7E6E),
    outline = Color(0xFFE5DFCF),
    outlineVariant = Color(0xFFF8F4F0),
    inverseSurface = Color(0xFF4A3E2E),
    inverseOnSurface = Color(0xFFF8F4F0),
    inversePrimary = Color(0xFFFFD48A),
    surfaceTint = Color(0xFFFFD48A),
    surfaceDim = Color(0xFFF0EBE0),
    surfaceBright = Color(0xFFFFFDF8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFBF5),
    surfaceContainer = Color(0xFFFFF5E6),
    surfaceContainerHigh = Color(0xFFFFF0D4),
    surfaceContainerHighest = Color(0xFFFFE8C8)
)

val CreamDarkColors = darkColorScheme(
    primary = Color(0xFFFFD48A),
    onPrimary = Color(0xFF5C4A2A),
    primaryContainer = Color(0xFF8A7A4A),
    onPrimaryContainer = Color(0xFFFFF0D4),
    secondary = Color(0xFFF5E6D0),
    onSecondary = Color(0xFF5C4A2A),
    secondaryContainer = Color(0xFF6A5A4A),
    onSecondaryContainer = Color(0xFFFFF8F0),
    tertiary = Color(0xFFFFE0C0),
    onTertiary = Color(0xFF5C4A2A),
    tertiaryContainer = Color(0xFF6A5A4A),
    onTertiaryContainer = Color(0xFFFFF5E6),
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    background = Color(0xFF1A1610),
    onBackground = Color(0xFFF8F4F0),
    surface = Color(0xFF1A1610),
    onSurface = Color(0xFFF8F4F0),
    surfaceVariant = Color(0xFF2E2A20),
    onSurfaceVariant = Color(0xFFD0C8B8),
    outline = Color(0xFF6A5E4E),
    outlineVariant = Color(0xFF4A3E2E),
    inverseSurface = Color(0xFFF8F4F0),
    inverseOnSurface = Color(0xFF2E2A20),
    inversePrimary = Color(0xFFFFD48A),
    surfaceTint = Color(0xFFFFD48A),
    surfaceDim = Color(0xFF1A1610),
    surfaceBright = Color(0xFF2E2A20),
    surfaceContainerLowest = Color(0xFF121008),
    surfaceContainerLow = Color(0xFF1A1610),
    surfaceContainer = Color(0xFF222018),
    surfaceContainerHigh = Color(0xFF2E2A20),
    surfaceContainerHighest = Color(0xFF3A3628)
)

// ==========================================
// 抹茶绿主题
// ==========================================

val MatchaLightColors = lightColorScheme(
    primary = Color(0xFF8BC7A3),
    onPrimary = Color(0xFF1A3D2A),
    primaryContainer = Color(0xFFE8F5EE),
    onPrimaryContainer = Color(0xFF1A3D2A),
    secondary = Color(0xFFB8E0C8),
    onSecondary = Color(0xFF1A3D2A),
    secondaryContainer = Color(0xFFF0F8F3),
    onSecondaryContainer = Color(0xFF1A3D2A),
    tertiary = Color(0xFFA8DFBF),
    onTertiary = Color(0xFF1A3D2A),
    tertiaryContainer = Color(0xFFE8F0EB),
    onTertiaryContainer = Color(0xFF1A3D2A),
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    background = Color(0xFFF8FFFB),
    onBackground = Color(0xFF2E3E30),
    surface = Color(0xFFF8FFFB),
    onSurface = Color(0xFF2E3E30),
    surfaceVariant = Color(0xFFF0F8F3),
    onSurfaceVariant = Color(0xFF6A7E6E),
    outline = Color(0xFFD0E0D4),
    outlineVariant = Color(0xFFF0F8F3),
    inverseSurface = Color(0xFF2E3E30),
    inverseOnSurface = Color(0xFFF0F8F3),
    inversePrimary = Color(0xFF8BC7A3),
    surfaceTint = Color(0xFF8BC7A3),
    surfaceDim = Color(0xFFE0F0E4),
    surfaceBright = Color(0xFFF8FFFB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FCF8),
    surfaceContainer = Color(0xFFF0F8F3),
    surfaceContainerHigh = Color(0xFFE8F5EE),
    surfaceContainerHighest = Color(0xFFD4E8DB)
)

val MatchaDarkColors = darkColorScheme(
    primary = Color(0xFFA8DFBF),
    onPrimary = Color(0xFF1A3D2A),
    primaryContainer = Color(0xFF3D6A50),
    onPrimaryContainer = Color(0xFFE8F5EE),
    secondary = Color(0xFFB8E0C8),
    onSecondary = Color(0xFF1A3D2A),
    secondaryContainer = Color(0xFF4A6A5A),
    onSecondaryContainer = Color(0xFFF0F8F3),
    tertiary = Color(0xFFA8DFBF),
    onTertiary = Color(0xFF1A3D2A),
    tertiaryContainer = Color(0xFF4A6A5A),
    onTertiaryContainer = Color(0xFFE8F0EB),
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    background = Color(0xFF101A12),
    onBackground = Color(0xFFF0F8F3),
    surface = Color(0xFF101A12),
    onSurface = Color(0xFFF0F8F3),
    surfaceVariant = Color(0xFF202E22),
    onSurfaceVariant = Color(0xFFD0D8D0),
    outline = Color(0xFF5A6E5E),
    outlineVariant = Color(0xFF3A4E3E),
    inverseSurface = Color(0xFFF0F8F3),
    inverseOnSurface = Color(0xFF202E22),
    inversePrimary = Color(0xFF8BC7A3),
    surfaceTint = Color(0xFFA8DFBF),
    surfaceDim = Color(0xFF101A12),
    surfaceBright = Color(0xFF202E22),
    surfaceContainerLowest = Color(0xFF0A120A),
    surfaceContainerLow = Color(0xFF101A12),
    surfaceContainer = Color(0xFF182218),
    surfaceContainerHigh = Color(0xFF202E22),
    surfaceContainerHighest = Color(0xFF2A3A2C)
)

// ==========================================
// 天空蓝主题
// ==========================================

val SkyLightColors = lightColorScheme(
    primary = Color(0xFF8AC4FF),
    onPrimary = Color(0xFF1A3A5C),
    primaryContainer = Color(0xFFE0F0FF),
    onPrimaryContainer = Color(0xFF1A3A5C),
    secondary = Color(0xFFB8D4FF),
    onSecondary = Color(0xFF1A3A5C),
    secondaryContainer = Color(0xFFF0F4FF),
    onSecondaryContainer = Color(0xFF1A3A5C),
    tertiary = Color(0xFF6BB3FF),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE8F0FF),
    onTertiaryContainer = Color(0xFF1A3A5C),
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    background = Color(0xFFF8FBFF),
    onBackground = Color(0xFF2E3E50),
    surface = Color(0xFFF8FBFF),
    onSurface = Color(0xFF2E3E50),
    surfaceVariant = Color(0xFFF0F4FF),
    onSurfaceVariant = Color(0xFF6A7E90),
    outline = Color(0xFFD0DCE8),
    outlineVariant = Color(0xFFF0F4FF),
    inverseSurface = Color(0xFF2E3E50),
    inverseOnSurface = Color(0xFFF0F4FF),
    inversePrimary = Color(0xFF8AC4FF),
    surfaceTint = Color(0xFF8AC4FF),
    surfaceDim = Color(0xFFE0ECF5),
    surfaceBright = Color(0xFFF8FBFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = Color(0xFFF0F4FF),
    surfaceContainerHigh = Color(0xFFE0F0FF),
    surfaceContainerHighest = Color(0xFFD4E0F0)
)

val SkyDarkColors = darkColorScheme(
    primary = Color(0xFF8AC4FF),
    onPrimary = Color(0xFF1A3A5C),
    primaryContainer = Color(0xFF3A5A80),
    onPrimaryContainer = Color(0xFFE0F0FF),
    secondary = Color(0xFFB8D4FF),
    onSecondary = Color(0xFF1A3A5C),
    secondaryContainer = Color(0xFF4A6A8A),
    onSecondaryContainer = Color(0xFFF0F4FF),
    tertiary = Color(0xFF6BB3FF),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF3A5A80),
    onTertiaryContainer = Color(0xFFE8F0FF),
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    background = Color(0xFF101820),
    onBackground = Color(0xFFF0F4FF),
    surface = Color(0xFF101820),
    onSurface = Color(0xFFF0F4FF),
    surfaceVariant = Color(0xFF202E3A),
    onSurfaceVariant = Color(0xFFD0D8E0),
    outline = Color(0xFF5A6E80),
    outlineVariant = Color(0xFF3A4E60),
    inverseSurface = Color(0xFFF0F4FF),
    inverseOnSurface = Color(0xFF202E3A),
    inversePrimary = Color(0xFF8AC4FF),
    surfaceTint = Color(0xFF8AC4FF),
    surfaceDim = Color(0xFF101820),
    surfaceBright = Color(0xFF202E3A),
    surfaceContainerLowest = Color(0xFF081018),
    surfaceContainerLow = Color(0xFF101820),
    surfaceContainer = Color(0xFF18222A),
    surfaceContainerHigh = Color(0xFF202E3A),
    surfaceContainerHighest = Color(0xFF2A3A48)
)

// ==========================================
// 猫咪主题
// ==========================================

val CatLightColors = lightColorScheme(
    primary = Color(0xFFFFD48A),
    onPrimary = Color(0xFF5C4A2A),
    primaryContainer = Color(0xFFFFF0D4),
    onPrimaryContainer = Color(0xFF5C4A2A),
    secondary = Color(0xFFFF9B6A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE8D0),
    onSecondaryContainer = Color(0xFF5C3A2A),
    tertiary = Color(0xFFFFC48A),
    onTertiary = Color(0xFF5C4A2A),
    tertiaryContainer = Color(0xFFFFF5E6),
    onTertiaryContainer = Color(0xFF5C4A2A),
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    background = Color(0xFFFFFDF8),
    onBackground = Color(0xFF4A3E2E),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF4A3E2E),
    surfaceVariant = Color(0xFFFFF5E6),
    onSurfaceVariant = Color(0xFF8A7E6E),
    outline = Color(0xFFE5DFCF),
    outlineVariant = Color(0xFFF8F4F0),
    inverseSurface = Color(0xFF4A3E2E),
    inverseOnSurface = Color(0xFFF8F4F0),
    inversePrimary = Color(0xFFFFD48A),
    surfaceTint = Color(0xFFFFD48A),
    surfaceDim = Color(0xFFF0EBE0),
    surfaceBright = Color(0xFFFFFDF8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFBF5),
    surfaceContainer = Color(0xFFFFF5E6),
    surfaceContainerHigh = Color(0xFFFFF0D4),
    surfaceContainerHighest = Color(0xFFFFE8C8)
)

val CatDarkColors = darkColorScheme(
    primary = Color(0xFFFFD48A),
    onPrimary = Color(0xFF5C4A2A),
    primaryContainer = Color(0xFF8A7A4A),
    onPrimaryContainer = Color(0xFFFFF0D4),
    secondary = Color(0xFFFF9B6A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF8A5A3A),
    onSecondaryContainer = Color(0xFFFFE8D0),
    tertiary = Color(0xFFFFC48A),
    onTertiary = Color(0xFF5C4A2A),
    tertiaryContainer = Color(0xFF6A5A4A),
    onTertiaryContainer = Color(0xFFFFF5E6),
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    background = Color(0xFF1A1610),
    onBackground = Color(0xFFF8F4F0),
    surface = Color(0xFF1A1610),
    onSurface = Color(0xFFF8F4F0),
    surfaceVariant = Color(0xFF2E2A20),
    onSurfaceVariant = Color(0xFFD0C8B8),
    outline = Color(0xFF6A5E4E),
    outlineVariant = Color(0xFF4A3E2E),
    inverseSurface = Color(0xFFF8F4F0),
    inverseOnSurface = Color(0xFF2E2A20),
    inversePrimary = Color(0xFFFFD48A),
    surfaceTint = Color(0xFFFFD48A),
    surfaceDim = Color(0xFF1A1610),
    surfaceBright = Color(0xFF2E2A20),
    surfaceContainerLowest = Color(0xFF121008),
    surfaceContainerLow = Color(0xFF1A1610),
    surfaceContainer = Color(0xFF222018),
    surfaceContainerHigh = Color(0xFF2E2A20),
    surfaceContainerHighest = Color(0xFF3A3628)
)

// ==========================================
// 兔兔主题
// ==========================================

val BunnyLightColors = lightColorScheme(
    primary = Color(0xFFFFB8D4),
    onPrimary = Color(0xFF5C2A3A),
    primaryContainer = Color(0xFFFFE8F0),
    onPrimaryContainer = Color(0xFF5C2A3A),
    secondary = Color(0xFFFF85A2),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE4EB),
    onSecondaryContainer = Color(0xFF5C1A2A),
    tertiary = Color(0xFFFFD4E0),
    onTertiary = Color(0xFF5C2A3A),
    tertiaryContainer = Color(0xFFFFF0F5),
    onTertiaryContainer = Color(0xFF5C2A3A),
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A),
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF4A2E3A),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF4A2E3A),
    surfaceVariant = Color(0xFFFFF0F5),
    onSurfaceVariant = Color(0xFF8A6E7E),
    outline = Color(0xFFE5D0DA),
    outlineVariant = Color(0xFFF8F0F5),
    inverseSurface = Color(0xFF4A2E3A),
    inverseOnSurface = Color(0xFFF8F0F5),
    inversePrimary = Color(0xFFFFB8D4),
    surfaceTint = Color(0xFFFFB8D4),
    surfaceDim = Color(0xFFF0E5EA),
    surfaceBright = Color(0xFFFFFBFE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF8FA),
    surfaceContainer = Color(0xFFFFF0F5),
    surfaceContainerHigh = Color(0xFFFFE8F0),
    surfaceContainerHighest = Color(0xFFFFD4DE)
)

val BunnyDarkColors = darkColorScheme(
    primary = Color(0xFFFFB8D4),
    onPrimary = Color(0xFF5C2A3A),
    primaryContainer = Color(0xFF8A4A60),
    onPrimaryContainer = Color(0xFFFFE8F0),
    secondary = Color(0xFFFF85A2),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF8A3A52),
    onSecondaryContainer = Color(0xFFFFE4EB),
    tertiary = Color(0xFFFFD4E0),
    onTertiary = Color(0xFF5C2A3A),
    tertiaryContainer = Color(0xFF6A4A5A),
    onTertiaryContainer = Color(0xFFFFF0F5),
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8),
    background = Color(0xFF1A1218),
    onBackground = Color(0xFFF8F0F5),
    surface = Color(0xFF1A1218),
    onSurface = Color(0xFFF8F0F5),
    surfaceVariant = Color(0xFF2E242A),
    onSurfaceVariant = Color(0xFFD0C0C8),
    outline = Color(0xFF6A5A62),
    outlineVariant = Color(0xFF4A3A42),
    inverseSurface = Color(0xFFF8F0F5),
    inverseOnSurface = Color(0xFF2E242A),
    inversePrimary = Color(0xFFFFB8D4),
    surfaceTint = Color(0xFFFFB8D4),
    surfaceDim = Color(0xFF1A1218),
    surfaceBright = Color(0xFF2E242A),
    surfaceContainerLowest = Color(0xFF120A10),
    surfaceContainerLow = Color(0xFF1A1218),
    surfaceContainer = Color(0xFF221A20),
    surfaceContainerHigh = Color(0xFF2E242A),
    surfaceContainerHighest = Color(0xFF3A303C)
)
```

### 7.3 扩展函数

```kotlin
// ==========================================
// Compose 扩展
// ==========================================

// 便捷访问当前主题
@Composable
fun currentMoeTheme(): MoeThemeState = LocalMoeTheme.current

// 获取当前颜色方案的便捷扩展
@Composable
fun MoeColorScheme.cardBackground(): Color = surfaceContainer

@Composable
fun MoeColorScheme.subtleBackground(): Color = surfaceVariant

@Composable
fun MoeColorScheme.highlightBackground(): Color = primaryContainer

// 渐变背景
@Composable
fun MoeGradient.brush(): Brush = Brush.verticalGradient(
    colors = listOf(start, end)
)

// 装饰性渐变
@Composable
fun cuteGradient(
    color1: Color,
    color2: Color,
    angle: Float = 135f
): Brush = Brush.linearGradient(
    colors = listOf(color1, color2),
    start = Offset(0f, 0f),
    end = Offset(
        x = cos(Math.toRadians(angle.toDouble())).toFloat(),
        y = sin(Math.toRadians(angle.toDouble())).toFloat()
    )
)
```

---

## 8. 组件示例

### 8.1 可爱卡片

```kotlin
@Composable
fun MoeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    elevation: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation
        ),
        content = content
    )
}
```

### 8.2 可爱按钮

```kotlin
@Composable
fun MoeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        content = content
    )
}
```

### 8.3 可爱输入框

```kotlin
@Composable
fun MoeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isError = isError,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}
```

### 8.4 可爱标签

```kotlin
@Composable
fun MoeChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    icon: @Composable (() -> Unit)? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = { Text(label) },
        leadingIcon = icon,
        shape = RoundedCornerShape(8.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}
```

---

## 9. 设计规范总结

### 9.1 颜色使用规范

| 场景 | 浅色模式 | 深色模式 |
|------|---------|---------|
| 背景 | `background` | `background` |
| 卡片 | `surfaceContainer` | `surfaceContainer` |
| 主要文字 | `onBackground` | `onBackground` |
| 次要文字 | `onSurfaceVariant` | `onSurfaceVariant` |
| 主要操作 | `primary` | `primary` |
| 次要操作 | `secondaryContainer` | `secondaryContainer` |
| 错误状态 | `error` | `error` |
| 成功状态 | `tertiary` | `tertiary` |
| 分割线 | `outlineVariant` | `outlineVariant` |

### 9.2 圆角使用规范

| 组件 | 推荐圆角 |
|------|---------|
| 按钮 (小) | 6dp |
| 按钮 (大) | 50dp |
| 卡片 | 12dp |
| 大卡片 | 16dp |
| 输入框 | 12dp |
| 弹窗 | 24dp |
| 底部栏 | 24dp |
| 头像 | 50dp |
| 标签 | 8dp |

### 9.3 间距使用规范

| 场景 | 推荐间距 |
|------|---------|
| 元素内边距 | 8-12dp |
| 卡片内边距 | 16dp |
| 卡片间距 | 12-16dp |
| 列表项间距 | 8dp |
| 页面边距 | 16dp |
| 标题与内容 | 8-12dp |

### 9.4 动效使用规范

| 场景 | 推荐动画 |
|------|---------|
| 页面转场 | 300ms 滑动 |
| 按压缩放 | 200ms Q弹 |
| 列表出现 | 50ms 间隔交错 |
| 错误提示 | 500ms 摇晃 |
| 加载状态 | 2000ms 呼吸 |
| 弹窗出现 | 300ms 缩放 |

---

> **设计系统完成** — MoeLedger 可爱风格设计系统 v1.0.0

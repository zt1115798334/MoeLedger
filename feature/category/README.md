# Category Module - 高级分类管理系统

## 目录结构

```
feature/category/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/category/
    ├── presentation/                          # 表现层
    │   ├── CategoryUiState.kt                # UI状态定义
    │   ├── CategoryViewModel.kt              # ViewModel
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   ├── CategoryModels.kt             # 领域模型
    │   │   └── IconDatabase.kt               # 图标数据库 (300+)
    │   ├── repository/
    │   │   └── CategoryRepository.kt         # Repository接口
    │   └── usecase/
    │       └── CategoryUseCases.kt           # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── local/
    │   │   ├── entity/
    │   │   │   └── CategoryEntities.kt       # Room Entity
    │   │   └── dao/
    │   │       └── CategoryDao.kt            # Room DAO
    │   └── repository/
    │       └── CategoryRepositoryImpl.kt     # Repository实现
    │
    ├── di/                                    # 依赖注入
    │   └── CategoryModule.kt                 # Hilt Module
    │
    └── navigation/                            # 导航
        └── CategoryNavigation.kt             # 导航图
```

## 默认分类

### 支出分类

| 图标 | 名称 | 说明 |
|------|------|------|
| 🍜 | 餐饮 | 餐饮消费 |
| 🚗 | 交通 | 交通出行 |
| 🛒 | 购物 | 购物消费 |
| 🏠 | 住房 | 住房相关 |
| 🎮 | 娱乐 | 娱乐消费 |
| 📚 | 学习 | 学习教育 |
| 🏥 | 医疗 | 医疗健康 |
| 🐾 | 宠物 | 宠物相关 |
| ✈️ | 旅行 | 旅行消费 |

### 收入分类

| 图标 | 名称 | 说明 |
|------|------|------|
| 💰 | 工资 | 工资收入 |
| 🏆 | 奖金 | 奖金收入 |
| 📈 | 投资 | 投资收益 |

## 图标系统

### 图标统计

| 分类 | 数量 | 示例 |
|------|------|------|
| 餐饮 | 30+ | 🍜🚗🛒🏠🎮📚🏥🐾✈️ |
| 交通 | 25+ | 🚗🚌🚕🚄✈️ |
| 购物 | 25+ | 🛍️🛒🎁📦 |
| 住房 | 20+ | 🏠🏢🏦🏨 |
| 娱乐 | 25+ | 🎬🎤🎮🎯 |
| 教育 | 20+ | 📚📖✏️🎓 |
| 医疗 | 20+ | 🏥💊💉🩺 |
| 宠物 | 15+ | 🐕🐈🐠🐰 |
| 旅行 | 25+ | ✈️🗺️🧭🧳 |
| 收入 | 20+ | 💰💵📈🏆 |
| 投资 | 15+ | 📊📈📉💎 |
| 账单 | 15+ | 🧾📝📋 |
| 金钱 | 15+ | 💰💵💳 |
| 数码 | 15+ | 📱💻🖥️🎧 |
| 生活 | 20+ | 🏠🚿🧺 |
| 社交 | 15+ | 👤👥🎉 |
| 健康 | 15+ | ❤️💪🧠 |
| 其他 | 20+ | ⭐✨🌈☀️ |

**总计: 300+ 图标**

### 图标类型

| 类型 | 说明 | 示例 |
|------|------|------|
| MATERIAL | Material Design 图标 | restaurant, flight |
| EMOJI | Emoji 表情 | 🍜, 🚗, 🛒 |
| CUSTOM | 自定义图标 | 用户上传 |

### 图标分类

```kotlin
enum class IconCategory {
    FOOD,           // 餐饮
    TRANSPORT,      // 交通
    SHOPPING,       // 购物
    HOUSING,        // 住房
    ENTERTAINMENT,  // 娱乐
    EDUCATION,      // 教育
    MEDICAL,        // 医疗
    PET,            // 宠物
    TRAVEL,         // 旅行
    INCOME,         // 收入
    INVESTMENT,     // 投资
    BILL,           // 账单
    MONEY,          // 金钱
    DIGITAL,        // 数码
    LIFESTYLE,      // 生活
    SOCIAL,         // 社交
    HEALTH,         // 健康
    OTHER           // 其他
}
```

## 功能模块

### 1. 用户新增分类

- 自定义分类名称
- 选择分类类型
- 选择图标
- 选择颜色
- 设置父分类

### 2. 用户删除分类

- 软删除支持
- 确认对话框
- 批量删除

### 3. 分类排序

- 拖拽排序
- 长按排序
- 自动保存

### 4. 分类图标更换

- 300+ 图标选择
- 图标分类筛选
- 图标搜索
- 图标收藏

### 5. 分类颜色更换

- 预设颜色
- 自定义颜色
- 颜色预览

### 6. 图标搜索

- 关键词搜索
- 标签搜索
- 分类筛选

### 7. 图标收藏

- 收藏图标
- 取消收藏
- 收藏列表

### 8. 最近使用

- 使用记录
- 最近使用列表
- 使用频率统计

### 9. 热门分类推荐

- 热门分类
- 推荐分类
- 使用统计

## 架构设计

### 数据流

```
用户操作
    │
    ▼
ViewModel
    │
    ├── getAllCategories
    ├── createCategory
    ├── updateCategory
    ├── deleteCategory
    ├── updateCategoryIcon
    ├── updateCategoryColor
    ├── searchIcons
    ├── getFavoriteIcons
    └── getPopularCategories
    │
    ▼
Repository
    │
    ├── CategoryDao
    ├── IconFavoriteDao
    ├── IconUsageRecordDao
    └── PopularCategoryDao
    │
    ▼
Room Database
```

## 预览

```kotlin
@Preview(showBackground = true)
@Composable
private fun CategoryItemPreview() {
    MoeLedgerTheme {
        CategoryItem(
            category = Category(
                id = "1",
                name = "餐饮",
                type = CategoryType.EXPENSE,
                iconId = "food_emoji_noodles",
                iconName = "🍜",
                iconType = IconType.EMOJI,
                color = "#FF6B6B"
            ),
            onClick = {},
            onLongClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IconPickerPreview() {
    MoeLedgerTheme {
        IconPicker(
            icons = IconDatabase.foodIcons.take(10),
            selectedIcon = null,
            onIconClick = {},
            onFavoriteClick = {}
        )
    }
}
```

## 注意事项

1. **默认分类**: 首次启动自动创建默认分类
2. **分类删除**: 删除分类前检查是否有关联交易
3. **图标缓存**: 图标数据内存缓存，避免重复加载
4. **排序保存**: 拖拽排序后自动保存
5. **颜色预览**: 颜色选择实时预览

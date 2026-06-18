package com.moeteam.moeledger.category.domain.model

// ==========================================
// 图标数据库 - 300+ 图标
// ==========================================

object IconDatabase {

    // ==========================================
    // 餐饮类图标 (30+)
    // ==========================================
    
    val foodIcons = listOf(
        Icon("food_restaurant", "restaurant", "餐厅", IconType.MATERIAL, "restaurant", IconCategory.FOOD, listOf("餐饮", "美食")),
        Icon("food_local_dining", "local_dining", "用餐", IconType.MATERIAL, "local_dining", IconCategory.FOOD, listOf("餐饮", "用餐")),
        Icon("food_coffee", "coffee", "咖啡", IconType.MATERIAL, "coffee", IconCategory.FOOD, listOf("餐饮", "咖啡")),
        Icon("food_cake", "cake", "蛋糕", IconType.MATERIAL, "cake", IconCategory.FOOD, listOf("餐饮", "蛋糕")),
        Icon("food_icecream", "icecream", "冰淇淋", IconType.MATERIAL, "icecream", IconCategory.FOOD, listOf("餐饮", "甜品")),
        Icon("food_lunch_dining", "lunch_dining", "午餐", IconType.MATERIAL, "lunch_dining", IconCategory.FOOD, listOf("餐饮", "午餐")),
        Icon("food_local_pizza", "local_pizza", "披萨", IconType.MATERIAL, "local_pizza", IconCategory.FOOD, listOf("餐饮", "披萨")),
        Icon("food_local_bar", "local_bar", "酒吧", IconType.MATERIAL, "local_bar", IconCategory.FOOD, listOf("餐饮", "酒吧")),
        Icon("food_liquor", "liquor", "酒水", IconType.MATERIAL, "liquor", IconCategory.FOOD, listOf("餐饮", "酒水")),
        Icon("food_local_cafe", "local_cafe", "咖啡厅", IconType.MATERIAL, "local_cafe", IconCategory.FOOD, listOf("餐饮", "咖啡厅")),
        Icon("food_fastfood", "fastfood", "快餐", IconType.MATERIAL, "fastfood", IconCategory.FOOD, listOf("餐饮", "快餐")),
        Icon("food_emoji_burger", "🍔", "汉堡", IconType.EMOJI, "🍔", IconCategory.FOOD, listOf("餐饮", "汉堡")),
        Icon("food_emoji_pizza", "🍕", "披萨", IconType.EMOJI, "🍕", IconCategory.FOOD, listOf("餐饮", "披萨")),
        Icon("food_emoji_coffee", "☕", "咖啡", IconType.EMOJI, "☕", IconCategory.FOOD, listOf("餐饮", "咖啡")),
        Icon("food_emoji_cake", "🍰", "蛋糕", IconType.EMOJI, "🍰", IconCategory.FOOD, listOf("餐饮", "蛋糕")),
        Icon("food_emoji_icecream", "🍦", "冰淇淋", IconType.EMOJI, "🍦", IconCategory.FOOD, listOf("餐饮", "甜品")),
        Icon("food_emoji_noodles", "🍜", "面条", IconType.EMOJI, "🍜", IconCategory.FOOD, listOf("餐饮", "面食")),
        Icon("food_emoji_rice", "🍚", "米饭", IconType.EMOJI, "🍚", IconCategory.FOOD, listOf("餐饮", "米饭")),
        Icon("food_emoji_meat", "🥩", "肉", IconType.EMOJI, "🥩", IconCategory.FOOD, listOf("餐饮", "肉类")),
        Icon("food_emoji_fish", "🐟", "鱼", IconType.EMOJI, "🐟", IconCategory.FOOD, listOf("餐饮", "海鲜")),
        Icon("food_emoji_vegetable", "🥬", "蔬菜", IconType.EMOJI, "🥬", IconCategory.FOOD, listOf("餐饮", "蔬菜")),
        Icon("food_emoji_fruit", "🍎", "水果", IconType.EMOJI, "🍎", IconCategory.FOOD, listOf("餐饮", "水果")),
        Icon("food_emoji_bread", "🍞", "面包", IconType.EMOJI, "🍞", IconCategory.FOOD, listOf("餐饮", "面包")),
        Icon("food_emoji_tea", "🍵", "茶", IconType.EMOJI, "🍵", IconCategory.FOOD, listOf("餐饮", "茶饮")),
        Icon("food_emoji_juice", "🧃", "果汁", IconType.EMOJI, "🧃", IconCategory.FOOD, listOf("餐饮", "饮品")),
        Icon("food_emoji_beer", "🍺", "啤酒", IconType.EMOJI, "🍺", IconCategory.FOOD, listOf("餐饮", "酒水")),
        Icon("food_emoji_wine", "🍷", "红酒", IconType.EMOJI, "🍷", IconCategory.FOOD, listOf("餐饮", "酒水")),
        Icon("food_emoji_cocktail", "🍸", "鸡尾酒", IconType.EMOJI, "🍸", IconCategory.FOOD, listOf("餐饮", "酒水")),
        Icon("food_emoji_tea2", "🫖", "茶壶", IconType.EMOJI, "🫖", IconCategory.FOOD, listOf("餐饮", "茶具")),
        Icon("food_emoji_bento", "🍱", "便当", IconType.EMOJI, "🍱", IconCategory.FOOD, listOf("餐饮", "便当")),
        Icon("food_emoji_sushi", "🍣", "寿司", IconType.EMOJI, "🍣", IconCategory.FOOD, listOf("餐饮", "日料"))
    )

    // ==========================================
    // 交通类图标 (25+)
    // ==========================================
    
    val transportIcons = listOf(
        Icon("transport_car", "directions_car", "汽车", IconType.MATERIAL, "directions_car", IconCategory.TRANSPORT, listOf("交通", "汽车")),
        Icon("transport_flight", "flight", "飞机", IconType.MATERIAL, "flight", IconCategory.TRANSPORT, listOf("交通", "飞机")),
        Icon("transport_train", "train", "火车", IconType.MATERIAL, "train", IconCategory.TRANSPORT, listOf("交通", "火车")),
        Icon("transport_bus", "directions_bus", "公交", IconType.MATERIAL, "directions_bus", IconCategory.TRANSPORT, listOf("交通", "公交")),
        Icon("transport_subway", "subway", "地铁", IconType.MATERIAL, "subway", IconCategory.TRANSPORT, listOf("交通", "地铁")),
        Icon("transport_bike", "directions_bike", "自行车", IconType.MATERIAL, "directions_bike", IconCategory.TRANSPORT, listOf("交通", "骑行")),
        Icon("transport_local_shipping", "local_shipping", "物流", IconType.MATERIAL, "local_shipping", IconCategory.TRANSPORT, listOf("交通", "物流")),
        Icon("transport_local_taxi", "local_taxi", "出租车", IconType.MATERIAL, "local_taxi", IconCategory.TRANSPORT, listOf("交通", "出租车")),
        Icon("transport_pedal_bike", "pedal_bike", "共享单车", IconType.MATERIAL, "pedal_bike", IconCategory.TRANSPORT, listOf("交通", "骑行")),
        Icon("transport_two_wheeler", "two_wheeler", "摩托车", IconType.MATERIAL, "two_wheeler", IconCategory.TRANSPORT, listOf("交通", "摩托")),
        Icon("transport_emoji_car", "🚗", "汽车", IconType.EMOJI, "🚗", IconCategory.TRANSPORT, listOf("交通", "汽车")),
        Icon("transport_emoji_bus", "🚌", "公交", IconType.EMOJI, "🚌", IconCategory.TRANSPORT, listOf("交通", "公交")),
        Icon("transport_emoji_taxi", "🚕", "出租车", IconType.EMOJI, "🚕", IconCategory.TRANSPORT, listOf("交通", "出租车")),
        Icon("transport_emoji_train", "🚄", "高铁", IconType.EMOJI, "🚄", IconCategory.TRANSPORT, listOf("交通", "高铁")),
        Icon("transport_emoji_plane", "✈️", "飞机", IconType.EMOJI, "✈️", IconCategory.TRANSPORT, listOf("交通", "飞机")),
        Icon("transport_emoji_ship", "🚢", "轮船", IconType.EMOJI, "🚢", IconCategory.TRANSPORT, listOf("交通", "轮船")),
        Icon("transport_emoji_bike", "🚲", "自行车", IconType.EMOJI, "🚲", IconCategory.TRANSPORT, listOf("交通", "骑行")),
        Icon("transport_emoji_metro", "🚇", "地铁", IconType.EMOJI, "🚇", IconCategory.TRANSPORT, listOf("交通", "地铁")),
        Icon("transport_emoji_rocket", "🚀", "火箭", IconType.EMOJI, "🚀", IconCategory.TRANSPORT, listOf("交通", "火箭")),
        Icon("transport_emoji_bus2", "🚍", "巴士", IconType.EMOJI, "🚍", IconCategory.TRANSPORT, listOf("交通", "巴士")),
        Icon("transport_emoji_tram", "🚃", "电车", IconType.EMOJI, "🚃", IconCategory.TRANSPORT, listOf("交通", "电车")),
        Icon("transport_emoji_helicopter", "🚁", "直升机", IconType.EMOJI, "🚁", IconCategory.TRANSPORT, listOf("交通", "直升机")),
        Icon("transport_emoji_scooter", "🛴", "滑板车", IconType.EMOJI, "🛴", IconCategory.TRANSPORT, listOf("交通", "滑板车")),
        Icon("transport_emoji_motorcycle", "🏍️", "摩托车", IconType.EMOJI, "🏍️", IconCategory.TRANSPORT, listOf("交通", "摩托")),
        Icon("transport_emoji_bus3", "🚎", "公交车", IconType.EMOJI, "🚎", IconCategory.TRANSPORT, listOf("交通", "公交"))
    )

    // ==========================================
    // 购物类图标 (25+)
    // ==========================================
    
    val shoppingIcons = listOf(
        Icon("shopping_bag", "shopping_bag", "购物袋", IconType.MATERIAL, "shopping_bag", IconCategory.SHOPPING, listOf("购物", "购物袋")),
        Icon("shopping_cart", "shopping_cart", "购物车", IconType.MATERIAL, "shopping_cart", IconCategory.SHOPPING, listOf("购物", "购物车")),
        Icon("shopping_store", "store", "商店", IconType.MATERIAL, "store", IconCategory.SHOPPING, listOf("购物", "商店")),
        Icon("shopping_local_mall", "local_mall", "商场", IconType.MATERIAL, "local_mall", IconCategory.SHOPPING, listOf("购物", "商场")),
        Icon("shopping_local_offer", "local_offer", "优惠", IconType.MATERIAL, "local_offer", IconCategory.SHOPPING, listOf("购物", "优惠")),
        Icon("shopping_checkout", "shopping_checkout", "结账", IconType.MATERIAL, "shopping_checkout", IconCategory.SHOPPING, listOf("购物", "结账")),
        Icon("shopping_emoji_bag", "🛍️", "购物袋", IconType.EMOJI, "🛍️", IconCategory.SHOPPING, listOf("购物", "购物袋")),
        Icon("shopping_emoji_cart", "🛒", "购物车", IconType.EMOJI, "🛒", IconCategory.SHOPPING, listOf("购物", "购物车")),
        Icon("shopping_emoji_gift", "🎁", "礼物", IconType.EMOJI, "🎁", IconCategory.SHOPPING, listOf("购物", "礼物")),
        Icon("shopping_emoji_box", "📦", "包裹", IconType.EMOJI, "📦", IconCategory.SHOPPING, listOf("购物", "包裹")),
        Icon("shopping_emoji_shopping", "🛍️", "购物", IconType.EMOJI, "🛍️", IconCategory.SHOPPING, listOf("购物", "购物")),
        Icon("shopping_emoji_tag", "🏷️", "标签", IconType.EMOJI, "🏷️", IconCategory.SHOPPING, listOf("购物", "标签")),
        Icon("shopping_emoji_receipt", "🧾", "收据", IconType.EMOJI, "🧾", IconCategory.SHOPPING, listOf("购物", "收据")),
        Icon("shopping_emoji_dollar", "💲", "美元", IconType.EMOJI, "💲", IconCategory.SHOPPING, listOf("购物", "金钱")),
        Icon("shopping_emoji_gem", "💎", "宝石", IconType.EMOJI, "💎", IconCategory.SHOPPING, listOf("购物", "奢侈品")),
        Icon("shopping_emoji_tshirt", "👕", "衣服", IconType.EMOJI, "👕", IconCategory.SHOPPING, listOf("购物", "服装")),
        Icon("shopping_emoji_shoes", "👟", "鞋子", IconType.EMOJI, "👟", IconCategory.SHOPPING, listOf("购物", "鞋类")),
        Icon("shopping_emoji_watch", "⌚", "手表", IconType.EMOJI, "⌚", IconCategory.SHOPPING, listOf("购物", "手表")),
        Icon("shopping_emoji_phone", "📱", "手机", IconType.EMOJI, "📱", IconCategory.SHOPPING, listOf("购物", "数码")),
        Icon("shopping_emoji_laptop", "💻", "笔记本", IconType.EMOJI, "💻", IconCategory.SHOPPING, listOf("购物", "数码")),
        Icon("shopping_emoji_headphone", "🎧", "耳机", IconType.EMOJI, "🎧", IconCategory.SHOPPING, listOf("购物", "数码")),
        Icon("shopping_emoji_camera", "📷", "相机", IconType.EMOJI, "📷", IconCategory.SHOPPING, listOf("购物", "数码")),
        Icon("shopping_emoji_sunglasses", "🕶️", "太阳镜", IconType.EMOJI, "🕶️", IconCategory.SHOPPING, listOf("购物", "配饰")),
        Icon("shopping_emoji_ring", "💍", "戒指", IconType.EMOJI, "💍", IconCategory.SHOPPING, listOf("购物", "珠宝")),
        Icon("shopping_emoji_necklace", "📿", "项链", IconType.EMOJI, "📿", IconCategory.SHOPPING, listOf("购物", "珠宝"))
    )

    // ==========================================
    // 住房类图标 (20+)
    // ==========================================
    
    val housingIcons = listOf(
        Icon("housing_home", "home", "家", IconType.MATERIAL, "home", IconCategory.HOUSING, listOf("住房", "家")),
        Icon("housing_apartment", "apartment", "公寓", IconType.MATERIAL, "apartment", IconCategory.HOUSING, listOf("住房", "公寓")),
        Icon("housing_hotel", "hotel", "酒店", IconType.MATERIAL, "hotel", IconCategory.HOUSING, listOf("住房", "酒店")),
        Icon("housing_domain", "domain", "房产", IconType.MATERIAL, "domain", IconCategory.HOUSING, listOf("住房", "房产")),
        Icon("housing_location_city", "location_city", "城市", IconType.MATERIAL, "location_city", IconCategory.HOUSING, listOf("住房", "城市")),
        Icon("housing_cottage", "cottage", "别墅", IconType.MATERIAL, "cottage", IconCategory.HOUSING, listOf("住房", "别墅")),
        Icon("housing_emoji_house", "🏠", "房子", IconType.EMOJI, "🏠", IconCategory.HOUSING, listOf("住房", "房子")),
        Icon("housing_emoji_building", "🏢", "办公楼", IconType.EMOJI, "🏢", IconCategory.HOUSING, listOf("住房", "办公")),
        Icon("housing_emoji_hospital", "🏥", "医院", IconType.EMOJI, "🏥", IconCategory.HOUSING, listOf("住房", "医院")),
        Icon("housing_emoji_bank", "🏦", "银行", IconType.EMOJI, "🏦", IconCategory.HOUSING, listOf("住房", "银行")),
        Icon("housing_emoji_hotel", "🏨", "酒店", IconType.EMOJI, "🏨", IconCategory.HOUSING, listOf("住房", "酒店")),
        Icon("housing_emoji_church", "⛪", "教堂", IconType.EMOJI, "⛪", IconCategory.HOUSING, listOf("住房", "教堂")),
        Icon("housing_emoji_factory", "🏭", "工厂", IconType.EMOJI, "🏭", IconCategory.HOUSING, listOf("住房", "工厂")),
        Icon("housing_emoji_tent", "⛺", "帐篷", IconType.EMOJI, "⛺", IconCategory.HOUSING, listOf("住房", "露营")),
        Icon("housing_emoji_island", "🏝️", "岛屿", IconType.EMOJI, "🏝️", IconCategory.HOUSING, listOf("住房", "度假")),
        Icon("housing_emoji_globe", "🌍", "地球", IconType.EMOJI, "🌍", IconCategory.HOUSING, listOf("住房", "地球")),
        Icon("housing_emoji_city", "🏙️", "城市", IconType.EMOJI, "🏙️", IconCategory.HOUSING, listOf("住房", "城市")),
        Icon("housing_emoji_villa", "🏡", "别墅", IconType.EMOJI, "🏡", IconCategory.HOUSING, listOf("住房", "别墅")),
        Icon("housing_emoji_warehouse", "🏚️", "仓库", IconType.EMOJI, "🏚️", IconCategory.HOUSING, listOf("住房", "仓库")),
        Icon("housing_emoji_castle", "🏰", "城堡", IconType.EMOJI, "🏰", IconCategory.HOUSING, listOf("住房", "城堡"))
    )

    // ==========================================
    // 娱乐类图标 (25+)
    // ==========================================
    
    val entertainmentIcons = listOf(
        Icon("entertainment_movie", "movie", "电影", IconType.MATERIAL, "movie", IconCategory.ENTERTAINMENT, listOf("娱乐", "电影")),
        Icon("entertainment_music_note", "music_note", "音乐", IconType.MATERIAL, "music_note", IconCategory.ENTERTAINMENT, listOf("娱乐", "音乐")),
        Icon("entertainment_sports_esports", "sports_esports", "游戏", IconType.MATERIAL, "sports_esports", IconCategory.ENTERTAINMENT, listOf("娱乐", "游戏")),
        Icon("entertainment_sports_soccer", "sports_soccer", "足球", IconType.MATERIAL, "sports_soccer", IconCategory.ENTERTAINMENT, listOf("娱乐", "足球")),
        Icon("entertainment_sports_basketball", "sports_basketball", "篮球", IconType.MATERIAL, "sports_basketball", IconCategory.ENTERTAINMENT, listOf("娱乐", "篮球")),
        Icon("entertainment_sports_tennis", "sports_tennis", "网球", IconType.MATERIAL, "sports_tennis", IconCategory.ENTERTAINMENT, listOf("娱乐", "网球")),
        Icon("entertainment_sports_golf", "sports_golf", "高尔夫", IconType.MATERIAL, "sports_golf", IconCategory.ENTERTAINMENT, listOf("娱乐", "高尔夫")),
        Icon("entertainment_pool", "pool", "台球", IconType.MATERIAL, "pool", IconCategory.ENTERTAINMENT, listOf("娱乐", "台球")),
        Icon("entertainment_theater_comedy", "theater_comedy", "喜剧", IconType.MATERIAL, "theater_comedy", IconCategory.ENTERTAINMENT, listOf("娱乐", "喜剧")),
        Icon("entertainment_emoji_movie", "🎬", "电影", IconType.EMOJI, "🎬", IconCategory.ENTERTAINMENT, listOf("娱乐", "电影")),
        Icon("entertainment_emoji_clapper", "🎞️", "胶片", IconType.EMOJI, "🎞️", IconCategory.ENTERTAINMENT, listOf("娱乐", "电影")),
        Icon("entertainment_emoji_tv", "📺", "电视", IconType.EMOJI, "📺", IconCategory.ENTERTAINMENT, listOf("娱乐", "电视")),
        Icon("entertainment_emoji_mic", "🎤", "麦克风", IconType.EMOJI, "🎤", IconCategory.ENTERTAINMENT, listOf("娱乐", "KTV")),
        Icon("entertainment_emoji_headphone", "🎧", "耳机", IconType.EMOJI, "🎧", IconCategory.ENTERTAINMENT, listOf("娱乐", "音乐")),
        Icon("entertainment_emoji_guitar", "🎸", "吉他", IconType.EMOJI, "🎸", IconCategory.ENTERTAINMENT, listOf("娱乐", "乐器")),
        Icon("entertainment_emoji_piano", "🎹", "钢琴", IconType.EMOJI, "🎹", IconCategory.ENTERTAINMENT, listOf("娱乐", "乐器")),
        Icon("entertainment_emoji_drum", "🥁", "鼓", IconType.EMOJI, "🥁", IconCategory.ENTERTAINMENT, listOf("娱乐", "乐器")),
        Icon("entertainment_emoji_controller", "🎮", "游戏手柄", IconType.EMOJI, "🎮", IconCategory.ENTERTAINMENT, listOf("娱乐", "游戏")),
        Icon("entertainment_emoji_joystick", "🕹️", "摇杆", IconType.EMOJI, "🕹️", IconCategory.ENTERTAINMENT, listOf("娱乐", "游戏")),
        Icon("entertainment_emoji_bowling", "🎳", "保龄球", IconType.EMOJI, "🎳", IconCategory.ENTERTAINMENT, listOf("娱乐", "保龄球")),
        Icon("entertainment_emoji_dart", "🎯", "飞镖", IconType.EMOJI, "🎯", IconCategory.ENTERTAINMENT, listOf("娱乐", "飞镖")),
        Icon("entertainment_emoji_chess", "♟️", "国际象棋", IconType.EMOJI, "♟️", IconCategory.ENTERTAINMENT, listOf("娱乐", "棋类")),
        Icon("entertainment_emoji_puzzle", "🧩", "拼图", IconType.EMOJI, "🧩", IconCategory.ENTERTAINMENT, listOf("娱乐", "益智")),
        Icon("entertainment_emoji_magician", "🎭", "面具", IconType.EMOJI, "🎭", IconCategory.ENTERTAINMENT, listOf("娱乐", "表演")),
        Icon("entertainment_emoji_art", "🎨", "艺术", IconType.EMOJI, "🎨", IconCategory.ENTERTAINMENT, listOf("娱乐", "艺术"))
    )

    // ==========================================
    // 教育类图标 (20+)
    // ==========================================
    
    val educationIcons = listOf(
        Icon("education_school", "school", "学校", IconType.MATERIAL, "school", IconCategory.EDUCATION, listOf("教育", "学校")),
        Icon("education_menu_book", "menu_book", "书籍", IconType.MATERIAL, "menu_book", IconCategory.EDUCATION, listOf("教育", "书籍")),
        Icon("education_library", "library_books", "图书馆", IconType.MATERIAL, "library_books", IconCategory.EDUCATION, listOf("教育", "图书馆")),
        Icon("education_psychology", "psychology", "心理学", IconType.MATERIAL, "psychology", IconCategory.EDUCATION, listOf("教育", "心理")),
        Icon("education_biotech", "biotech", "生物", IconType.MATERIAL, "biotech", IconCategory.EDUCATION, listOf("教育", "科学")),
        Icon("education_science", "science", "科学", IconType.MATERIAL, "science", IconCategory.EDUCATION, listOf("教育", "科学")),
        Icon("education_calculate", "calculate", "计算", IconType.MATERIAL, "calculate", IconCategory.EDUCATION, listOf("教育", "数学")),
        Icon("education_emoji_book", "📚", "书堆", IconType.EMOJI, "📚", IconCategory.EDUCATION, listOf("教育", "书籍")),
        Icon("education_emoji_notebook", "📓", "笔记本", IconType.EMOJI, "📓", IconCategory.EDUCATION, listOf("教育", "笔记本")),
        Icon("education_emoji_book2", "📖", "打开的书", IconType.EMOJI, "📖", IconCategory.EDUCATION, listOf("教育", "阅读")),
        Icon("education_emoji_pencil", "✏️", "铅笔", IconType.EMOJI, "✏️", IconCategory.EDUCATION, listOf("教育", "书写")),
        Icon("education_emoji_pen", "🖊️", "钢笔", IconType.EMOJI, "🖊️", IconCategory.EDUCATION, listOf("教育", "书写")),
        Icon("education_emoji_marker", "🖋️", "记号笔", IconType.EMOJI, "🖋️", IconCategory.EDUCATION, listOf("教育", "书写")),
        Icon("education_emoji_ruler", "📏", "尺子", IconType.EMOJI, "📏", IconCategory.EDUCATION, listOf("教育", "工具")),
        Icon("education_emoji_compass", "🧭", "指南针", IconType.EMOJI, "🧭", IconCategory.EDUCATION, listOf("教育", "工具")),
        Icon("education_emoji_microscope", "🔬", "显微镜", IconType.EMOJI, "🔬", IconCategory.EDUCATION, listOf("教育", "科学")),
        Icon("education_emoji_telescope", "🔭", "望远镜", IconType.EMOJI, "🔭", IconCategory.EDUCATION, listOf("教育", "科学")),
        Icon("education_emoji_globe", "🌐", "地球仪", IconType.EMOJI, "🌐", IconCategory.EDUCATION, listOf("教育", "地理")),
        Icon("education_emoji_lightbulb", "💡", "灯泡", IconType.EMOJI, "💡", IconCategory.EDUCATION, listOf("教育", "创意")),
        Icon("education_emoji_mortar", "🎓", "学位帽", IconType.EMOJI, "🎓", IconCategory.EDUCATION, listOf("教育", "毕业"))
    )

    // ==========================================
    // 医疗类图标 (20+)
    // ==========================================
    
    val medicalIcons = listOf(
        Icon("medical_local_hospital", "local_hospital", "医院", IconType.MATERIAL, "local_hospital", IconCategory.MEDICAL, listOf("医疗", "医院")),
        Icon("medical_local_pharmacy", "local_pharmacy", "药店", IconType.MATERIAL, "local_pharmacy", IconCategory.MEDICAL, listOf("医疗", "药店")),
        Icon("medical_medical_services", "medical_services", "医疗服务", IconType.MATERIAL, "medical_services", IconCategory.MEDICAL, listOf("医疗", "服务")),
        Icon("medical_healing", "healing", "康复", IconType.MATERIAL, "healing", IconCategory.MEDICAL, listOf("医疗", "康复")),
        Icon("medical_monitor_heart", "monitor_heart", "心脏", IconType.MATERIAL, "monitor_heart", IconCategory.MEDICAL, listOf("医疗", "心脏")),
        Icon("medical_psychology", "psychology", "心理", IconType.MATERIAL, "psychology", IconCategory.MEDICAL, listOf("医疗", "心理")),
        Icon("medical_emoji_hospital", "🏥", "医院", IconType.EMOJI, "🏥", IconCategory.MEDICAL, listOf("医疗", "医院")),
        Icon("medical_emoji_pill", "💊", "药丸", IconType.EMOJI, "💊", IconCategory.MEDICAL, listOf("医疗", "药品")),
        Icon("medical_emoji_syringe", "💉", "注射器", IconType.EMOJI, "💉", IconCategory.MEDICAL, listOf("医疗", "注射")),
        Icon("medical_emoji_bandage", "🩹", "绷带", IconType.EMOJI, "🩹", IconCategory.MEDICAL, listOf("医疗", "包扎")),
        Icon("medical_emoji_stethoscope", "🩺", "听诊器", IconType.EMOJI, "🩺", IconCategory.MEDICAL, listOf("医疗", "听诊器")),
        Icon("medical_emoji_thermometer", "🌡️", "温度计", IconType.EMOJI, "🌡️", IconCategory.MEDICAL, listOf("医疗", "体温")),
        Icon("medical_emoji_pill2", "🩻", "X光", IconType.EMOJI, "🩻", IconCategory.MEDICAL, listOf("医疗", "检查")),
        Icon("medical_emoji_tooth", "🦷", "牙齿", IconType.EMOJI, "🦷", IconCategory.MEDICAL, listOf("医疗", "牙科")),
        Icon("medical_emoji_ear", "👂", "耳朵", IconType.EMOJI, "👂", IconCategory.MEDICAL, listOf("医疗", "耳科")),
        Icon("medical_emoji_eye", "👁️", "眼睛", IconType.EMOJI, "👁️", IconCategory.MEDICAL, listOf("医疗", "眼科")),
        Icon("medical_emoji_blood", "🩸", "血液", IconType.EMOJI, "🩸", IconCategory.MEDICAL, listOf("医疗", "血液")),
        Icon("medical_emoji_dna", "🧬", "DNA", IconType.EMOJI, "🧬", IconCategory.MEDICAL, listOf("医疗", "基因")),
        Icon("medical_emoji_mask", "😷", "口罩", IconType.EMOJI, "😷", IconCategory.MEDICAL, listOf("医疗", "防护")),
        Icon("medical_emoji_sick", "🤒", "生病", IconType.EMOJI, "🤒", IconCategory.MEDICAL, listOf("医疗", "生病"))
    )

    // ==========================================
    // 宠物类图标 (15+)
    // ==========================================
    
    val petIcons = listOf(
        Icon("pet_pets", "pets", "宠物", IconType.MATERIAL, "pets", IconCategory.PET, listOf("宠物", "宠物")),
        Icon("pet_emoji_dog", "🐕", "狗", IconType.EMOJI, "🐕", IconCategory.PET, listOf("宠物", "狗")),
        Icon("pet_emoji_cat", "🐈", "猫", IconType.EMOJI, "🐈", IconCategory.PET, listOf("宠物", "猫")),
        Icon("pet_emoji_fish", "🐠", "鱼", IconType.EMOJI, "🐠", IconCategory.PET, listOf("宠物", "鱼")),
        Icon("pet_emoji_bird", "🐦", "鸟", IconType.EMOJI, "🐦", IconCategory.PET, listOf("宠物", "鸟")),
        Icon("pet_emoji_bunny", "🐰", "兔子", IconType.EMOJI, "🐰", IconCategory.PET, listOf("宠物", "兔子")),
        Icon("pet_emoji_hamster", "🐹", "仓鼠", IconType.EMOJI, "🐹", IconCategory.PET, listOf("宠物", "仓鼠")),
        Icon("pet_emoji_turtle", "🐢", "乌龟", IconType.EMOJI, "🐢", IconCategory.PET, listOf("宠物", "乌龟")),
        Icon("pet_emoji_snake", "🐍", "蛇", IconType.EMOJI, "🐍", IconCategory.PET, listOf("宠物", "蛇")),
        Icon("pet_emoji_lizard", "🦎", "蜥蜴", IconType.EMOJI, "🦎", IconCategory.PET, listOf("宠物", "蜥蜴")),
        Icon("pet_emoji_dog2", "🐶", "狗脸", IconType.EMOJI, "🐶", IconCategory.PET, listOf("宠物", "狗")),
        Icon("pet_emoji_cat2", "🐱", "猫脸", IconType.EMOJI, "🐱", IconCategory.PET, listOf("宠物", "猫")),
        Icon("pet_emoji_paw", "🐾", "爪印", IconType.EMOJI, "🐾", IconCategory.PET, listOf("宠物", "爪印")),
        Icon("pet_emoji_bone", "🦴", "骨头", IconType.EMOJI, "🦴", IconCategory.PET, listOf("宠物", "骨头")),
        Icon("pet_emoji_fish2", "🐟", "鱼", IconType.EMOJI, "🐟", IconCategory.PET, listOf("宠物", "鱼"))
    )

    // ==========================================
    // 旅行类图标 (25+)
    // ==========================================
    
    val travelIcons = listOf(
        Icon("travel_flight", "flight", "飞机", IconType.MATERIAL, "flight", IconCategory.TRAVEL, listOf("旅行", "飞机")),
        Icon("travel_map", "map", "地图", IconType.MATERIAL, "map", IconCategory.TRAVEL, listOf("旅行", "地图")),
        Icon("travel_luggage", "luggage", "行李", IconType.MATERIAL, "luggage", IconCategory.TRAVEL, listOf("旅行", "行李")),
        Icon("travel_explore", "explore", "探索", IconType.MATERIAL, "explore", IconCategory.TRAVEL, listOf("旅行", "探索")),
        Icon("travel_terrain", "terrain", "地形", IconType.MATERIAL, "terrain", IconCategory.TRAVEL, listOf("旅行", "地形")),
        Icon("travel_emoji_airplane", "✈️", "飞机", IconType.EMOJI, "✈️", IconCategory.TRAVEL, listOf("旅行", "飞机")),
        Icon("travel_emoji_map", "🗺️", "地图", IconType.EMOJI, "🗺️", IconCategory.TRAVEL, listOf("旅行", "地图")),
        Icon("travel_emoji_compass", "🧭", "指南针", IconType.EMOJI, "🧭", IconCategory.TRAVEL, listOf("旅行", "指南针")),
        Icon("travel_emoji_luggage", "🧳", "行李箱", IconType.EMOJI, "🧳", IconCategory.TRAVEL, listOf("旅行", "行李")),
        Icon("travel_emoji_passport", "🛂", "护照", IconType.EMOJI, "🛂", IconCategory.TRAVEL, listOf("旅行", "护照")),
        Icon("travel_emoji_ticket", "🎫", "票", IconType.EMOJI, "🎫", IconCategory.TRAVEL, listOf("旅行", "票")),
        Icon("travel_emoji_postcard", "📮", "明信片", IconType.EMOJI, "📮", IconCategory.TRAVEL, listOf("旅行", "明信片")),
        Icon("travel_emoji_sun", "☀️", "太阳", IconType.EMOJI, "☀️", IconCategory.TRAVEL, listOf("旅行", "天气")),
        Icon("travel_emoji_mountain", "⛰️", "山", IconType.EMOJI, "⛰️", IconCategory.TRAVEL, listOf("旅行", "山")),
        Icon("travel_emoji_beach", "🏖️", "沙滩", IconType.EMOJI, "🏖️", IconCategory.TRAVEL, listOf("旅行", "海滩")),
        Icon("travel_emoji_camping", "🏕️", "露营", IconType.EMOJI, "🏕️", IconCategory.TRAVEL, listOf("旅行", "露营")),
        Icon("travel_emoji_snowman", "⛄", "雪人", IconType.EMOJI, "⛄", IconCategory.TRAVEL, listOf("旅行", "冬天")),
        Icon("travel_emoji_umbrella", "☂️", "雨伞", IconType.EMOJI, "☂️", IconCategory.TRAVEL, listOf("旅行", "天气")),
        Icon("travel_emoji_globe", "🌍", "地球", IconType.EMOJI, "🌍", IconCategory.TRAVEL, listOf("旅行", "世界")),
        Icon("travel_emoji_museum", "🏛️", "博物馆", IconType.EMOJI, "🏛️", IconCategory.TRAVEL, listOf("旅行", "博物馆")),
        Icon("travel_emoji_temple", "⛩️", "神社", IconType.EMOJI, "⛩️", IconCategory.TRAVEL, listOf("旅行", "神社")),
        Icon("travel_emoji_ferris", "🎡", "摩天轮", IconType.EMOJI, "🎡", IconCategory.TRAVEL, listOf("旅行", "游乐场")),
        Icon("travel_emoji_roller", "🎢", "过山车", IconType.EMOJI, "🎢", IconCategory.TRAVEL, listOf("旅行", "游乐场")),
        Icon("travel_emoji_carousel", "🎠", "旋转木马", IconType.EMOJI, "🎠", IconCategory.TRAVEL, listOf("旅行", "游乐场")),
        Icon("travel_emoji_suitcase", "💼", "手提箱", IconType.EMOJI, "💼", IconCategory.TRAVEL, listOf("旅行", "行李"))
    )

    // ==========================================
    // 收入类图标 (20+)
    // ==========================================
    
    val incomeIcons = listOf(
        Icon("income_account_balance", "account_balance", "银行", IconType.MATERIAL, "account_balance", IconCategory.INCOME, listOf("收入", "银行")),
        Icon("income_attach_money", "attach_money", "金钱", IconType.MATERIAL, "attach_money", IconCategory.INCOME, listOf("收入", "金钱")),
        Icon("income_payments", "payments", "支付", IconType.MATERIAL, "payments", IconCategory.INCOME, listOf("收入", "支付")),
        Icon("income_trending_up", "trending_up", "上涨", IconType.MATERIAL, "trending_up", IconCategory.INCOME, listOf("收入", "增长")),
        Icon("income_savings", "savings", "储蓄", IconType.MATERIAL, "savings", IconCategory.INCOME, listOf("收入", "储蓄")),
        Icon("income_emoji_money", "💰", "钱袋", IconType.EMOJI, "💰", IconCategory.INCOME, listOf("收入", "金钱")),
        Icon("income_emoji_coins", "🪙", "硬币", IconType.EMOJI, "🪙", IconCategory.INCOME, listOf("收入", "硬币")),
        Icon("income_emoji_dollar", "💵", "美元", IconType.EMOJI, "💵", IconCategory.INCOME, listOf("收入", "美元")),
        Icon("income_emoji_yen", "💴", "日元", IconType.EMOJI, "💴", IconCategory.INCOME, listOf("收入", "日元")),
        Icon("income_emoji_euro", "💶", "欧元", IconType.EMOJI, "💶", IconCategory.INCOME, listOf("收入", "欧元")),
        Icon("income_emoji_credit", "💳", "信用卡", IconType.EMOJI, "💳", IconCategory.INCOME, listOf("收入", "信用卡")),
        Icon("income_emoji_chart", "📈", "上涨图表", IconType.EMOJI, "📈", IconCategory.INCOME, listOf("收入", "增长")),
        Icon("income_emoji_piggy", "🐷", "存钱罐", IconType.EMOJI, "🐷", IconCategory.INCOME, listOf("收入", "储蓄")),
        Icon("income_emoji_gift", "🎁", "礼物", IconType.EMOJI, "🎁", IconCategory.INCOME, listOf("收入", "礼物")),
        Icon("income_emoji_prize", "🏆", "奖杯", IconType.EMOJI, "🏆", IconCategory.INCOME, listOf("收入", "奖金")),
        Icon("income_emoji_salary", "💼", "工资", IconType.EMOJI, "💼", IconCategory.INCOME, listOf("收入", "工资")),
        Icon("income_emoji_dividend", "📊", "分红", IconType.EMOJI, "📊", IconCategory.INCOME, listOf("收入", "投资")),
        Icon("income_emoji_interest", "🏦", "利息", IconType.EMOJI, "🏦", IconCategory.INCOME, listOf("收入", "利息")),
        Icon("income_emoji_cash", "💵", "现金", IconType.EMOJI, "💵", IconCategory.INCOME, listOf("收入", "现金")),
        Icon("income_emoji_wallet", "👛", "钱包", IconType.EMOJI, "👛", IconCategory.INCOME, listOf("收入", "钱包"))
    )

    // ==========================================
    // 投资类图标 (15+)
    // ==========================================
    
    val investmentIcons = listOf(
        Icon("investment_show_chart", "show_chart", "图表", IconType.MATERIAL, "show_chart", IconCategory.INVESTMENT, listOf("投资", "图表")),
        Icon("investment_candlestick_chart", "candlestick_chart", "K线", IconType.MATERIAL, "candlestick_chart", IconCategory.INVESTMENT, listOf("投资", "股票")),
        Icon("investment_stacked_line_chart", "stacked_line_chart", "折线图", IconType.MATERIAL, "stacked_line_chart", IconCategory.INVESTMENT, listOf("投资", "图表")),
        Icon("investment_area_chart", "area_chart", "面积图", IconType.MATERIAL, "area_chart", IconCategory.INVESTMENT, listOf("投资", "图表")),
        Icon("investment_bar_chart", "bar_chart", "柱状图", IconType.MATERIAL, "bar_chart", IconCategory.INVESTMENT, listOf("投资", "图表")),
        Icon("investment_emoji_chart", "📊", "图表", IconType.EMOJI, "📊", IconCategory.INVESTMENT, listOf("投资", "图表")),
        Icon("investment_emoji_stock", "📈", "股票上涨", IconType.EMOJI, "📈", IconCategory.INVESTMENT, listOf("投资", "股票")),
        Icon("investment_emoji_stock2", "📉", "股票下跌", IconType.EMOJI, "📉", IconCategory.INVESTMENT, listOf("投资", "股票")),
        Icon("investment_emoji_dollar", "💲", "美元", IconType.EMOJI, "💲", IconCategory.INVESTMENT, listOf("投资", "美元")),
        Icon("investment_emoji_coin", "🪙", "金币", IconType.EMOJI, "🪙", IconCategory.INVESTMENT, listOf("投资", "金币")),
        Icon("investment_emoji_gem", "💎", "宝石", IconType.EMOJI, "💎", IconCategory.INVESTMENT, listOf("投资", "宝石")),
        Icon("investment_emoji_ring", "💍", "戒指", IconType.EMOJI, "💍", IconCategory.INVESTMENT, listOf("投资", "珠宝")),
        Icon("investment_emoji_bars", "📊", "柱状图", IconType.EMOJI, "📊", IconCategory.INVESTMENT, listOf("投资", "图表")),
        Icon("investment_emoji_target", "🎯", "目标", IconType.EMOJI, "🎯", IconCategory.INVESTMENT, listOf("投资", "目标")),
        Icon("investment_emoji_pie", "🥧", "饼图", IconType.EMOJI, "🥧", IconCategory.INVESTMENT, listOf("投资", "图表"))
    )

    // ==========================================
    // 账单类图标 (15+)
    // ==========================================
    
    val billIcons = listOf(
        Icon("bill_receipt", "receipt", "收据", IconType.MATERIAL, "receipt", IconCategory.BILL, listOf("账单", "收据")),
        Icon("bill_description", "description", "描述", IconType.MATERIAL, "description", IconCategory.BILL, listOf("账单", "描述")),
        Icon("bill_note", "note", "笔记", IconType.MATERIAL, "note", IconCategory.BILL, listOf("账单", "笔记")),
        Icon("bill_emoji_receipt", "🧾", "收据", IconType.EMOJI, "🧾", IconCategory.BILL, listOf("账单", "收据")),
        Icon("bill_emoji_memo", "📝", "备忘录", IconType.EMOJI, "📝", IconCategory.BILL, listOf("账单", "备忘录")),
        Icon("bill_emoji_clipboard", "📋", "剪贴板", IconType.EMOJI, "📋", IconCategory.BILL, listOf("账单", "剪贴板")),
        Icon("bill_emoji_file", "📁", "文件夹", IconType.EMOJI, "📁", IconCategory.BILL, listOf("账单", "文件")),
        Icon("bill_emoji_folder", "📂", "打开的文件夹", IconType.EMOJI, "📂", IconCategory.BILL, listOf("账单", "文件")),
        Icon("bill_emoji_document", "📄", "文档", IconType.EMOJI, "📄", IconCategory.BILL, listOf("账单", "文档")),
        Icon("bill_emoji_invoice", "🧾", "发票", IconType.EMOJI, "🧾", IconCategory.BILL, listOf("账单", "发票")),
        Icon("bill_emoji_calculator", "🧮", "计算器", IconType.EMOJI, "🧮", IconCategory.BILL, listOf("账单", "计算")),
        Icon("bill_emoji_abacus", "🧮", "算盘", IconType.EMOJI, "🧮", IconCategory.BILL, listOf("账单", "计算")),
        Icon("bill_emoji_magnify", "🔍", "放大镜", IconType.EMOJI, "🔍", IconCategory.BILL, listOf("账单", "搜索")),
        Icon("bill_emoji_label", "🏷️", "标签", IconType.EMOJI, "🏷️", IconCategory.BILL, listOf("账单", "标签")),
        Icon("bill_emoji_bookmark", "🔖", "书签", IconType.EMOJI, "🔖", IconCategory.BILL, listOf("账单", "书签"))
    )

    // ==========================================
    // 金钱类图标 (15+)
    // ==========================================
    
    val moneyIcons = listOf(
        Icon("money_account_balance_wallet", "account_balance_wallet", "钱包", IconType.MATERIAL, "account_balance_wallet", IconCategory.MONEY, listOf("金钱", "钱包")),
        Icon("money_attach_money", "attach_money", "金钱", IconType.MATERIAL, "attach_money", IconCategory.MONEY, listOf("金钱", "美元")),
        Icon("money_money", "money", "钱", IconType.MATERIAL, "money", IconCategory.MONEY, listOf("金钱", "钱")),
        Icon("money_emoji_wallet", "👛", "钱包", IconType.EMOJI, "👛", IconCategory.MONEY, listOf("金钱", "钱包")),
        Icon("money_emoji_purse", "👝", "手提包", IconType.EMOJI, "👝", IconCategory.MONEY, listOf("金钱", "手提包")),
        Icon("money_emoji_moneybag", "💰", "钱袋", IconType.EMOJI, "💰", IconCategory.MONEY, listOf("金钱", "钱袋")),
        Icon("money_emoji_coins", "🪙", "硬币", IconType.EMOJI, "🪙", IconCategory.MONEY, listOf("金钱", "硬币")),
        Icon("money_emoji_dollar", "💵", "美元", IconType.EMOJI, "💵", IconCategory.MONEY, listOf("金钱", "美元")),
        Icon("money_emoji_yen", "💴", "日元", IconType.EMOJI, "💴", IconCategory.MONEY, listOf("金钱", "日元")),
        Icon("money_emoji_euro", "💶", "欧元", IconType.EMOJI, "💶", IconCategory.MONEY, listOf("金钱", "欧元")),
        Icon("money_emoji_credit", "💳", "信用卡", IconType.EMOJI, "💳", IconCategory.MONEY, listOf("金钱", "信用卡")),
        Icon("money_emoji_piggy", "🐷", "存钱罐", IconType.EMOJI, "🐷", IconCategory.MONEY, listOf("金钱", "存钱罐")),
        Icon("money_emoji_chart", "📈", "图表", IconType.EMOJI, "📈", IconCategory.MONEY, listOf("金钱", "增长")),
        Icon("money_emoji_lock", "🔒", "锁", IconType.EMOJI, "🔒", IconCategory.MONEY, listOf("金钱", "安全")),
        Icon("money_emoji_key", "🔑", "钥匙", IconType.EMOJI, "🔑", IconCategory.MONEY, listOf("金钱", "钥匙"))
    )

    // ==========================================
    // 数码类图标 (15+)
    // ==========================================
    
    val digitalIcons = listOf(
        Icon("digital_phone", "phone", "手机", IconType.MATERIAL, "phone", IconCategory.DIGITAL, listOf("数码", "手机")),
        Icon("digital_laptop", "laptop", "笔记本", IconType.MATERIAL, "laptop", IconCategory.DIGITAL, listOf("数码", "电脑")),
        Icon("digital_tablet", "tablet", "平板", IconType.MATERIAL, "tablet", IconCategory.DIGITAL, listOf("数码", "平板")),
        Icon("digital_desktop_windows", "desktop_windows", "桌面", IconType.MATERIAL, "desktop_windows", IconCategory.DIGITAL, listOf("数码", "桌面")),
        Icon("digital_headphones", "headphones", "耳机", IconType.MATERIAL, "headphones", IconCategory.DIGITAL, listOf("数码", "耳机")),
        Icon("digital_emoji_phone", "📱", "手机", IconType.EMOJI, "📱", IconCategory.DIGITAL, listOf("数码", "手机")),
        Icon("digital_emoji_laptop", "💻", "笔记本", IconType.EMOJI, "💻", IconCategory.DIGITAL, listOf("数码", "电脑")),
        Icon("digital_emoji_desktop", "🖥️", "台式机", IconType.EMOJI, "🖥️", IconCategory.DIGITAL, listOf("数码", "电脑")),
        Icon("digital_emoji_tablet", "📱", "平板", IconType.EMOJI, "📱", IconCategory.DIGITAL, listOf("数码", "平板")),
        Icon("digital_emoji_keyboard", "⌨️", "键盘", IconType.EMOJI, "⌨️", IconCategory.DIGITAL, listOf("数码", "键盘")),
        Icon("digital_emoji_mouse", "🖱️", "鼠标", IconType.EMOJI, "🖱️", IconCategory.DIGITAL, listOf("数码", "鼠标")),
        Icon("digital_emoji_headphone", "🎧", "耳机", IconType.EMOJI, "🎧", IconCategory.DIGITAL, listOf("数码", "耳机")),
        Icon("digital_emoji_camera", "📷", "相机", IconType.EMOJI, "📷", IconCategory.DIGITAL, listOf("数码", "相机")),
        Icon("digital_emoji_video", "📹", "摄像机", IconType.EMOJI, "📹", IconCategory.DIGITAL, listOf("数码", "摄像")),
        Icon("digital_emoji_printer", "🖨️", "打印机", IconType.EMOJI, "🖨️", IconCategory.DIGITAL, listOf("数码", "打印"))
    )

    // ==========================================
    // 生活类图标 (20+)
    // ==========================================
    
    val lifestyleIcons = listOf(
        Icon("lifestyle_fitness_center", "fitness_center", "健身", IconType.MATERIAL, "fitness_center", IconCategory.LIFESTYLE, listOf("生活", "健身")),
        Icon("lifestyle_spa", "spa", "SPA", IconType.MATERIAL, "spa", IconCategory.LIFESTYLE, listOf("生活", "SPA")),
        Icon("lifestyle_local_laundry", "local_laundry_service", "洗衣", IconType.MATERIAL, "local_laundry_service", IconCategory.LIFESTYLE, listOf("生活", "洗衣")),
        Icon("lifestyle_cleaning", "cleaning_services", "清洁", IconType.MATERIAL, "cleaning_services", IconCategory.LIFESTYLE, listOf("生活", "清洁")),
        Icon("lifestyle_emoji_house", "🏠", "家", IconType.EMOJI, "🏠", IconCategory.LIFESTYLE, listOf("生活", "家")),
        Icon("lifestyle_emoji_shower", "🚿", "淋浴", IconType.EMOJI, "🚿", IconCategory.LIFESTYLE, listOf("生活", "淋浴")),
        Icon("lifestyle_emoji_bath", "🛁", "浴缸", IconType.EMOJI, "🛁", IconCategory.LIFESTYLE, listOf("生活", "浴缸")),
        Icon("lifestyle_emoji_toilet", "🚽", "马桶", IconType.EMOJI, "🚽", IconCategory.LIFESTYLE, listOf("生活", "卫浴")),
        Icon("lifestyle_emoji_washing", "🧺", "洗衣篮", IconType.EMOJI, "🧺", IconCategory.LIFESTYLE, listOf("生活", "洗衣")),
        Icon("lifestyle_emoji_broom", "🧹", "扫帚", IconType.EMOJI, "🧹", IconCategory.LIFESTYLE, listOf("生活", "清洁")),
        Icon("lifestyle_emoji_mop", "🧽", "海绵", IconType.EMOJI, "🧽", IconCategory.LIFESTYLE, listOf("生活", "清洁")),
        Icon("lifestyle_emoji_umbrella", "☂️", "雨伞", IconType.EMOJI, "☂️", IconCategory.LIFESTYLE, listOf("生活", "雨伞")),
        Icon("lifestyle_emoji_flashlight", "🔦", "手电筒", IconType.EMOJI, "🔦", IconCategory.LIFESTYLE, listOf("生活", "工具")),
        Icon("lifestyle_emoji_key", "🔑", "钥匙", IconType.EMOJI, "🔑", IconCategory.LIFESTYLE, listOf("生活", "钥匙")),
        Icon("lifestyle_emoji_lock", "🔒", "锁", IconType.EMOJI, "🔒", IconCategory.LIFESTYLE, listOf("生活", "安全")),
        Icon("lifestyle_emoji_package", "📦", "包裹", IconType.EMOJI, "📦", IconCategory.LIFESTYLE, listOf("生活", "快递")),
        Icon("lifestyle_emoji_delivery", "🚚", "快递", IconType.EMOJI, "🚚", IconCategory.LIFESTYLE, listOf("生活", "快递")),
        Icon("lifestyle_emoji_truck", "🚛", "卡车", IconType.EMOJI, "🚛", IconCategory.LIFESTYLE, listOf("生活", "物流")),
        Icon("lifestyle_emoji_coffee", "☕", "咖啡", IconType.EMOJI, "☕", IconCategory.LIFESTYLE, listOf("生活", "咖啡")),
        Icon("lifestyle_emoji_tea", "🍵", "茶", IconType.EMOJI, "🍵", IconCategory.LIFESTYLE, listOf("生活", "茶饮"))
    )

    // ==========================================
    // 社交类图标 (15+)
    // ==========================================
    
    val socialIcons = listOf(
        Icon("social_people", "people", "人群", IconType.MATERIAL, "people", IconCategory.SOCIAL, listOf("社交", "人群")),
        Icon("social_person", "person", "人物", IconType.MATERIAL, "person", IconCategory.SOCIAL, listOf("社交", "人物")),
        Icon("social_group", "group", "组", IconType.MATERIAL, "group", IconCategory.SOCIAL, listOf("社交", "组")),
        Icon("social_emoji_person", "👤", "人物", IconType.EMOJI, "👤", IconCategory.SOCIAL, listOf("社交", "人物")),
        Icon("social_emoji_people", "👥", "人群", IconType.EMOJI, "👥", IconCategory.SOCIAL, listOf("社交", "人群")),
        Icon("social_emoji_family", "👨‍👩‍👧‍👦", "家庭", IconType.EMOJI, "👨‍👩‍👧‍👦", IconCategory.SOCIAL, listOf("社交", "家庭")),
        Icon("social_emoji_couple", "💑", "情侣", IconType.EMOJI, "💑", IconCategory.SOCIAL, listOf("社交", "情侣")),
        Icon("social_emoji_hug", "🤗", "拥抱", IconType.EMOJI, "🤗", IconCategory.SOCIAL, listOf("社交", "拥抱")),
        Icon("social_emoji_handshake", "🤝", "握手", IconType.EMOJI, "🤝", IconCategory.SOCIAL, listOf("社交", "握手")),
        Icon("social_emoji_party", "🎉", "庆祝", IconType.EMOJI, "🎉", IconCategory.SOCIAL, listOf("社交", "庆祝")),
        Icon("social_emoji_gift", "🎁", "礼物", IconType.EMOJI, "🎁", IconCategory.SOCIAL, listOf("社交", "礼物")),
        Icon("social_emoji_birthday", "🎂", "生日蛋糕", IconType.EMOJI, "🎂", IconCategory.SOCIAL, listOf("社交", "生日")),
        Icon("social_emoji_confetti", "🎊", "彩带", IconType.EMOJI, "🎊", IconCategory.SOCIAL, listOf("社交", "庆祝")),
        Icon("social_emoji_balloon", "🎈", "气球", IconType.EMOJI, "🎈", IconCategory.SOCIAL, listOf("社交", "气球")),
        Icon("social_emoji_fireworks", "🎆", "烟花", IconType.EMOJI, "🎆", IconCategory.SOCIAL, listOf("社交", "庆祝"))
    )

    // ==========================================
    // 健康类图标 (15+)
    // ==========================================
    
    val healthIcons = listOf(
        Icon("health_favorite", "favorite", "心形", IconType.MATERIAL, "favorite", IconCategory.HEALTH, listOf("健康", "心形")),
        Icon("health_monitor", "monitor", "监控", IconType.MATERIAL, "monitor", IconCategory.HEALTH, listOf("健康", "监控")),
        Icon("health_emoji_heart", "❤️", "红心", IconType.EMOJI, "❤️", IconCategory.HEALTH, listOf("健康", "心形")),
        Icon("health_emoji_heart2", "💚", "绿心", IconType.EMOJI, "💚", IconCategory.HEALTH, listOf("健康", "心形")),
        Icon("health_emoji_heart3", "💙", "蓝心", IconType.EMOJI, "💙", IconCategory.HEALTH, listOf("健康", "心形")),
        Icon("health_emoji_star", "⭐", "星星", IconType.EMOJI, "⭐", IconCategory.HEALTH, listOf("健康", "星星")),
        Icon("health_emoji_muscle", "💪", "肌肉", IconType.EMOJI, "💪", IconCategory.HEALTH, listOf("健康", "健身")),
        Icon("health_emoji_brain", "🧠", "大脑", IconType.EMOJI, "🧠", IconCategory.HEALTH, listOf("健康", "大脑")),
        Icon("health_emoji_bone", "🦴", "骨头", IconType.EMOJI, "🦴", IconCategory.HEALTH, listOf("健康", "骨骼")),
        Icon("health_emoji_lungs", "🫁", "肺", IconType.EMOJI, "🫁", IconCategory.HEALTH, listOf("健康", "肺")),
        Icon("health_emoji_tooth", "🦷", "牙齿", IconType.EMOJI, "🦷", IconCategory.HEALTH, listOf("健康", "牙齿")),
        Icon("health_emoji_syringe", "💉", "注射", IconType.EMOJI, "💉", IconCategory.HEALTH, listOf("健康", "医疗")),
        Icon("health_emoji_pill", "💊", "药丸", IconType.EMOJI, "💊", IconCategory.HEALTH, listOf("健康", "药品")),
        Icon("health_emoji_stethoscope", "🩺", "听诊器", IconType.EMOJI, "🩺", IconCategory.HEALTH, listOf("健康", "医疗")),
        Icon("health_emoji_bandage", "🩹", "绷带", IconType.EMOJI, "🩹", IconCategory.HEALTH, listOf("健康", "包扎"))
    )

    // ==========================================
    // 其他类图标 (20+)
    // ==========================================
    
    val otherIcons = listOf(
        Icon("other_help", "help", "帮助", IconType.MATERIAL, "help", IconCategory.OTHER, listOf("其他", "帮助")),
        Icon("other_info", "info", "信息", IconType.MATERIAL, "info", IconCategory.OTHER, listOf("其他", "信息")),
        Icon("other_settings", "settings", "设置", IconType.MATERIAL, "settings", IconCategory.OTHER, listOf("其他", "设置")),
        Icon("other_more", "more_horiz", "更多", IconType.MATERIAL, "more_horiz", IconCategory.OTHER, listOf("其他", "更多")),
        Icon("other_star", "star", "星形", IconType.MATERIAL, "star", IconCategory.OTHER, listOf("其他", "星形")),
        Icon("other_emoji_star", "⭐", "星星", IconType.EMOJI, "⭐", IconCategory.OTHER, listOf("其他", "星星")),
        Icon("other_emoji_sparkles", "✨", "闪光", IconType.EMOJI, "✨", IconCategory.OTHER, listOf("其他", "闪光")),
        Icon("other_emoji_fire", "🔥", "火焰", IconType.EMOJI, "🔥", IconCategory.OTHER, listOf("其他", "火焰")),
        Icon("other_emoji_lightning", "⚡", "闪电", IconType.EMOJI, "⚡", IconCategory.OTHER, listOf("其他", "闪电")),
        Icon("other_emoji_rainbow", "🌈", "彩虹", IconType.EMOJI, "🌈", IconCategory.OTHER, listOf("其他", "彩虹")),
        Icon("other_emoji_sun", "☀️", "太阳", IconType.EMOJI, "☀️", IconCategory.OTHER, listOf("其他", "太阳")),
        Icon("other_emoji_moon", "🌙", "月亮", IconType.EMOJI, "🌙", IconCategory.OTHER, listOf("其他", "月亮")),
        Icon("other_emoji_cloud", "☁️", "云", IconType.EMOJI, "☁️", IconCategory.OTHER, listOf("其他", "云")),
        Icon("other_emoji_rain", "🌧️", "雨", IconType.EMOJI, "🌧️", IconCategory.OTHER, listOf("其他", "雨")),
        Icon("other_emoji_snow", "❄️", "雪", IconType.EMOJI, "❄️", IconCategory.OTHER, listOf("其他", "雪")),
        Icon("other_emoji_thunder", "⛈️", "雷暴", IconType.EMOJI, "⛈️", IconCategory.OTHER, listOf("其他", "雷暴")),
        Icon("other_emoji_wave", "🌊", "波浪", IconType.EMOJI, "🌊", IconCategory.OTHER, listOf("其他", "波浪")),
        Icon("other_emoji_flower", "🌸", "樱花", IconType.EMOJI, "🌸", IconCategory.OTHER, listOf("其他", "花卉")),
        Icon("other_emoji_leaf", "🍃", "树叶", IconType.EMOJI, "🍃", IconCategory.OTHER, listOf("其他", "植物")),
        Icon("other_emoji_seedling", "🌱", "幼苗", IconType.EMOJI, "🌱", IconCategory.OTHER, listOf("其他", "植物"))
    )

    // ==========================================
    // 所有图标合集
    // ==========================================
    
    val allIcons: List<Icon> = foodIcons + transportIcons + shoppingIcons + 
        housingIcons + entertainmentIcons + educationIcons + medicalIcons +
        petIcons + travelIcons + incomeIcons + investmentIcons + billIcons +
        moneyIcons + digitalIcons + lifestyleIcons + socialIcons + 
        healthIcons + otherIcons
    
    val allIconsByCategory: Map<IconCategory, List<Icon>> = allIcons.groupBy { it.category }
    val allIconsById: Map<String, Icon> = allIcons.associateBy { it.id }

    // ==========================================
    // 搜索图标
    // ==========================================
    
    fun searchIcons(query: String): List<Icon> {
        if (query.isBlank()) return allIcons
        
        val lowerQuery = query.lowercase()
        return allIcons.filter { icon ->
            icon.name.lowercase().contains(lowerQuery) ||
            icon.displayName.lowercase().contains(lowerQuery) ||
            icon.tags.any { it.lowercase().contains(lowerQuery) }
        }
    }

    // ==========================================
    // 按分类获取图标
    // ==========================================
    
    fun getIconsByCategory(category: IconCategory): List<Icon> {
        return allIconsByCategory[category] ?: emptyList()
    }

    // ==========================================
    // 获取热门图标
    // ==========================================
    
    fun getPopularIcons(limit: Int = 20): List<Icon> {
        return allIcons
            .sortedByDescending { it.usageCount }
            .take(limit)
    }

    // ==========================================
    // 获取最近使用图标
    // ==========================================
    
    fun getRecentlyUsedIcons(limit: Int = 10): List<Icon> {
        return allIcons
            .sortedByDescending { it.usageCount }
            .take(limit)
    }
}

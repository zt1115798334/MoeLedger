package com.moeteam.moeledger.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 数据库迁移策略
 * 确保数据库版本升级时数据不丢失
 */
object Migrations {

    /**
     * Migration 1 -> 2
     * 示例: 添加新字段
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 为 transactions 表添加新字段
            db.execSQL("""
                ALTER TABLE transactions 
                ADD COLUMN latitude REAL DEFAULT NULL
            """)
            db.execSQL("""
                ALTER TABLE transactions 
                ADD COLUMN longitude REAL DEFAULT NULL
            """)
            db.execSQL("""
                ALTER TABLE transactions 
                ADD COLUMN location_name TEXT DEFAULT NULL
            """)
        }
    }

    /**
     * Migration 2 -> 3
     * 示例: 添加新表
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 创建新的表
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS custom_fields (
                    id TEXT NOT NULL PRIMARY KEY,
                    entity_type TEXT NOT NULL,
                    entity_id TEXT NOT NULL,
                    field_name TEXT NOT NULL,
                    field_value TEXT,
                    field_type TEXT NOT NULL DEFAULT 'TEXT',
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    is_deleted INTEGER NOT NULL DEFAULT 0,
                    sync_status TEXT NOT NULL DEFAULT 'LOCAL_ONLY',
                    server_version INTEGER NOT NULL DEFAULT 0
                )
            """)
            
            db.execSQL("""
                CREATE INDEX IF NOT EXISTS idx_custom_fields_entity 
                ON custom_fields(entity_type, entity_id)
            """)
        }
    }

    /**
     * Migration 3 -> 4
     * 示例: 添加索引
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 为 frequently queried fields 添加索引
            db.execSQL("""
                CREATE INDEX IF NOT EXISTS idx_transactions_type_date 
                ON transactions(type, date)
            """)
            
            db.execSQL("""
                CREATE INDEX IF NOT EXISTS idx_transactions_account_type 
                ON transactions(account_id, type)
            """)
            
            db.execSQL("""
                CREATE INDEX IF NOT EXISTS idx_loans_type_settled 
                ON loans(type, is_settled)
            """)
        }
    }

    /**
     * 获取所有迁移
     */
    fun getAllMigrations(): Array<Migration> {
        return arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4
        )
    }

    /**
     * 数据库回调 - 初始化默认数据
     */
    class DatabaseCallback : androidx.room.RoomDatabase.Callback() {
        
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // 插入默认分类
            insertDefaultCategories(db)
            // 插入默认图标
            insertDefaultIcons(db)
        }

        private fun insertDefaultCategories(db: SupportSQLiteDatabase) {
            // 支出分类
            val expenseCategories = listOf(
                Triple("food", "餐饮", "#FF5722"),
                Triple("transport", "交通", "#2196F3"),
                Triple("shopping", "购物", "#E91E63"),
                Triple("entertainment", "娱乐", "#9C27B0"),
                Triple("housing", "住房", "#FF9800"),
                Triple("medical", "医疗", "#F44336"),
                Triple("education", "教育", "#4CAF50"),
                Triple("travel", "旅行", "#00BCD4"),
                Triple("social", "社交", "#FF6F00"),
                Triple("pet", "宠物", "#795548"),
                Triple("digital", "数码", "#607D8B"),
                Triple("gift", "礼物", "#E91E63"),
                Triple("tax", "税费", "#757575"),
                Triple("other_expense", "其他支出", "#9E9E9E")
            )
            
            // 收入分类
            val incomeCategories = listOf(
                Triple("salary", "工资", "#4CAF50"),
                Triple("bonus", "奖金", "#8BC34A"),
                Triple("investment", "投资收益", "#FFC107"),
                Triple("freelance", "兼职", "#009688"),
                Triple("gift_income", "收礼", "#E91E63"),
                Triple("refund", "退款", "#FF5722"),
                Triple("interest", "利息", "#FF9800"),
                Triple("dividend", "分红", "#795548"),
                Triple("rental", "租金", "#607D8B"),
                Triple("other_income", "其他收入", "#9E9E9E")
            )
            
            expenseCategories.forEach { (id, name, color) ->
                db.execSQL("""
                    INSERT OR IGNORE INTO categories (id, name, type, icon_id, color, sort_order, is_default, created_at, updated_at, is_deleted, sync_status, server_version) 
                    VALUES (?, ?, 'EXPENSE', ?, ?, 0, 1, ?, ?, 0, 'SYNCED', 0)
                """, arrayOf(id, name, id, color, System.currentTimeMillis(), System.currentTimeMillis()))
            }
            
            incomeCategories.forEach { (id, name, color) ->
                db.execSQL("""
                    INSERT OR IGNORE INTO categories (id, name, type, icon_id, color, sort_order, is_default, created_at, updated_at, is_deleted, sync_status, server_version) 
                    VALUES (?, ?, 'INCOME', ?, ?, 0, 1, ?, ?, 0, 'SYNCED', 0)
                """, arrayOf(id, name, id, color, System.currentTimeMillis(), System.currentTimeMillis()))
            }
        }

        private fun insertDefaultIcons(db: SupportSQLiteDatabase) {
            // Material Design Icons
            val icons = listOf(
                Triple("ic_food", "餐厅", "restaurant"),
                Triple("ic_transport", "交通", "directions_car"),
                Triple("ic_shopping", "购物", "shopping_bag"),
                Triple("ic_entertainment", "娱乐", "movie"),
                Triple("ic_housing", "住房", "home"),
                Triple("ic_medical", "医疗", "local_hospital"),
                Triple("ic_education", "教育", "school"),
                Triple("ic_travel", "旅行", "flight"),
                Triple("ic_social", "社交", "people"),
                Triple("ic_salary", "工资", "account_balance"),
                Triple("ic_investment", "投资", "trending_up"),
                Triple("ic_wallet", "钱包", "account_balance_wallet"),
                Triple("ic_credit_card", "信用卡", "credit_card"),
                Triple("ic_bank", "银行", "account_balance"),
                Triple("ic_cash", "现金", "payments"),
                Triple("ic_alipay", "支付宝", "account_balance_wallet"),
                Triple("ic_wechat", "微信", "chat"),
                Triple("ic_tag", "标签", "label"),
                Triple("ic_category", "分类", "category"),
                Triple("ic_chart", "图表", "bar_chart")
            )
            
            icons.forEach { (id, name, value) ->
                db.execSQL("""
                    INSERT OR IGNORE INTO icon_library (id, name, icon_type, icon_value, category, is_system, is_visible, created_at, updated_at, is_deleted, sync_status, server_version) 
                    VALUES (?, ?, 'MATERIAL', ?, 'GENERAL', 1, 1, ?, ?, 0, 'SYNCED', 0)
                """, arrayOf(id, name, value, System.currentTimeMillis(), System.currentTimeMillis()))
            }
        }
    }
}

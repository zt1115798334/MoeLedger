package com.moeteam.moeledger.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.moeteam.moeledger.database.converter.Converters
import com.moeteam.moeledger.database.dao.AccountDao
import com.moeteam.moeledger.database.dao.AlipayImportDao
import com.moeteam.moeledger.database.dao.AiAnalysisDao
import com.moeteam.moeledger.database.dao.AttachmentDao
import com.moeteam.moeledger.database.dao.BudgetDao
import com.moeteam.moeledger.database.dao.CategoryDao
import com.moeteam.moeledger.database.dao.GiteeSyncDao
import com.moeteam.moeledger.database.dao.GithubSyncDao
import com.moeteam.moeledger.database.dao.IconLibraryDao
import com.moeteam.moeledger.database.dao.LoanDao
import com.moeteam.moeledger.database.dao.PdfReportDao
import com.moeteam.moeledger.database.dao.RepaymentDao
import com.moeteam.moeledger.database.dao.TagDao
import com.moeteam.moeledger.database.dao.TransactionDao
import com.moeteam.moeledger.database.dao.TransactionTagDao
import com.moeteam.moeledger.database.dao.WechatImportDao
import com.moeteam.moeledger.database.entity.AccountEntity
import com.moeteam.moeledger.database.entity.AlipayImportEntity
import com.moeteam.moeledger.database.entity.AiAnalysisEntity
import com.moeteam.moeledger.database.entity.AttachmentEntity
import com.moeteam.moeledger.database.entity.BudgetEntity
import com.moeteam.moeledger.database.entity.CategoryEntity
import com.moeteam.moeledger.database.entity.GiteeSyncEntity
import com.moeteam.moeledger.database.entity.GithubSyncEntity
import com.moeteam.moeledger.database.entity.IconLibraryEntity
import com.moeteam.moeledger.database.entity.LoanEntity
import com.moeteam.moeledger.database.entity.PdfReportEntity
import com.moeteam.moeledger.database.entity.RepaymentEntity
import com.moeteam.moeledger.database.entity.TagEntity
import com.moeteam.moeledger.database.entity.TransactionEntity
import com.moeteam.moeledger.database.entity.TransactionTagEntity
import com.moeteam.moeledger.database.entity.WechatImportEntity

/**
 * MoeLedger Room Database
 *
 * 包含 19 个实体表:
 * 1. accounts - 账户
 * 2. transactions - 交易记录 (收入/支出/转账/借贷/还款)
 * 3. loans - 借贷记录
 * 4. repayments - 还款记录
 * 5. categories - 分类
 * 6. tags - 标签
 * 7. transaction_tags - 交易-标签关联
 * 8. icon_library - 图标库
 * 9. budgets - 预算
 * 10. attachments - 附件
 * 11. wechat_imports - 微信导入
 * 12. alipay_imports - 支付宝导入
 * 13. ai_analysis_records - AI分析
 * 14. pdf_reports - PDF报告
 * 15. github_sync_records - GitHub同步
 * 16. gitee_sync_records - Gitee同步
 */
@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        LoanEntity::class,
        RepaymentEntity::class,
        CategoryEntity::class,
        TagEntity::class,
        TransactionTagEntity::class,
        IconLibraryEntity::class,
        BudgetEntity::class,
        AttachmentEntity::class,
        WechatImportEntity::class,
        AlipayImportEntity::class,
        AiAnalysisEntity::class,
        PdfReportEntity::class,
        GithubSyncEntity::class,
        GiteeSyncEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MoeDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun loanDao(): LoanDao
    abstract fun repaymentDao(): RepaymentDao
    abstract fun categoryDao(): CategoryDao
    abstract fun tagDao(): TagDao
    abstract fun transactionTagDao(): TransactionTagDao
    abstract fun iconLibraryDao(): IconLibraryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun wechatImportDao(): WechatImportDao
    abstract fun alipayImportDao(): AlipayImportDao
    abstract fun aiAnalysisDao(): AiAnalysisDao
    abstract fun pdfReportDao(): PdfReportDao
    abstract fun githubSyncDao(): GithubSyncDao
    abstract fun giteeSyncDao(): GiteeSyncDao

    companion object {
        const val DATABASE_NAME = "moeledger.db"
    }
}

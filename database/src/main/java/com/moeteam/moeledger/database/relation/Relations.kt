package com.moeteam.moeledger.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.moeteam.moeledger.database.entity.AccountEntity
import com.moeteam.moeledger.database.entity.AttachmentEntity
import com.moeteam.moeledger.database.entity.CategoryEntity
import com.moeteam.moeledger.database.entity.LoanEntity
import com.moeteam.moeledger.database.entity.RepaymentEntity
import com.moeteam.moeledger.database.entity.TagEntity
import com.moeteam.moeledger.database.entity.TransactionEntity
import com.moeteam.moeledger.database.entity.TransactionTagEntity

/**
 * Room Relations 定义
 * 定义实体之间的关联关系，用于复杂查询
 */

// ==========================================
// 交易记录 + 账户 + 分类 + 标签
// ==========================================

data class TransactionWithDetails(
    @Embedded val transaction: TransactionEntity,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,

    @Relation(
        parentColumn = "to_account_id",
        entityColumn = "id"
    )
    val toAccount: AccountEntity?,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = androidx.room.Junction(
            value = TransactionTagEntity::class,
            parentColumn = "transaction_id",
            entityColumn = "tag_id"
        )
    )
    val tags: List<TagEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "transaction_id"
    )
    val attachments: List<AttachmentEntity>
)

// ==========================================
// 交易记录 + 账户
// ==========================================

data class TransactionWithAccount(
    @Embedded val transaction: TransactionEntity,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,

    @Relation(
        parentColumn = "to_account_id",
        entityColumn = "id"
    )
    val toAccount: AccountEntity?
)

// ==========================================
// 交易记录 + 分类
// ==========================================

data class TransactionWithCategory(
    @Embedded val transaction: TransactionEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity?
)

// ==========================================
// 交易记录 + 标签
// ==========================================

data class TransactionWithTags(
    @Embedded val transaction: TransactionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = androidx.room.Junction(
            value = TransactionTagEntity::class,
            parentColumn = "transaction_id",
            entityColumn = "tag_id"
        )
    )
    val tags: List<TagEntity>
)

// ==========================================
// 分类 + 子分类
// ==========================================

data class CategoryWithChildren(
    @Embedded val category: CategoryEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "parent_id"
    )
    val children: List<CategoryEntity>
)

// ==========================================
// 分类 + 图标
// ==========================================

data class CategoryWithIcon(
    @Embedded val category: CategoryEntity,

    @Relation(
        parentColumn = "icon_id",
        entityColumn = "id"
    )
    val icon: IconLibraryEntity?
)

// ==========================================
// 借贷记录 + 还款记录
// ==========================================

data class LoanWithRepayments(
    @Embedded val loan: LoanEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "loan_id"
    )
    val repayments: List<RepaymentEntity>,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?
)

// ==========================================
// 借贷记录 + 关联交易
// ==========================================

data class LoanWithTransactions(
    @Embedded val loan: LoanEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "loan_id"
    )
    val transactions: List<TransactionEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "loan_id"
    )
    val repayments: List<RepaymentEntity>
)

// ==========================================
// 预算 + 分类
// ==========================================

data class BudgetWithCategory(
    @Embedded val budget: BudgetEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity?
)

// ==========================================
// 账户 + 交易统计
// ==========================================

data class AccountWithTransactions(
    @Embedded val account: AccountEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "account_id"
    )
    val transactions: List<TransactionEntity>
)

// ==========================================
// 账户 + 借贷
// ==========================================

data class AccountWithLoans(
    @Embedded val account: AccountEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "account_id"
    )
    val loans: List<LoanEntity>
)

// ==========================================
// 附件 + 交易
// ==========================================

data class AttachmentWithTransaction(
    @Embedded val attachment: AttachmentEntity,

    @Relation(
        parentColumn = "transaction_id",
        entityColumn = "id"
    )
    val transaction: TransactionEntity?
)

// ==========================================
// 标签 + 使用统计
// ==========================================

data class TagWithUsage(
    @Embedded val tag: TagEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "tag_id",
        associateBy = androidx.room.Junction(
            value = TransactionTagEntity::class,
            parentColumn = "tag_id",
            entityColumn = "transaction_id"
        )
    )
    val transactions: List<TransactionEntity>
)

// ==========================================
// 微信导入 + 关联交易
// ==========================================

data class WechatImportWithTransactions(
    @Embedded val import: WechatImportEntity,

    // 通过 file_hash 关联 (简化处理)
    val relatedTransactions: List<TransactionEntity> = emptyList()
)

// ==========================================
// 支付宝导入 + 关联交易
// ==========================================

data class AlipayImportWithTransactions(
    @Embedded val import: AlipayImportEntity,

    val relatedTransactions: List<TransactionEntity> = emptyList()
)

// ==========================================
// AI分析 + 交易数据快照
// ==========================================

data class AiAnalysisWithSnapshot(
    @Embedded val analysis: AiAnalysisEntity,

    // 分析时的数据快照 (通过 JSON 存储)
    val snapshotTransactions: List<TransactionEntity> = emptyList()
)

// ==========================================
// 同步记录 + 相关实体
// ==========================================

data class GithubSyncWithDetails(
    @Embedded val sync: GithubSyncEntity,

    // 同步的交易记录数
    val transactionCount: Int = 0,

    val lastSyncTransactions: List<TransactionEntity> = emptyList()
)

data class GiteeSyncWithDetails(
    @Embedded val sync: GiteeSyncEntity,

    val transactionCount: Int = 0,

    val lastSyncTransactions: List<TransactionEntity> = emptyList()
)

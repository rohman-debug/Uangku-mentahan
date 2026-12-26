package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class FinanceRepository(private val dao: FinanceDao) {

    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAllTransactions()

    val initialBalance: Flow<Long> = dao.observeSetting(SettingEntity.KEY_INITIAL_BALANCE)
        .map { it ?: 0L }

    suspend fun insertTransaction(entity: TransactionEntity): Long =
        dao.insertTransaction(entity)

    suspend fun updateTransaction(entity: TransactionEntity) =
        dao.updateTransaction(entity)

    suspend fun deleteTransaction(entity: TransactionEntity) =
        dao.deleteTransaction(entity)

    suspend fun setInitialBalance(amount: Long) =
        dao.upsertSetting(SettingEntity(SettingEntity.KEY_INITIAL_BALANCE, amount.coerceAtLeast(0L)))

    suspend fun resetAllData() = dao.resetAllData()

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val transactions = dao.getAllTransactionsOnce()
        val initialBalance = dao.getSettingOnce(SettingEntity.KEY_INITIAL_BALANCE) ?: 0L

        val root = JSONObject().apply {
            put("app", BACKUP_APP_ID)
            put("version", BACKUP_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("initialBalance", initialBalance)
            val txArray = JSONArray()
            for (tx in transactions) {
                txArray.put(
                    JSONObject().apply {
                        put("title", tx.title)
                        put("category", tx.category)
                        put("dateMillis", tx.dateMillis)
                        put("income", tx.income)
                        put("expense", tx.expense)
                        put("createdAt", tx.createdAt)
                        put("updatedAt", tx.updatedAt)
                    }
                )
            }
            put("transactions", txArray)
        }
        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String, replaceExisting: Boolean): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val root = JSONObject(jsonString)
                val appId = root.optString("app", "")
                if (appId.isNotEmpty() && appId != BACKUP_APP_ID) {
                    throw IllegalArgumentException("Format file backup tidak sesuai untuk aplikasi ini.")
                }

                val txArray = root.optJSONArray("transactions")
                    ?: throw IllegalArgumentException("File backup tidak memiliki daftar transaksi.")

                val importedBalance = root.optLong("initialBalance", 0L).coerceAtLeast(0L)
                val parsed = mutableListOf<TransactionEntity>()
                val now = System.currentTimeMillis()

                for (i in 0 until txArray.length()) {
                    val obj = txArray.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    val category = obj.optString("category", com.example.model.FinanceCategories.all.first().name)
                        .trim().ifEmpty { com.example.model.FinanceCategories.all.first().name }
                    val dateMillis = obj.optLong("dateMillis", now).takeIf { it > 0L } ?: now
                    val income = obj.optLong("income", 0L).coerceAtLeast(0L)
                    val expense = obj.optLong("expense", 0L).coerceAtLeast(0L)
                    if (income == 0L && expense == 0L) continue
                    val createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now
                    val updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now

                    parsed.add(
                        TransactionEntity(
                            id = 0,
                            title = title.take(120),
                            category = category.take(40),
                            dateMillis = dateMillis,
                            income = income,
                            expense = expense,
                            createdAt = createdAt,
                            updatedAt = updatedAt
                        )
                    )
                }

                if (replaceExisting) {
                    dao.replaceAllData(parsed, importedBalance)
                } else {
                    if (parsed.isNotEmpty()) {
                        dao.insertAllTransactions(parsed)
                    }
                    if (root.has("initialBalance") && importedBalance > 0L) {
                        val current = dao.getSettingOnce(SettingEntity.KEY_INITIAL_BALANCE) ?: 0L
                        if (current == 0L) {
                            dao.upsertSetting(
                                SettingEntity(SettingEntity.KEY_INITIAL_BALANCE, importedBalance)
                            )
                        }
                    }
                }
                parsed.size
            }
        }

    companion object {
        const val BACKUP_APP_ID = "keuangan_by_rohman"
        const val BACKUP_VERSION = 1
    }
}

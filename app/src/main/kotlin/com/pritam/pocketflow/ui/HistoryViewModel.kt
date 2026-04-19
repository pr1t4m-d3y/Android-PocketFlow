package com.pritam.pocketflow.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pritam.pocketflow.data.TransactionDao
import com.pritam.pocketflow.data.TransactionEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * UI Model for Transaction including the 'canEdit' flag.
 */
data class TransactionUiModel(
    val transaction: TransactionEntity,
    val canEdit: Boolean
)

class HistoryViewModel(private val transactionDao: TransactionDao) : ViewModel() {

    // 7-Day Edit Window Logic
    val transactions: StateFlow<List<TransactionUiModel>> = transactionDao.getAllTransactions()
        .map { list ->
            list.map { tx ->
                val txInstant = tx.date.toInstant()
                val now = Instant.now()
                val daysPassed = ChronoUnit.DAYS.between(txInstant, now)
                
                TransactionUiModel(
                    transaction = tx,
                    canEdit = daysPassed < 7
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            // Re-verify edit window before saving
            val txInstant = tx.date.toInstant()
            if (ChronoUnit.DAYS.between(txInstant, Instant.now()) < 7) {
                transactionDao.updateTransaction(tx)
            }
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            // Re-verify edit window before deletion
            val txInstant = tx.date.toInstant()
            if (ChronoUnit.DAYS.between(txInstant, Instant.now()) < 7) {
                transactionDao.deleteTransaction(tx)
            }
        }
    }
}

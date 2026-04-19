package com.pritam.pocketflow.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pritam.pocketflow.data.TransactionDao
import com.pritam.pocketflow.data.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal

class HomeViewModel(private val transactionDao: TransactionDao) : ViewModel() {

    // Balance observation from Room
    val balance: StateFlow<BigDecimal> = transactionDao.observeBalance()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BigDecimal.ZERO
        )

    private val _isExpanded = MutableStateFlow(false)
    val isExpanded: StateFlow<Boolean> = _isExpanded.asStateFlow()

    private val _inputAmount = MutableStateFlow("")
    val inputAmount: StateFlow<String> = _inputAmount.asStateFlow()

    private val _isCredit = MutableStateFlow(false)
    val isCredit: StateFlow<Boolean> = _isCredit.asStateFlow()

    fun onAmountChange(newAmount: String) {
        _inputAmount.value = newAmount
    }

    fun toggleType(isCredit: Boolean) {
        _isCredit.value = isCredit
    }

    fun startLogging() {
        _isExpanded.value = true
    }

    fun cancelLogging() {
        _isExpanded.value = false
        _inputAmount.value = ""
    }

    fun saveTransaction(category: String, note: String) {
        val amount = _inputAmount.value.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (amount == BigDecimal.ZERO) return

        viewModelScope.launch {
            val tx = TransactionEntity(
                category = category,
                amount = amount,
                isCredit = _isCredit.value,
                note = note
            )
            transactionDao.insertTransaction(tx)
            
            // Success - Reset
            _isExpanded.value = false
            _inputAmount.value = ""
        }
    }
}

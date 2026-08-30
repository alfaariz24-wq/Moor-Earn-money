package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ScratchCardEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserWalletEntity
import com.example.data.local.entity.WithdrawalEntity
import com.example.data.model.ScratchCardTier
import com.example.data.model.WithdrawalMethod
import com.example.data.repository.ScratchEarnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedCardId: Long? = null,
    val activeTaskModal: TaskEntity? = null,
    val showSpinDialog: Boolean = false,
    val showReferralDialog: Boolean = false,
    val showBuyCardsDialog: Boolean = false,
    val showProfileDialog: Boolean = false,
    val isRegistering: Boolean = false,
    val celebrationActive: Boolean = false,
    val toastMessage: String? = null,
    val isSubmittingWithdrawal: Boolean = false,
    val lastWithdrawalSuccess: WithdrawalEntity? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScratchEarnRepository

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = ScratchEarnRepository(database)
        viewModelScope.launch {
            repository.initializeIfEmpty()
        }
    }

    val walletState: StateFlow<UserWalletEntity?> = repository.walletFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeCardsState: StateFlow<List<ScratchCardEntity>> = repository.activeCardsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scratchedCardsState: StateFlow<List<ScratchCardEntity>> = repository.scratchedCardsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasksState: StateFlow<List<TaskEntity>> = repository.tasksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val withdrawalsState: StateFlow<List<WithdrawalEntity>> = repository.withdrawalsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactionsState: StateFlow<List<TransactionEntity>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectCard(cardId: Long) {
        _uiState.value = _uiState.value.copy(selectedCardId = cardId)
    }

    fun claimScratchReward(cardId: Long) {
        viewModelScope.launch {
            val updated = repository.claimScratchReward(cardId)
            if (updated != null) {
                _uiState.value = _uiState.value.copy(
                    celebrationActive = true,
                    toastMessage = "Won $${String.format("%.2f", updated.rewardAmount * updated.multiplier)}! 🎉"
                )
            }
        }
    }

    fun buyCard(tier: ScratchCardTier) {
        viewModelScope.launch {
            repository.buyScratchCard(tier).fold(
                onSuccess = { newCard ->
                    _uiState.value = _uiState.value.copy(
                        selectedCardId = newCard.id,
                        showBuyCardsDialog = false,
                        toastMessage = "Unlocked ${tier.title} Card!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun openTaskDialog(task: TaskEntity) {
        if (task.id == "task_invite_referral") {
            _uiState.value = _uiState.value.copy(showReferralDialog = true)
        } else {
            _uiState.value = _uiState.value.copy(activeTaskModal = task)
        }
    }

    fun closeTaskDialog() {
        _uiState.value = _uiState.value.copy(activeTaskModal = null)
    }

    fun completeTask(taskId: String) {
        viewModelScope.launch {
            repository.completeTask(taskId).fold(
                onSuccess = { task ->
                    _uiState.value = _uiState.value.copy(
                        celebrationActive = true,
                        toastMessage = "Task Done! +$${String.format("%.2f", task.dollarReward)} & ${task.ticketReward} Tickets 🎁"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun claimDailyStreak() {
        viewModelScope.launch {
            repository.claimDailyStreak().fold(
                onSuccess = { reward ->
                    _uiState.value = _uiState.value.copy(
                        celebrationActive = true,
                        toastMessage = "Streak Claimed! +$${String.format("%.2f", reward)} & Bonus Scratch Card! 🔥"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun openSpinDialog() {
        _uiState.value = _uiState.value.copy(showSpinDialog = true)
    }

    fun closeSpinDialog() {
        _uiState.value = _uiState.value.copy(showSpinDialog = false)
    }

    fun claimSpinReward(dollarVal: Double, ticketVal: Int, text: String) {
        viewModelScope.launch {
            repository.spinWheelReward(0, text, dollarVal, ticketVal)
            _uiState.value = _uiState.value.copy(
                celebrationActive = true,
                toastMessage = "Lucky Spin: $text! 🎡"
            )
        }
    }

    fun openReferralDialog() {
        _uiState.value = _uiState.value.copy(showReferralDialog = true)
    }

    fun closeReferralDialog() {
        _uiState.value = _uiState.value.copy(showReferralDialog = false)
    }

    fun redeemReferralCode(code: String) {
        viewModelScope.launch {
            repository.redeemReferralCode(code).fold(
                onSuccess = { reward ->
                    _uiState.value = _uiState.value.copy(
                        celebrationActive = true,
                        toastMessage = "Referral Bonus Applied! +$${String.format("%.2f", reward)} & Golden Card! 🎉"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun openBuyCardsDialog() {
        _uiState.value = _uiState.value.copy(showBuyCardsDialog = true)
    }

    fun closeBuyCardsDialog() {
        _uiState.value = _uiState.value.copy(showBuyCardsDialog = false)
    }

    fun submitWithdrawal(
        method: WithdrawalMethod,
        amount: Double,
        destinationAccount: String,
        accountName: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmittingWithdrawal = true)
            val result = repository.submitWithdrawal(method, amount, destinationAccount, accountName)
            _uiState.value = _uiState.value.copy(isSubmittingWithdrawal = false)

            result.fold(
                onSuccess = { withdrawal ->
                    _uiState.value = _uiState.value.copy(
                        celebrationActive = true,
                        lastWithdrawalSuccess = withdrawal,
                        toastMessage = "Withdrawal request of $${String.format("%.2f", amount)} submitted successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun dismissWithdrawalReceipt() {
        _uiState.value = _uiState.value.copy(lastWithdrawalSuccess = null)
    }

    fun clearCelebration() {
        _uiState.value = _uiState.value.copy(celebrationActive = false)
    }

    fun clearToast() {
        _uiState.value = _uiState.value.copy(toastMessage = null)
    }

    fun openProfileDialog() {
        _uiState.value = _uiState.value.copy(showProfileDialog = true)
    }

    fun closeProfileDialog() {
        _uiState.value = _uiState.value.copy(showProfileDialog = false)
    }

    fun registerUser(
        fullName: String,
        gmail: String,
        phoneNumber: String,
        countryCode: String,
        referralCode: String = ""
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRegistering = true)
            val result = repository.registerUser(fullName, gmail, phoneNumber, countryCode, referralCode)
            _uiState.value = _uiState.value.copy(isRegistering = false)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        celebrationActive = true,
                        toastMessage = "Welcome to Moor:Earn! $5.00 Bonus & 10 Tickets Credited! 🎁"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun loginUser(
        gmail: String,
        phoneNumber: String,
        countryCode: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRegistering = true)
            val result = repository.loginUser(gmail, phoneNumber, countryCode)
            _uiState.value = _uiState.value.copy(isRegistering = false)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Welcome back, ${it.fullName.ifBlank { "Earner" }}! 🚀"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun updateProfile(
        fullName: String,
        gmail: String,
        phoneNumber: String,
        countryCode: String
    ) {
        viewModelScope.launch {
            repository.updateProfile(fullName, gmail, phoneNumber, countryCode).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        showProfileDialog = false,
                        toastMessage = "Account profile updated successfully! ✅"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(toastMessage = error.message)
                }
            )
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            repository.logoutUser()
            _uiState.value = _uiState.value.copy(
                showProfileDialog = false,
                toastMessage = "Logged out successfully"
            )
        }
    }
}

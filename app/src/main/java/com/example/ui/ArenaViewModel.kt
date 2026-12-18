package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaRepository
import com.example.data.BannerEntity
import com.example.data.GameEntity
import com.example.data.GameRuleEntity
import com.example.data.MatchEntity
import com.example.data.MatchResultEntity
import com.example.data.RegistrationEntity
import com.example.data.TransactionEntity
import com.example.data.UserProfileEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ArenaTab {
    ARENA,
    MY_MATCHES,
    WALLET,
    PROFILE
}

data class ArenaUiState(
    val isLoading: Boolean = true,
    val user: UserProfileEntity? = null,
    val games: List<GameEntity> = emptyList(),
    val rules: List<GameRuleEntity> = emptyList(),
    val matches: List<MatchEntity> = emptyList(),
    val registrations: List<RegistrationEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val matchResults: List<MatchResultEntity> = emptyList(),
    val selectedGameId: String? = null,
    val selectedStatusFilter: String = "ALL",
    val selectedTxFilter: String = "ALL",
    val activeMatchId: String? = null,
    val activeRulesGameId: String? = null,
    val snackbarMessage: String? = null
) {
    val activeMatch: MatchEntity?
        get() = matches.firstOrNull { it.id == activeMatchId }

    val registeredMatchIds: Set<String>
        get() = registrations.map { it.matchId }.toSet()

    val filteredMatches: List<MatchEntity>
        get() = matches.filter { match ->
            val gameOk = selectedGameId == null || match.gameId == selectedGameId
            val statusOk = selectedStatusFilter == "ALL" || match.status == selectedStatusFilter
            gameOk && statusOk
        }

    val filteredTransactions: List<TransactionEntity>
        get() = when (selectedTxFilter) {
            "ENTRIES" -> transactions.filter { it.type == "ENTRY_FEE" || it.type == "REFUND" }
            "WINNINGS" -> transactions.filter { it.type == "PRIZE_WIN" }
            "DEPOSITS" -> transactions.filter { it.type == "DEPOSIT" || it.type == "REFERRAL_BONUS" || it.type == "WITHDRAWAL" }
            else -> transactions
        }
}

private data class FilterState(
    val selectedGameId: String? = null,
    val selectedStatusFilter: String = "ALL",
    val selectedTxFilter: String = "ALL",
    val activeMatchId: String? = null,
    val activeRulesGameId: String? = null,
    val snackbarMessage: String? = null,
    val seeded: Boolean = false
)

class ArenaViewModel(
    private val repository: ArenaRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())

    private val coreDataFlow = combine(
        repository.userProfile,
        repository.games,
        repository.rules,
        repository.matches,
        repository.registrations
    ) { user, games, rules, matches, regs ->
        CoreData(user, games, rules, matches, regs)
    }

    private val secondaryDataFlow = combine(
        repository.transactions,
        repository.banners,
        repository.matchResults
    ) { txs, banners, results ->
        SecondaryData(txs, banners, results)
    }

    val uiState: StateFlow<ArenaUiState> = combine(
        coreDataFlow,
        secondaryDataFlow,
        filterState
    ) { core, secondary, filters ->
        ArenaUiState(
            isLoading = !filters.seeded && core.user == null,
            user = core.user,
            games = core.games,
            rules = core.rules,
            matches = core.matches,
            registrations = core.registrations,
            transactions = secondary.transactions,
            banners = secondary.banners,
            matchResults = secondary.results,
            selectedGameId = filters.selectedGameId,
            selectedStatusFilter = filters.selectedStatusFilter,
            selectedTxFilter = filters.selectedTxFilter,
            activeMatchId = filters.activeMatchId,
            activeRulesGameId = filters.activeRulesGameId,
            snackbarMessage = filters.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArenaUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            filterState.value = filterState.value.copy(seeded = true)
        }
    }

    fun selectGameFilter(gameId: String?) {
        val current = filterState.value.selectedGameId
        filterState.value = filterState.value.copy(
            selectedGameId = if (current == gameId) null else gameId
        )
    }

    fun selectStatusFilter(status: String) {
        filterState.value = filterState.value.copy(selectedStatusFilter = status)
    }

    fun selectTxFilter(filter: String) {
        filterState.value = filterState.value.copy(selectedTxFilter = filter)
    }

    fun openMatchDetail(matchId: String?) {
        filterState.value = filterState.value.copy(activeMatchId = matchId)
    }

    fun openRulesForGame(gameId: String?) {
        filterState.value = filterState.value.copy(activeRulesGameId = gameId)
    }

    fun clearSnackbar() {
        filterState.value = filterState.value.copy(snackbarMessage = null)
    }

    private fun postMessage(message: String) {
        filterState.value = filterState.value.copy(snackbarMessage = message)
    }

    fun joinMatch(matchId: String, inGameName: String, inGameId: String) {
        viewModelScope.launch {
            repository.joinMatch(matchId, inGameName, inGameId)
                .onSuccess { reg ->
                    postMessage("Joined! Assigned Slot #${reg.slotNumber}")
                }
                .onFailure { err ->
                    postMessage(err.message ?: "Could not join match.")
                }
        }
    }

    fun cancelRegistration(matchId: String) {
        viewModelScope.launch {
            repository.cancelRegistration(matchId)
                .onSuccess { postMessage("Entry cancelled and entry fee refunded.") }
                .onFailure { err -> postMessage(err.message ?: "Unable to cancel entry.") }
        }
    }

    fun addCoins(amount: Int) {
        viewModelScope.launch {
            repository.addCoins(amount)
                .onSuccess { postMessage("+$amount Arena Coins added to wallet.") }
                .onFailure { err -> postMessage(err.message ?: "Top-up failed.") }
        }
    }

    fun redeemCoins(amount: Int) {
        viewModelScope.launch {
            repository.redeemCoins(amount)
                .onSuccess { postMessage("$amount Winnings Coins redeemed.") }
                .onFailure { err -> postMessage(err.message ?: "Redemption failed.") }
        }
    }

    fun updateProfile(username: String, inGameTag: String) {
        viewModelScope.launch {
            repository.updateProfile(username, inGameTag)
                .onSuccess { postMessage("Player profile updated.") }
                .onFailure { err -> postMessage(err.message ?: "Profile update failed.") }
        }
    }

    fun claimReferral(code: String) {
        viewModelScope.launch {
            repository.claimReferral(code)
                .onSuccess { bonus -> postMessage("Referral claimed! +$bonus Bonus Coins added.") }
                .onFailure { err -> postMessage(err.message ?: "Referral code failed.") }
        }
    }

    fun hostMatch(
        gameId: String,
        title: String,
        mode: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        perKillReward: Int,
        maxSlots: Int,
        startTimeLabel: String
    ) {
        viewModelScope.launch {
            repository.hostMatch(
                gameId = gameId,
                title = title,
                mode = mode,
                mapName = mapName,
                entryFee = entryFee,
                prizePool = prizePool,
                perKillReward = perKillReward,
                maxSlots = maxSlots,
                startTimeLabel = startTimeLabel
            )
                .onSuccess { match -> postMessage("Tournament '${match.title}' published!") }
                .onFailure { err -> postMessage(err.message ?: "Failed to create match.") }
        }
    }

    fun declareWinner(matchId: String, winnerName: String, kills: Int) {
        viewModelScope.launch {
            repository.declareMatchWinner(matchId, winnerName, kills)
                .onSuccess { postMessage("Result declared and rewards distributed.") }
                .onFailure { err -> postMessage(err.message ?: "Could not declare winner.") }
        }
    }

    private data class CoreData(
        val user: UserProfileEntity?,
        val games: List<GameEntity>,
        val rules: List<GameRuleEntity>,
        val matches: List<MatchEntity>,
        val registrations: List<RegistrationEntity>
    )

    private data class SecondaryData(
        val transactions: List<TransactionEntity>,
        val banners: List<BannerEntity>,
        val results: List<MatchResultEntity>
    )

    companion object {
        fun factory(repository: ArenaRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ArenaViewModel(repository) as T
                }
            }
    }
}

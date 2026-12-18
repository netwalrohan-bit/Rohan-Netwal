package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val inGameTag: String,
    val walletBalance: Int,
    val winningsBalance: Int,
    val bonusBalance: Int,
    val matchesPlayed: Int,
    val winsCount: Int,
    val totalEarned: Int,
    val kycVerified: Boolean,
    val referralClaimed: Boolean
) {
    val totalCoins: Int
        get() = walletBalance + winningsBalance + bonusBalance
}

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: String,
    val name: String,
    val genre: String,
    val activePlayersLabel: String,
    val drawableKey: String
)

@Entity(tableName = "game_rules")
data class GameRuleEntity(
    @PrimaryKey val id: String,
    val gameId: String,
    val modeTitle: String,
    val scoringSummary: String,
    val rulesText: String
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: String,
    val gameId: String,
    val gameName: String,
    val title: String,
    val mode: String,
    val mapName: String,
    val entryFee: Int,
    val prizePool: Int,
    val perKillReward: Int,
    val maxSlots: Int,
    val filledSlots: Int,
    val startTimeLabel: String,
    val status: String,
    val roomId: String,
    val roomPassword: String,
    val createdAtMillis: Long
)

@Entity(tableName = "registrations")
data class RegistrationEntity(
    @PrimaryKey val id: String,
    val matchId: String,
    val userId: String,
    val inGameName: String,
    val inGameId: String,
    val slotNumber: Int,
    val registeredAtMillis: Long
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String,
    val title: String,
    val amount: Int,
    val createdAtMillis: Long
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val linkedGameId: String
)

@Entity(tableName = "match_results")
data class MatchResultEntity(
    @PrimaryKey val id: String,
    val matchId: String,
    val matchTitle: String,
    val gameName: String,
    val winnerName: String,
    val rank: Int,
    val kills: Int,
    val prizeAwarded: Int,
    val declaredAtMillis: Long
)

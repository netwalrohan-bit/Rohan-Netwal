package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ArenaDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserOnce(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Query("SELECT * FROM games ORDER BY name ASC")
    fun observeGames(): Flow<List<GameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameEntity>)

    @Query("SELECT * FROM game_rules WHERE gameId = :gameId")
    fun observeRulesForGame(gameId: String): Flow<List<GameRuleEntity>>

    @Query("SELECT * FROM game_rules")
    fun observeAllRules(): Flow<List<GameRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<GameRuleEntity>)

    @Query("SELECT * FROM matches ORDER BY CASE status WHEN 'LIVE' THEN 0 WHEN 'UPCOMING' THEN 1 ELSE 2 END, createdAtMillis DESC")
    fun observeMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId LIMIT 1")
    suspend fun getMatchOnce(matchId: String): MatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatch(match: MatchEntity)

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Query("SELECT * FROM registrations WHERE userId = :userId ORDER BY registeredAtMillis DESC")
    fun observeRegistrations(userId: String): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE matchId = :matchId AND userId = :userId LIMIT 1")
    suspend fun getRegistrationOnce(matchId: String, userId: String): RegistrationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: RegistrationEntity)

    @Query("DELETE FROM registrations WHERE id = :registrationId")
    suspend fun deleteRegistrationById(registrationId: String)

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeTransactions(userId: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM banners")
    fun observeBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanners(banners: List<BannerEntity>)

    @Query("SELECT * FROM match_results ORDER BY declaredAtMillis DESC, rank ASC")
    fun observeMatchResults(): Flow<List<MatchResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchResults(results: List<MatchResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchResult(result: MatchResultEntity)

    @Query("SELECT COUNT(*) FROM games")
    suspend fun countGames(): Int
}

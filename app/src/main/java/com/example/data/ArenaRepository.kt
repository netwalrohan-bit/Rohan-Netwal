package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ArenaRepository(
    private val database: ArenaDatabase,
    private val dao: ArenaDao = database.arenaDao()
) {
    companion object {
        const val LOCAL_USER_ID = "player_local_01"
    }

    val userProfile: Flow<UserProfileEntity?> = dao.observeUser(LOCAL_USER_ID)
    val games: Flow<List<GameEntity>> = dao.observeGames()
    val rules: Flow<List<GameRuleEntity>> = dao.observeAllRules()
    val matches: Flow<List<MatchEntity>> = dao.observeMatches()
    val registrations: Flow<List<RegistrationEntity>> = dao.observeRegistrations(LOCAL_USER_ID)
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions(LOCAL_USER_ID)
    val banners: Flow<List<BannerEntity>> = dao.observeBanners()
    val matchResults: Flow<List<MatchResultEntity>> = dao.observeMatchResults()

    suspend fun ensureSeeded() {
        if (dao.countGames() > 0) return

        val now = System.currentTimeMillis()
        dao.upsertUser(
            UserProfileEntity(
                id = LOCAL_USER_ID,
                username = "StrikerX",
                email = "player@apexarena.local",
                inGameTag = "STRIKER#9042",
                walletBalance = 850,
                winningsBalance = 350,
                bonusBalance = 150,
                matchesPlayed = 14,
                winsCount = 4,
                totalEarned = 2400,
                kycVerified = true,
                referralClaimed = false
            )
        )

        val seedGames = listOf(
            GameEntity(
                id = "game_br",
                name = "Vanguard Royale",
                genre = "Battle Royale",
                activePlayersLabel = "1.4k in lobby",
                drawableKey = "battle_royale"
            ),
            GameEntity(
                id = "game_fps",
                name = "Valor Strike",
                genre = "Tactical FPS",
                activePlayersLabel = "920 in lobby",
                drawableKey = "tactical_fps"
            ),
            GameEntity(
                id = "game_clash",
                name = "Aether Coliseum",
                genre = "Arena Strategy",
                activePlayersLabel = "680 in lobby",
                drawableKey = "arena_clash"
            )
        )
        dao.insertGames(seedGames)

        dao.insertRules(
            listOf(
                GameRuleEntity(
                    id = "rule_br_squad",
                    gameId = "game_br",
                    modeTitle = "Squad & Solo Classic",
                    scoringSummary = "15 pts/kill • 100 pts Booyah/Win",
                    rulesText = "1. Join the custom lobby 10 minutes prior to start.\n2. Emulators and third-party overlays are strictly prohibited.\n3. Teaming with rival squads results in instant disqualification.\n4. Room ID & Password unlock automatically upon registration."
                ),
                GameRuleEntity(
                    id = "rule_fps_5v5",
                    gameId = "game_fps",
                    modeTitle = "5v5 Search & Destroy",
                    scoringSummary = "First to 13 rounds • Overtime enabled",
                    rulesText = "1. Standard competitive economy & 100-second round timer.\n2. Map veto completes 5 minutes before lock-in.\n3. Voice comms remain open inside team channel only.\n4. Match screenshots must be saved for dispute review."
                ),
                GameRuleEntity(
                    id = "rule_clash_1v1",
                    gameId = "game_clash",
                    modeTitle = "1v1 Draft Duel",
                    scoringSummary = "Best of 3 • Tournament Standard Cap",
                    rulesText = "1. All cards capped at Level 11 tournament standard.\n2. 2-minute sudden death tiebreaker active.\n3. Disconnects within the first 20 seconds do not reset.\n4. Winners receive automated coin payouts upon result declaration."
                )
            )
        )

        dao.insertBanners(
            listOf(
                BannerEntity(
                    id = "banner_1",
                    tag = "CHAMPIONSHIP SERIES",
                    title = "Obsidian Major Cup",
                    subtitle = "10,000 Coin Prize Pool • Live Qualifier Open",
                    ctaLabel = "Explore Lobby",
                    linkedGameId = "game_br"
                ),
                BannerEntity(
                    id = "banner_2",
                    tag = "TACTICAL SHOWDOWN",
                    title = "Cyber Visor 5v5 Open",
                    subtitle = "Instant Room Access • Zero Lag Dedicated",
                    ctaLabel = "View Matches",
                    linkedGameId = "game_fps"
                ),
                BannerEntity(
                    id = "banner_3",
                    tag = "WEEKEND BLITZ",
                    title = "Crystal Monolith Blitz",
                    subtitle = "Fast 1v1 Brackets • Instant Coin Payouts",
                    ctaLabel = "Join Blitz",
                    linkedGameId = "game_clash"
                )
            )
        )

        val seedMatches = listOf(
            MatchEntity(
                id = "match_101",
                gameId = "game_br",
                gameName = "Vanguard Royale",
                title = "Neon Skyline Squad Cup #14",
                mode = "Squad",
                mapName = "Erangel Prime",
                entryFee = 100,
                prizePool = 4500,
                perKillReward = 40,
                maxSlots = 100,
                filledSlots = 86,
                startTimeLabel = "LIVE NOW",
                status = "LIVE",
                roomId = "8841209",
                roomPassword = "APEX99",
                createdAtMillis = now - 100_000
            ),
            MatchEntity(
                id = "match_102",
                gameId = "game_fps",
                gameName = "Valor Strike",
                title = "Cyber Grid 5v5 Scrim",
                mode = "5v5",
                mapName = "Ascent Sector",
                entryFee = 150,
                prizePool = 3000,
                perKillReward = 25,
                maxSlots = 10,
                filledSlots = 7,
                startTimeLabel = "Today, 8:30 PM",
                status = "UPCOMING",
                roomId = "5520914",
                roomPassword = "GRID55",
                createdAtMillis = now - 200_000
            ),
            MatchEntity(
                id = "match_103",
                gameId = "game_br",
                gameName = "Vanguard Royale",
                title = "Midnight Solo Rush",
                mode = "Solo",
                mapName = "Sanhok Dusk",
                entryFee = 50,
                prizePool = 2000,
                perKillReward = 30,
                maxSlots = 64,
                filledSlots = 48,
                startTimeLabel = "Today, 10:00 PM",
                status = "UPCOMING",
                roomId = "4410982",
                roomPassword = "RUSH26",
                createdAtMillis = now - 300_000
            ),
            MatchEntity(
                id = "match_104",
                gameId = "game_clash",
                gameName = "Aether Coliseum",
                title = "Crystal Monolith 1v1 Bracket",
                mode = "1v1",
                mapName = "Rune Arena",
                entryFee = 75,
                prizePool = 1500,
                perKillReward = 0,
                maxSlots = 32,
                filledSlots = 21,
                startTimeLabel = "Tomorrow, 6:00 PM",
                status = "UPCOMING",
                roomId = "7741230",
                roomPassword = "RUNE11",
                createdAtMillis = now - 400_000
            ),
            MatchEntity(
                id = "match_105",
                gameId = "game_fps",
                gameName = "Valor Strike",
                title = "Obsidian Invitational Qualifier",
                mode = "Duo",
                mapName = "Bind Terminal",
                entryFee = 120,
                prizePool = 3600,
                perKillReward = 35,
                maxSlots = 40,
                filledSlots = 40,
                startTimeLabel = "Completed",
                status = "COMPLETED",
                roomId = "3319002",
                roomPassword = "DONE01",
                createdAtMillis = now - 900_000
            )
        )
        dao.insertMatches(seedMatches)

        dao.insertRegistration(
            RegistrationEntity(
                id = "reg_seed_1",
                matchId = "match_101",
                userId = LOCAL_USER_ID,
                inGameName = "StrikerX",
                inGameId = "STRIKER#9042",
                slotNumber = 42,
                registeredAtMillis = now - 500_000
            )
        )

        dao.insertTransactions(
            listOf(
                TransactionEntity(
                    id = "tx_1",
                    userId = LOCAL_USER_ID,
                    type = "PRIZE_WIN",
                    title = "2nd Place • Obsidian Qualifier",
                    amount = 650,
                    createdAtMillis = now - 800_000
                ),
                TransactionEntity(
                    id = "tx_2",
                    userId = LOCAL_USER_ID,
                    type = "ENTRY_FEE",
                    title = "Entry • Neon Skyline Squad Cup #14",
                    amount = -100,
                    createdAtMillis = now - 500_000
                ),
                TransactionEntity(
                    id = "tx_3",
                    userId = LOCAL_USER_ID,
                    type = "DEPOSIT",
                    title = "Arena Coin Pack Top-Up",
                    amount = 500,
                    createdAtMillis = now - 1_200_000
                )
            )
        )

        dao.insertMatchResults(
            listOf(
                MatchResultEntity(
                    id = "res_1",
                    matchId = "match_105",
                    matchTitle = "Obsidian Invitational Qualifier",
                    gameName = "Valor Strike",
                    winnerName = "PhantomViper",
                    rank = 1,
                    kills = 19,
                    prizeAwarded = 1800,
                    declaredAtMillis = now - 820_000
                ),
                MatchResultEntity(
                    id = "res_2",
                    matchId = "match_105",
                    matchTitle = "Obsidian Invitational Qualifier",
                    gameName = "Valor Strike",
                    winnerName = "StrikerX",
                    rank = 2,
                    kills = 14,
                    prizeAwarded = 650,
                    declaredAtMillis = now - 820_000
                ),
                MatchResultEntity(
                    id = "res_3",
                    matchId = "match_105",
                    matchTitle = "Obsidian Invitational Qualifier",
                    gameName = "Valor Strike",
                    winnerName = "KiraZero",
                    rank = 3,
                    kills = 11,
                    prizeAwarded = 400,
                    declaredAtMillis = now - 820_000
                )
            )
        )
    }

    suspend fun joinMatch(
        matchId: String,
        inGameName: String,
        inGameId: String
    ): Result<RegistrationEntity> {
        val cleanName = inGameName.trim()
        val cleanId = inGameId.trim()
        if (cleanName.isEmpty() || cleanId.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your in-game name and ID."))
        }

        return runCatching {
            database.withTransaction {
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                val match = dao.getMatchOnce(matchId)
                    ?: throw IllegalStateException("Match not found.")
                if (match.status == "COMPLETED") {
                    throw IllegalStateException("This tournament has already ended.")
                }
                if (match.filledSlots >= match.maxSlots) {
                    throw IllegalStateException("All slots are full.")
                }
                val existing = dao.getRegistrationOnce(matchId, LOCAL_USER_ID)
                if (existing != null) {
                    throw IllegalStateException("You are already registered for this match.")
                }
                if (user.totalCoins < match.entryFee) {
                    throw IllegalStateException("Insufficient Arena Coins. Need ${match.entryFee} coins.")
                }

                // Deduct entry fee across bonus -> deposit -> winnings
                var remainingFee = match.entryFee
                val bonusUsed = minOf(user.bonusBalance, remainingFee)
                remainingFee -= bonusUsed
                val walletUsed = minOf(user.walletBalance, remainingFee)
                remainingFee -= walletUsed
                val winningsUsed = remainingFee

                val updatedUser = user.copy(
                    bonusBalance = user.bonusBalance - bonusUsed,
                    walletBalance = user.walletBalance - walletUsed,
                    winningsBalance = user.winningsBalance - winningsUsed,
                    matchesPlayed = user.matchesPlayed + 1
                )
                dao.upsertUser(updatedUser)

                val slotNumber = match.filledSlots + 1
                dao.updateMatch(match.copy(filledSlots = slotNumber))

                val now = System.currentTimeMillis()
                val registration = RegistrationEntity(
                    id = "reg_${UUID.randomUUID().toString().take(8)}",
                    matchId = matchId,
                    userId = LOCAL_USER_ID,
                    inGameName = cleanName,
                    inGameId = cleanId,
                    slotNumber = slotNumber,
                    registeredAtMillis = now
                )
                dao.insertRegistration(registration)

                if (match.entryFee > 0) {
                    dao.insertTransaction(
                        TransactionEntity(
                            id = "tx_${UUID.randomUUID().toString().take(8)}",
                            userId = LOCAL_USER_ID,
                            type = "ENTRY_FEE",
                            title = "Entry • ${match.title}",
                            amount = -match.entryFee,
                            createdAtMillis = now
                        )
                    )
                }
                registration
            }
        }
    }

    suspend fun cancelRegistration(matchId: String): Result<Unit> {
        return runCatching {
            database.withTransaction {
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                val match = dao.getMatchOnce(matchId)
                    ?: throw IllegalStateException("Match not found.")
                val reg = dao.getRegistrationOnce(matchId, LOCAL_USER_ID)
                    ?: throw IllegalStateException("Registration not found.")

                if (match.status == "COMPLETED") {
                    throw IllegalStateException("Cannot cancel a completed match.")
                }

                dao.deleteRegistrationById(reg.id)
                dao.updateMatch(match.copy(filledSlots = (match.filledSlots - 1).coerceAtLeast(0)))
                dao.upsertUser(
                    user.copy(
                        walletBalance = user.walletBalance + match.entryFee,
                        matchesPlayed = (user.matchesPlayed - 1).coerceAtLeast(0)
                    )
                )
                if (match.entryFee > 0) {
                    dao.insertTransaction(
                        TransactionEntity(
                            id = "tx_${UUID.randomUUID().toString().take(8)}",
                            userId = LOCAL_USER_ID,
                            type = "REFUND",
                            title = "Refund • ${match.title}",
                            amount = match.entryFee,
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    suspend fun addCoins(amount: Int): Result<Unit> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter a positive coin amount."))
        return runCatching {
            database.withTransaction {
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                dao.upsertUser(user.copy(walletBalance = user.walletBalance + amount))
                dao.insertTransaction(
                    TransactionEntity(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = LOCAL_USER_ID,
                        type = "DEPOSIT",
                        title = "Arena Coin Pack Top-Up",
                        amount = amount,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun redeemCoins(amount: Int): Result<Unit> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter a valid amount to redeem."))
        return runCatching {
            database.withTransaction {
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                if (amount > user.winningsBalance) {
                    throw IllegalStateException("Only Winnings (${user.winningsBalance} coins) can be redeemed.")
                }
                dao.upsertUser(user.copy(winningsBalance = user.winningsBalance - amount))
                dao.insertTransaction(
                    TransactionEntity(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = LOCAL_USER_ID,
                        type = "WITHDRAWAL",
                        title = "Winnings Redemption",
                        amount = -amount,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun updateProfile(username: String, inGameTag: String): Result<Unit> {
        val cleanUser = username.trim()
        val cleanTag = inGameTag.trim()
        if (cleanUser.length < 3 || cleanTag.length < 3) {
            return Result.failure(IllegalArgumentException("Username and Tag must be at least 3 characters."))
        }
        return runCatching {
            database.withTransaction {
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                dao.upsertUser(user.copy(username = cleanUser, inGameTag = cleanTag))
            }
        }
    }

    suspend fun claimReferral(code: String): Result<Int> {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid referral code (e.g., APEX2026)."))
        }
        return runCatching {
            database.withTransaction {
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                if (user.referralClaimed) {
                    throw IllegalStateException("Referral bonus already claimed on this profile.")
                }
                val bonus = 250
                dao.upsertUser(
                    user.copy(
                        bonusBalance = user.bonusBalance + bonus,
                        referralClaimed = true
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = LOCAL_USER_ID,
                        type = "REFERRAL_BONUS",
                        title = "Referral Bonus ($cleanCode)",
                        amount = bonus,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                bonus
            }
        }
    }

    suspend fun hostMatch(
        gameId: String,
        title: String,
        mode: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        perKillReward: Int,
        maxSlots: Int,
        startTimeLabel: String
    ): Result<MatchEntity> {
        if (title.isBlank() || mapName.isBlank()) {
            return Result.failure(IllegalArgumentException("Provide a tournament title and map."))
        }
        return runCatching {
            database.withTransaction {
                val gameName = when (gameId) {
                    "game_br" -> "Vanguard Royale"
                    "game_fps" -> "Valor Strike"
                    else -> "Aether Coliseum"
                }
                val codeSuffix = (1000..9999).random()
                val match = MatchEntity(
                    id = "match_${UUID.randomUUID().toString().take(8)}",
                    gameId = gameId,
                    gameName = gameName,
                    title = title.trim(),
                    mode = mode.trim().ifEmpty { "Squad" },
                    mapName = mapName.trim(),
                    entryFee = entryFee.coerceAtLeast(0),
                    prizePool = prizePool.coerceAtLeast(100),
                    perKillReward = perKillReward.coerceAtLeast(0),
                    maxSlots = maxSlots.coerceIn(2, 100),
                    filledSlots = 1,
                    startTimeLabel = startTimeLabel.trim().ifEmpty { "Starting Soon" },
                    status = "UPCOMING",
                    roomId = "90$codeSuffix",
                    roomPassword = "AX$codeSuffix",
                    createdAtMillis = System.currentTimeMillis()
                )
                dao.upsertMatch(match)
                match
            }
        }
    }

    suspend fun declareMatchWinner(matchId: String, winnerName: String, kills: Int): Result<Unit> {
        val cleanWinner = winnerName.trim()
        if (cleanWinner.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter the winning player or squad name."))
        }
        return runCatching {
            database.withTransaction {
                val match = dao.getMatchOnce(matchId)
                    ?: throw IllegalStateException("Match not found.")
                val user = dao.getUserOnce(LOCAL_USER_ID)
                    ?: throw IllegalStateException("Player profile missing.")
                val prizeWon = (match.prizePool * 0.5).toInt() + (kills.coerceAtLeast(0) * match.perKillReward)
                dao.updateMatch(match.copy(status = "COMPLETED", startTimeLabel = "Completed"))
                dao.insertMatchResult(
                    MatchResultEntity(
                        id = "res_${UUID.randomUUID().toString().take(8)}",
                        matchId = match.id,
                        matchTitle = match.title,
                        gameName = match.gameName,
                        winnerName = cleanWinner,
                        rank = 1,
                        kills = kills.coerceAtLeast(0),
                        prizeAwarded = prizeWon,
                        declaredAtMillis = System.currentTimeMillis()
                    )
                )
                if (cleanWinner.equals(user.username, ignoreCase = true)) {
                    dao.upsertUser(
                        user.copy(
                            winningsBalance = user.winningsBalance + prizeWon,
                            winsCount = user.winsCount + 1,
                            totalEarned = user.totalEarned + prizeWon
                        )
                    )
                    dao.insertTransaction(
                        TransactionEntity(
                            id = "tx_${UUID.randomUUID().toString().take(8)}",
                            userId = LOCAL_USER_ID,
                            type = "PRIZE_WIN",
                            title = "1st Place • ${match.title}",
                            amount = prizeWon,
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }
}

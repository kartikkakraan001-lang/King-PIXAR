package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class GameRepository(private val db: AppDatabase) {
    val allUsers: Flow<List<UserEntity>> = db.userDao().observeAllUsers()
    val games: Flow<List<GameSectionEntity>> = db.gameDao().observeGames()
    val allPlays: Flow<List<GamePlayEntity>> = db.gamePlayDao().observeAllPlays()
    val allTransactions: Flow<List<TransactionEntity>> = db.transactionDao().observeAllTransactions()
    val settings: Flow<AppSettingsEntity?> = db.settingsDao().observeSettings()

    suspend fun ensureInitialized() {
        AppDatabase.ensureSeeded(db)
    }

    fun observeUser(userId: Long): Flow<UserEntity?> = db.userDao().observeUser(userId)

    fun observeNumbers(gameId: String): Flow<List<GameNumberEntity>> =
        db.gameDao().observeNumbersForGame(gameId)

    fun observePlaysForUser(userId: Long): Flow<List<GamePlayEntity>> =
        db.gamePlayDao().observePlaysForUser(userId)

    fun observeTransactionsForUser(userId: Long): Flow<List<TransactionEntity>> =
        db.transactionDao().observeTransactionsForUser(userId)

    fun observeNotificationsForUser(userId: Long): Flow<List<NotificationEntity>> =
        db.notificationDao().observeNotificationsForUser(userId)

    suspend fun loginOrRegisterUser(mobile: String, displayName: String): Result<UserEntity> {
        val cleanMobile = mobile.filter { it.isDigit() }
        if (cleanMobile.length != 10) return Result.failure(IllegalArgumentException("INVALID_MOBILE"))

        val existing = db.userDao().getUserByMobile(cleanMobile)
        if (existing != null) {
            if (existing.isBlocked) {
                return Result.failure(IllegalStateException("BLOCKED"))
            }
            val updated = if (displayName.isNotBlank() && displayName != existing.name) {
                existing.copy(name = displayName.trim()).also { db.userDao().updateUser(it) }
            } else existing
            return Result.success(updated)
        }

        val bonus = db.settingsDao().getSettings()?.welcomeBonusPoints ?: 1500
        val newUser = UserEntity(
            mobile = cleanMobile,
            name = displayName.trim().ifBlank { "Player ${cleanMobile.takeLast(4)}" },
            pointsBalance = bonus,
            isAdmin = false
        )
        val id = db.userDao().insertUser(newUser)
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = id,
                titleEn = "Welcome Bonus Credited!",
                titleHi = "वेलकम बोनस मिला!",
                messageEn = "$bonus VP virtual points added to your new account.",
                messageHi = "आपके नए खाते में $bonus VP वर्चुअल पॉइंट्स जोड़ दिए गए हैं।"
            )
        )
        return Result.success(newUser.copy(id = id))
    }

    suspend fun verifyAdminAndGetUser(pin: String): Result<UserEntity> {
        val currentSettings = db.settingsDao().getSettings()
            ?: return Result.failure(IllegalStateException("NO_SETTINGS"))
        val expectedHash = currentSettings.adminPinHash.ifBlank { ImageUtils.sha256("1234") }
        if (ImageUtils.sha256(pin.trim()) != expectedHash) {
            return Result.failure(IllegalArgumentException("INVALID_PIN"))
        }
        val admin = db.userDao().getUserByMobile("9999999999")
            ?: UserEntity(
                mobile = "9999999999",
                name = "Royal Admin",
                pointsBalance = 50000,
                isAdmin = true
            ).let { it.copy(id = db.userDao().insertUser(it)) }
        return Result.success(admin)
    }

    suspend fun updateUserName(userId: Long, newName: String) {
        if (newName.isNotBlank()) {
            db.userDao().updateName(userId, newName.trim())
        }
    }

    suspend fun toggleUserBlocked(userId: Long, blocked: Boolean) {
        db.userDao().setBlocked(userId, blocked)
    }

    suspend fun adjustUserPoints(userId: Long, delta: Int, reason: String) {
        db.withTransaction {
            val user = db.userDao().getUserById(userId) ?: return@withTransaction
            val safeDelta = if (user.pointsBalance + delta < 0) -user.pointsBalance else delta
            db.userDao().adjustPoints(userId, safeDelta)
            db.transactionDao().insertTransaction(
                TransactionEntity(
                    userId = userId,
                    userMobile = user.mobile,
                    userName = user.name,
                    amountInr = 0,
                    virtualPoints = safeDelta,
                    utrRef = "ADMIN-ADJ",
                    type = "ADMIN_ADJUSTMENT",
                    status = "APPROVED",
                    note = reason.ifBlank { "Admin adjustment" }
                )
            )
            db.notificationDao().insertNotification(
                NotificationEntity(
                    userId = userId,
                    titleEn = if (safeDelta >= 0) "Virtual Points Added" else "Virtual Points Adjusted",
                    titleHi = if (safeDelta >= 0) "वर्चुअल पॉइंट्स जोड़े गए" else "वर्चुअल पॉइंट्स अपडेट हुए",
                    messageEn = "${if (safeDelta >= 0) "+" else ""}$safeDelta VP by Admin. ${reason.trim()}",
                    messageHi = "एडमिन द्वारा ${if (safeDelta >= 0) "+" else ""}$safeDelta VP। ${reason.trim()}"
                )
            )
        }
    }

    suspend fun submitNumberPlays(
        userId: Long,
        game: GameSectionEntity,
        selectedNumbers: List<Int>,
        pointsPerNumber: Int
    ): Result<Unit> {
        return db.withTransaction {
            val settings = db.settingsDao().getSettings()
            if (settings?.maintenanceMode == true) {
                return@withTransaction Result.failure(IllegalStateException("MAINTENANCE"))
            }
            if (!game.isOpen || !game.isEnabled) {
                return@withTransaction Result.failure(IllegalStateException("GAME_CLOSED"))
            }
            val minPlay = settings?.minPlayPoints ?: 10
            val maxPlay = settings?.maxPlayPoints ?: 500
            if (pointsPerNumber < minPlay || pointsPerNumber > maxPlay) {
                return@withTransaction Result.failure(IllegalArgumentException("LIMIT"))
            }
            val user = db.userDao().getUserById(userId)
                ?: return@withTransaction Result.failure(IllegalStateException("NO_USER"))
            if (user.isBlocked) {
                return@withTransaction Result.failure(IllegalStateException("BLOCKED"))
            }
            val total = selectedNumbers.size * pointsPerNumber
            if (total <= 0) {
                return@withTransaction Result.failure(IllegalArgumentException("EMPTY"))
            }
            if (user.pointsBalance < total) {
                return@withTransaction Result.failure(IllegalStateException("LOW_BALANCE"))
            }

            db.userDao().adjustPoints(userId, -total)
            val now = System.currentTimeMillis()
            db.gamePlayDao().insertPlays(
                selectedNumbers.sorted().map { num ->
                    GamePlayEntity(
                        userId = user.id,
                        userMobile = user.mobile,
                        gameId = game.id,
                        gameNameEn = game.nameEn,
                        gameNameHi = game.nameHi,
                        selectedNumber = num,
                        pointsUsed = pointsPerNumber,
                        status = "RECORDED",
                        createdAt = now
                    )
                }
            )
            Result.success(Unit)
        }
    }

    suspend fun submitTopUpRequest(
        user: UserEntity,
        amountInr: Int,
        referenceId: String,
        note: String
    ) {
        db.transactionDao().insertTransaction(
            TransactionEntity(
                userId = user.id,
                userMobile = user.mobile,
                userName = user.name,
                amountInr = amountInr,
                virtualPoints = amountInr,
                utrRef = referenceId.trim().ifBlank { "REQ-${System.currentTimeMillis() % 100000}" },
                type = "TOPUP_REQUEST",
                status = "PENDING",
                note = note.trim()
            )
        )
    }

    suspend fun approveTransaction(txnId: Long) {
        db.withTransaction {
            val txn = db.transactionDao().getById(txnId) ?: return@withTransaction
            if (txn.status != "PENDING") return@withTransaction
            db.transactionDao().updateStatus(txnId, "APPROVED")
            db.userDao().adjustPoints(txn.userId, txn.virtualPoints)
            db.notificationDao().insertNotification(
                NotificationEntity(
                    userId = txn.userId,
                    titleEn = "Points Request Approved",
                    titleHi = "पॉइंट्स अनुरोध स्वीकृत",
                    messageEn = "+${txn.virtualPoints} VP credited to your balance (Ref: ${txn.utrRef}).",
                    messageHi = "आपके बैलेंस में +${txn.virtualPoints} VP जोड़ दिए गए (Ref: ${txn.utrRef})।"
                )
            )
        }
    }

    suspend fun rejectTransaction(txnId: Long) {
        db.withTransaction {
            val txn = db.transactionDao().getById(txnId) ?: return@withTransaction
            if (txn.status != "PENDING") return@withTransaction
            db.transactionDao().updateStatus(txnId, "REJECTED")
            db.notificationDao().insertNotification(
                NotificationEntity(
                    userId = txn.userId,
                    titleEn = "Points Request Rejected",
                    titleHi = "पॉइंट्स अनुरोध अस्वीकृत",
                    messageEn = "Your request for ${txn.virtualPoints} VP (Ref: ${txn.utrRef}) was declined.",
                    messageHi = "${txn.virtualPoints} VP का आपका अनुरोध (Ref: ${txn.utrRef}) अस्वीकार किया गया।"
                )
            )
        }
    }

    suspend fun updateGame(game: GameSectionEntity) {
        db.gameDao().updateGame(game)
    }

    suspend fun updateNumber(number: GameNumberEntity) {
        db.gameDao().updateNumber(number)
    }

    suspend fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        val current = db.settingsDao().getSettings() ?: AppSettingsEntity()
        db.settingsDao().saveSettings(transform(current))
    }

    suspend fun markAllNotificationsRead(userId: Long) {
        db.notificationDao().markAllRead(userId)
    }

    suspend fun sendBroadcastNotification(
        titleEn: String,
        titleHi: String,
        messageEn: String,
        messageHi: String
    ) {
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = null,
                titleEn = titleEn.trim(),
                titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                messageEn = messageEn.trim(),
                messageHi = messageHi.trim().ifBlank { messageEn.trim() }
            )
        )
    }
}

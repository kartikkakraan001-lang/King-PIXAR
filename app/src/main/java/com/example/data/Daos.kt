package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE mobile = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET pointsBalance = pointsBalance + :delta WHERE id = :userId")
    suspend fun adjustPoints(userId: Long, delta: Int)

    @Query("UPDATE users SET isBlocked = :blocked WHERE id = :userId")
    suspend fun setBlocked(userId: Long, blocked: Boolean)

    @Query("UPDATE users SET name = :name WHERE id = :userId")
    suspend fun updateName(userId: Long, name: String)
}

@Dao
interface GameDao {
    @Query("SELECT * FROM game_sections ORDER BY sortOrder ASC")
    fun observeGames(): Flow<List<GameSectionEntity>>

    @Query("SELECT * FROM game_sections WHERE id = :gameId LIMIT 1")
    suspend fun getGameById(gameId: String): GameSectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameSectionEntity>)

    @Update
    suspend fun updateGame(game: GameSectionEntity)

    @Query("SELECT * FROM game_numbers WHERE gameId = :gameId ORDER BY number ASC")
    fun observeNumbersForGame(gameId: String): Flow<List<GameNumberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNumbers(numbers: List<GameNumberEntity>)

    @Update
    suspend fun updateNumber(number: GameNumberEntity)
}

@Dao
interface GamePlayDao {
    @Query("SELECT * FROM game_plays WHERE userId = :userId ORDER BY createdAt DESC")
    fun observePlaysForUser(userId: Long): Flow<List<GamePlayEntity>>

    @Query("SELECT * FROM game_plays ORDER BY createdAt DESC")
    fun observeAllPlays(): Flow<List<GamePlayEntity>>

    @Insert
    suspend fun insertPlays(plays: List<GamePlayEntity>)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactionsForUser(userId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Query("UPDATE transactions SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId IS NULL OR userId = :userId ORDER BY createdAt DESC")
    fun observeNotificationsForUser(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAllNotifications(): Flow<List<NotificationEntity>>

    @Insert
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId IS NULL OR userId = :userId")
    suspend fun markAllRead(userId: Long)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)
}

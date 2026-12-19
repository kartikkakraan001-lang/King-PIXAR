package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        GameSectionEntity::class,
        GameNumberEntity::class,
        GamePlayEntity::class,
        TransactionEntity::class,
        NotificationEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun gameDao(): GameDao
    abstract fun gamePlayDao(): GamePlayDao
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "king_pixargame.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedInitialData(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun ensureSeeded(database: AppDatabase) {
            if (database.settingsDao().getSettings() == null) {
                seedInitialData(database)
            }
        }

        private suspend fun seedInitialData(database: AppDatabase) {
            val now = System.currentTimeMillis()

            // Settings (Default Admin PIN: 1234)
            database.settingsDao().saveSettings(
                AppSettingsEntity(
                    id = 1,
                    languageCode = "en",
                    qrCodeBase64 = null,
                    upiLabel = "kingpixar@virtualpoints",
                    adminPinHash = ImageUtils.sha256("1234")
                )
            )

            // Five distinct, colorful game zones
            val games = listOf(
                GameSectionEntity(
                    id = "faridabad",
                    nameEn = "FARIDABAD",
                    nameHi = "फरीदाबाद",
                    timingLabel = "06:00 PM",
                    primaryHex = 0xFF1D4ED8,
                    secondaryHex = 0xFF0E2252,
                    glowHex = 0xFF60A5FA,
                    isOpen = true,
                    isEnabled = true,
                    resultNumber = "42",
                    sortOrder = 1
                ),
                GameSectionEntity(
                    id = "ghaziabad",
                    nameEn = "GHAZIABAD",
                    nameHi = "गाजियाबाद",
                    timingLabel = "08:30 PM",
                    primaryHex = 0xFF047857,
                    secondaryHex = 0xFF063226,
                    glowHex = 0xFF34D399,
                    isOpen = true,
                    isEnabled = true,
                    resultNumber = "77",
                    sortOrder = 2
                ),
                GameSectionEntity(
                    id = "gali",
                    nameEn = "GALI",
                    nameHi = "गली",
                    timingLabel = "11:15 PM",
                    primaryHex = 0xFFBE123C,
                    secondaryHex = 0xFF4C081B,
                    glowHex = 0xFFFB7185,
                    isOpen = true,
                    isEnabled = true,
                    resultNumber = "19",
                    sortOrder = 3
                ),
                GameSectionEntity(
                    id = "disawar",
                    nameEn = "DISAWAR",
                    nameHi = "दिसावर",
                    timingLabel = "05:00 AM",
                    primaryHex = 0xFF7C3AED,
                    secondaryHex = 0xFF2B1058,
                    glowHex = 0xFFA78BFA,
                    isOpen = true,
                    isEnabled = true,
                    resultNumber = "88",
                    sortOrder = 4
                ),
                GameSectionEntity(
                    id = "delhi_bazar",
                    nameEn = "DELHI BAZAR",
                    nameHi = "दिल्ली बाज़ार",
                    timingLabel = "03:00 PM",
                    primaryHex = 0xFFD97706,
                    secondaryHex = 0xFF4A2504,
                    glowHex = 0xFFFBBF24,
                    isOpen = true,
                    isEnabled = true,
                    resultNumber = "05",
                    sortOrder = 5
                )
            )
            database.gameDao().insertGames(games)

            // Seed 100 individual numbers (1 to 100) for all 5 games
            val featured = setOf(7, 19, 42, 77, 88, 99)
            val allNumbers = games.flatMap { game ->
                (1..100).map { num ->
                    GameNumberEntity(
                        gameId = game.id,
                        number = num,
                        isEnabled = true,
                        isHighlighted = num in featured,
                        pointsMultiplier = if (num == 7 || num == 77) 2 else 1
                    )
                }
            }
            database.gameDao().insertNumbers(allNumbers)

            // Seed Demo Admin & Sample Players
            val existingAdmin = database.userDao().getUserByMobile("9999999999")
            if (existingAdmin == null) {
                database.userDao().insertUser(
                    UserEntity(
                        mobile = "9999999999",
                        name = "Royal Admin",
                        pointsBalance = 50000,
                        isAdmin = true,
                        createdAt = now - 86_400_000L * 5
                    )
                )
            }

            val existingPlayer = database.userDao().getUserByMobile("9876543210")
            val playerId = existingPlayer?.id ?: database.userDao().insertUser(
                UserEntity(
                    mobile = "9876543210",
                    name = "Aarav Sharma",
                    pointsBalance = 1500,
                    isAdmin = false,
                    createdAt = now - 86_400_000L * 3
                )
            )

            val secondPlayer = database.userDao().getUserByMobile("9811223344")
            val secondId = secondPlayer?.id ?: database.userDao().insertUser(
                UserEntity(
                    mobile = "9811223344",
                    name = "Priya Verma",
                    pointsBalance = 2250,
                    isAdmin = false,
                    createdAt = now - 86_400_000L * 2
                )
            )

            // Sample transactions & history
            database.transactionDao().insertTransaction(
                TransactionEntity(
                    userId = playerId,
                    userMobile = "9876543210",
                    userName = "Aarav Sharma",
                    amountInr = 500,
                    virtualPoints = 500,
                    utrRef = "DEMO-REF-1042",
                    status = "APPROVED",
                    note = "Sample welcome credit",
                    createdAt = now - 86_400_000L
                )
            )
            database.transactionDao().insertTransaction(
                TransactionEntity(
                    userId = secondId,
                    userMobile = "9811223344",
                    userName = "Priya Verma",
                    amountInr = 1000,
                    virtualPoints = 1000,
                    utrRef = "DEMO-REF-2088",
                    status = "PENDING",
                    note = "Awaiting admin review",
                    createdAt = now - 3_600_000L
                )
            )

            database.gamePlayDao().insertPlays(
                listOf(
                    GamePlayEntity(
                        userId = playerId,
                        userMobile = "9876543210",
                        gameId = "faridabad",
                        gameNameEn = "FARIDABAD",
                        gameNameHi = "फरीदाबाद",
                        selectedNumber = 42,
                        pointsUsed = 50,
                        status = "RECORDED",
                        createdAt = now - 7_200_000L
                    ),
                    GamePlayEntity(
                        userId = playerId,
                        userMobile = "9876543210",
                        gameId = "gali",
                        gameNameEn = "GALI",
                        gameNameHi = "गली",
                        selectedNumber = 7,
                        pointsUsed = 100,
                        status = "RECORDED",
                        createdAt = now - 3_600_000L
                    )
                )
            )

            database.notificationDao().insertNotification(
                NotificationEntity(
                    userId = null,
                    titleEn = "Welcome to KING PIXARGAME",
                    titleHi = "किंग पिक्सारगेम में आपका स्वागत है",
                    messageEn = "Explore all 5 colorful game zones and pick numbers from 1 to 100 using virtual entertainment points only.",
                    messageHi = "सभी 5 रंगीन गेम सेक्शन देखें और केवल मनोरंजन वर्चुअल पॉइंट्स से 1 से 100 तक नंबर चुनें।",
                    isRead = false,
                    createdAt = now - 1_800_000L
                )
            )
            database.notificationDao().insertNotification(
                NotificationEntity(
                    userId = null,
                    titleEn = "Hindi & English Available",
                    titleHi = "हिंदी और अंग्रेज़ी उपलब्ध",
                    messageEn = "Tap the EN / हिंदी toggle switch anytime from the Home bar or User Profile.",
                    messageHi = "होम बार या यूज़र प्रोफ़ाइल से कभी भी EN / हिंदी टॉगल बटन दबाएं।",
                    isRead = false,
                    createdAt = now - 900_000L
                )
            )
        }
    }
}

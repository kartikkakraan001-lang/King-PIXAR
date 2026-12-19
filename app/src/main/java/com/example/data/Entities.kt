package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mobile: String,
    val name: String,
    val pointsBalance: Int = 1500,
    val isAdmin: Boolean = false,
    val isBlocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_sections")
data class GameSectionEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameHi: String,
    val timingLabel: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val glowHex: Long,
    val isOpen: Boolean = true,
    val isEnabled: Boolean = true,
    val resultNumber: String = "--",
    val sortOrder: Int = 0
)

@Entity(tableName = "game_numbers", primaryKeys = ["gameId", "number"])
data class GameNumberEntity(
    val gameId: String,
    val number: Int,
    val isEnabled: Boolean = true,
    val isHighlighted: Boolean = false,
    val pointsMultiplier: Int = 1
)

@Entity(tableName = "game_plays")
data class GamePlayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userMobile: String,
    val gameId: String,
    val gameNameEn: String,
    val gameNameHi: String,
    val selectedNumber: Int,
    val pointsUsed: Int,
    val status: String = "RECORDED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userMobile: String,
    val userName: String,
    val amountInr: Int,
    val virtualPoints: Int,
    val utrRef: String = "",
    val type: String = "TOPUP_REQUEST",
    val status: String = "PENDING",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long? = null,
    val titleEn: String,
    val titleHi: String,
    val messageEn: String,
    val messageHi: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val languageCode: String = "en",
    val qrCodeBase64: String? = null,
    val upiLabel: String = "kingpixar@virtualpoints",
    val paymentInstructionsEn: String = "1. Select a virtual point pack (₹100 – ₹2000).\n2. Preview the Admin QR code above.\n3. Add an optional reference ID and submit your request.\n4. Admin reviews and credits virtual entertainment points (No real-money gambling).",
    val paymentInstructionsHi: String = "1. एक वर्चुअल पॉइंट्स पैक चुनें (₹100 – ₹2000)।\n2. ऊपर दिए गए एडमिन QR कोड को देखें।\n3. वैकल्पिक रेफ़रेंस आईडी जोड़कर अनुरोध सबमिट करें।\n4. एडमिन समीक्षा के बाद वर्चुअल पॉइंट्स जोड़ देंगे (कोई असली पैसे का जुआ नहीं)।",
    val maintenanceMode: Boolean = false,
    val welcomeBonusPoints: Int = 1500,
    val minPlayPoints: Int = 10,
    val maxPlayPoints: Int = 500,
    val adminPinHash: String = ""
)

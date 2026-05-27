package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val code: String,
    val description: String,
    val adminName: String,
    val keyPasscode: String // The shared secret key utilized for AES encryption of all channel messages
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: Int,
    val senderName: String,
    val senderEmail: String,
    val encryptedContent: String, // Stored encrypted
    val timestamp: Long,
    val secretKeyUsed: String // Demonstrating which key was used to decrypt it
)

@Entity(tableName = "polls")
data class Poll(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: Int,
    val question: String,
    val optionsString: String, // Delimited by "|||" e.g. "Tomorrow at 4PM|||Friday at 2PM"
    val votesString: String,   // Delimited by "|||" e.g. "5|||2"
    val totalVotes: Int = 0,
    val creatorName: String,
    val timestamp: Long
)

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: Int,
    val title: String,
    val description: String,
    val dateTimeString: String, // Human readable scheduled time
    val location: String,       // e.g. "Computer Science Lab A", "Library Room 2"
    val hostName: String,
    val joinedCount: Int = 0,
    val isJoinedLocal: Boolean = false // Stores current student's status on this device
)

@Entity(tableName = "academic_files")
data class AcademicFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: Int,
    val fileName: String,
    val fileType: String,      // e.g., "PDF", "PPTX", "ZIP", "DOCX"
    val fileSizeString: String,// e.g., "4.2 MB", "820 KB"
    val uploadedBy: String,
    val timestamp: Long,
    val sha256Hash: String,    // Demonstration of digital signatures & cryptographic hashing
    val isEncrypted: Boolean = true
)

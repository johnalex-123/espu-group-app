package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels ORDER BY name ASC")
    fun getAllChannels(): Flow<List<Channel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: Channel)

    @Query("SELECT * FROM channels WHERE id = :id LIMIT 1")
    suspend fun getChannelById(id: Int): Channel?
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun getMessagesForChannel(channelId: Int): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("DELETE FROM messages WHERE channelId = :channelId")
    suspend fun clearMessagesForChannel(channelId: Int)
}

@Dao
interface PollDao {
    @Query("SELECT * FROM polls ORDER BY timestamp DESC")
    fun getAllPolls(): Flow<List<Poll>>

    @Query("SELECT * FROM polls WHERE channelId = :channelId ORDER BY timestamp DESC")
    fun getPollsForChannel(channelId: Int): Flow<List<Poll>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoll(poll: Poll)

    @Update
    suspend fun updatePoll(poll: Poll)
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY id ASC")
    fun getAllSessions(): Flow<List<StudySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySession)

    @Update
    suspend fun updateSession(session: StudySession)
}

@Dao
interface AcademicFileDao {
    @Query("SELECT * FROM academic_files WHERE channelId = :channelId ORDER BY timestamp DESC")
    fun getFilesForChannel(channelId: Int): Flow<List<AcademicFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: AcademicFile)

    @Delete
    suspend fun deleteFile(file: AcademicFile)
}

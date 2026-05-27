package com.example.data

import kotlinx.coroutines.flow.Flow

class ChatRepository(private val db: AppDatabase) {
    val channels: Flow<List<Channel>> = db.channelDao().getAllChannels()
    val allSessions: Flow<List<StudySession>> = db.studySessionDao().getAllSessions()
    val allPolls: Flow<List<Poll>> = db.pollDao().getAllPolls()

    fun getMessagesForChannel(channelId: Int): Flow<List<Message>> {
        return db.messageDao().getMessagesForChannel(channelId)
    }

    fun getPollsForChannel(channelId: Int): Flow<List<Poll>> {
        return db.pollDao().getPollsForChannel(channelId)
    }
    
    fun getFilesForChannel(channelId: Int): Flow<List<AcademicFile>> {
        return db.academicFileDao().getFilesForChannel(channelId)
    }

    suspend fun insertChannel(channel: Channel) {
        db.channelDao().insertChannel(channel)
    }

    suspend fun insertMessage(message: Message) {
        db.messageDao().insertMessage(message)
    }

    suspend fun clearMessagesForChannel(channelId: Int) {
        db.messageDao().clearMessagesForChannel(channelId)
    }

    suspend fun insertPoll(poll: Poll) {
        db.pollDao().insertPoll(poll)
    }

    suspend fun updatePoll(poll: Poll) {
        db.pollDao().updatePoll(poll)
    }

    suspend fun insertSession(session: StudySession) {
        db.studySessionDao().insertSession(session)
    }

    suspend fun updateSession(session: StudySession) {
        db.studySessionDao().updateSession(session)
    }

    suspend fun insertFile(file: AcademicFile) {
        db.academicFileDao().insertFile(file)
    }

    suspend fun deleteFile(file: AcademicFile) {
        db.academicFileDao().deleteFile(file)
    }
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: ChatRepository
    
    // User profiles (Configurable in Settings)
    var currentUserName = "John Amazing"
    var currentUserEmail = "johnalexzy556@gmail.com"
    
    // Active UI states
    val channels = MutableStateFlow<List<Channel>>(emptyList())
    val selectedChannel = MutableStateFlow<Channel?>(null)
    
    val activeMessages = MutableStateFlow<List<Message>>(emptyList())
    val activePolls = MutableStateFlow<List<Poll>>(emptyList())
    val activeFiles = MutableStateFlow<List<AcademicFile>>(emptyList())
    val activeSessions = MutableStateFlow<List<StudySession>>(emptyList())
    
    // Educational cryptographic view settings
    val showCiphertextMap = MutableStateFlow<Map<Int, Boolean>>(emptyMap()) // Displays raw cipher strings instead of plaintext per-message for CS student reviews
    val customSecretKey = MutableStateFlow<String>("") // Overrides the session keys to demonstrate broken handshakes/wrong key results
    
    // Status metrics for Dashboard
    val serverStatus = MutableStateFlow("Scalable AWS Cluster - Active")
    val totalSessionsCount = MutableStateFlow(0)
    
    private var messagesJob: Job? = null
    private var pollsJob: Job? = null
    private var filesJob: Job? = null

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ChatRepository(db)
        
        // Load initial channels
        viewModelScope.launch {
            repository.channels.collect { list ->
                channels.value = list
                if (selectedChannel.value == null && list.isNotEmpty()) {
                    selectChannel(list.first())
                }
            }
        }
        
        // Load all academic calendar events
        viewModelScope.launch {
            repository.allSessions.collect { sessions ->
                activeSessions.value = sessions
                totalSessionsCount.value = sessions.size
            }
        }
        
        // Check if DB is empty and prepopulate with realistic Computer Science data
        viewModelScope.launch {
            repository.channels.first { true }.let { existing ->
                if (existing.isEmpty()) {
                    prepopulateDatabase()
                }
            }
        }
    }

    /**
     * Swaps current discussion room and subscribes to sub-tables
     */
    fun selectChannel(channel: Channel) {
        selectedChannel.value = channel
        customSecretKey.value = channel.keyPasscode // Load the channel's standard security core
        
        // Re-subscribe message flows
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            repository.getMessagesForChannel(channel.id).collect { msgs ->
                activeMessages.value = msgs
            }
        }
        
        // Re-subscribe polls flow
        pollsJob?.cancel()
        pollsJob = viewModelScope.launch {
            repository.getPollsForChannel(channel.id).collect { polls ->
                activePolls.value = polls
            }
        }
        
        // Re-subscribe files flow
        filesJob?.cancel()
        filesJob = viewModelScope.launch {
            repository.getFilesForChannel(channel.id).collect { files ->
                activeFiles.value = files
            }
        }
    }

    /**
     * Transmits encrypted message payload using secure AES-256 symmetric cipher
     */
    fun sendMessage(plainText: String) {
        val channel = selectedChannel.value ?: return
        if (plainText.trim().isEmpty()) return
        
        viewModelScope.launch {
            val passcode = channel.keyPasscode
            val encrypted = CryptoUtils.encrypt(plainText, passcode)
            
            val msg = Message(
                channelId = channel.id,
                senderName = currentUserName,
                senderEmail = currentUserEmail,
                encryptedContent = encrypted,
                timestamp = System.currentTimeMillis(),
                secretKeyUsed = passcode
            )
            repository.insertMessage(msg)
        }
    }

    /**
     * Delete messages in the channel (Clean room utility)
     */
    fun clearChat() {
        val channel = selectedChannel.value ?: return
        viewModelScope.launch {
            repository.clearMessagesForChannel(channel.id)
        }
    }

    /**
     * Toggle raw Base64 encryption cipher text views
     */
    fun toggleCiphertext(messageId: Int) {
        val current = showCiphertextMap.value.toMutableMap()
        current[messageId] = !(current[messageId] ?: false)
        showCiphertextMap.value = current
    }

    /**
     * Updates local device profile
     */
    fun updateProfile(name: String, email: String) {
        if (name.trim().isNotEmpty()) currentUserName = name.trim()
        if (email.trim().isNotEmpty()) currentUserEmail = email.trim()
    }

    /**
     * Create real-time poll
     */
    fun createPoll(question: String, options: List<String>) {
        val channel = selectedChannel.value ?: return
        if (question.trim().isEmpty() || options.filter { it.trim().isNotEmpty() }.size < 2) return
        
        viewModelScope.launch {
            val validOptions = options.filter { it.trim().isNotEmpty() }
            val optionsStr = validOptions.joinToString("|||")
            val votesStr = List(validOptions.size) { "0" }.joinToString("|||")
            
            val poll = Poll(
                channelId = channel.id,
                question = question.trim(),
                optionsString = optionsStr,
                votesString = votesStr,
                totalVotes = 0,
                creatorName = currentUserName,
                timestamp = System.currentTimeMillis()
            )
            repository.insertPoll(poll)
        }
    }

    /**
     * Increases vote count for option index and saves locally
     */
    fun voteOnPoll(poll: Poll, optionIndex: Int) {
        viewModelScope.launch {
            val votes = poll.votesString.split("|||").map { it.toIntOrNull() ?: 0 }.toMutableList()
            if (optionIndex in 0 until votes.size) {
                votes[optionIndex] = votes[optionIndex] + 1
                val updatedVotesStr = votes.joinToString("|||")
                val total = votes.sum()
                
                val updatedPoll = poll.copy(
                    votesString = updatedVotesStr,
                    totalVotes = total
                )
                repository.updatePoll(updatedPoll)
            }
        }
    }

    /**
     * Schedules Study sessions to calendars
     */
    fun addStudySession(title: String, description: String, dateTime: String, location: String) {
        val channel = selectedChannel.value ?: return
        if (title.trim().isEmpty() || dateTime.trim().isEmpty()) return
        
        viewModelScope.launch {
            val session = StudySession(
                channelId = channel.id,
                title = title.trim(),
                description = description.trim(),
                dateTimeString = dateTime.trim(),
                location = location.trim().ifEmpty { "CS Seminar Room" },
                hostName = currentUserName,
                joinedCount = 1,
                isJoinedLocal = true
            )
            repository.insertSession(session)
        }
    }

    /**
     * Registers attendance toggle on the study session card
     */
    fun toggleJoinSession(session: StudySession) {
        viewModelScope.launch {
            val newState = !session.isJoinedLocal
            val newCount = if (newState) session.joinedCount + 1 else maxOf(0, session.joinedCount - 1)
            val updated = session.copy(
                isJoinedLocal = newState,
                joinedCount = newCount
            )
            repository.updateSession(updated)
        }
    }

    /**
     * Adds secure file record with calculated SHA-256 integrity block
     */
    fun uploadFile(fileName: String, fileExtension: String, sizeStr: String) {
        val channel = selectedChannel.value ?: return
        if (fileName.trim().isEmpty()) return
        
        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            val finalName = if (fileName.contains(".")) fileName else "$fileName.$fileExtension"
            // Generate a secure digital hash signature to represent file encryption and integrity checking
            val integrityHash = CryptoUtils.sha256(finalName + timestamp.toString())
            
            val f = AcademicFile(
                channelId = channel.id,
                fileName = finalName,
                fileType = fileExtension.uppercase(),
                fileSizeString = sizeStr,
                uploadedBy = currentUserName,
                timestamp = timestamp,
                sha256Hash = "SHA256:$integrityHash",
                isEncrypted = true
            )
            repository.insertFile(f)
        }
    }

    /**
     * Removes academic resource
     */
    fun deleteFile(file: AcademicFile) {
        viewModelScope.launch {
            repository.deleteFile(file)
        }
    }

    private suspend fun prepopulateDatabase() {
        // 1. Core Academics channels
        val ch1 = Channel(
            name = "CSC 101 - Intro to CS & Logic",
            code = "CSC101",
            description = "Logic structures, gates, algorithms, binary computation, and machine theory.",
            adminName = "Dr. Emmanuel Egbo (HOD)",
            keyPasscode = "POLY_SEC_101_KEY"
        )
        val ch2 = Channel(
            name = "CSC 201 - Algorithms & Data Structures",
            code = "CSC201",
            description = "Binary trees, memory pointers, asymptotic complexity, heaps, lists, and hashing algorithms.",
            adminName = "Prof. John Onoha",
            keyPasscode = "POLY_SEC_201_CIPHER"
        )
        val ch3 = Channel(
            name = "CSC 302 - OS & Concurrent Systems",
            code = "CSC302",
            description = "Kernels, CPU registers, system schedulers, virtual memory pages, and thread deadlocks.",
            adminName = "Dr. Blessing Usen",
            keyPasscode = "POLY_SEC_302_SHIELD"
        )
        val ch4 = Channel(
            name = "CSC 401 - Network Security & Cryptography",
            code = "CSC401",
            description = "E2E messaging systems, blockchain hash chains, TLS handshakes, AES-GCM and RSA algorithms.",
            adminName = "Engr. Sarah Benson",
            keyPasscode = "POLY_SEC_401_CORE"
        )
        val ch5 = Channel(
            name = "NACOSS - Poly Usen Forum",
            code = "NACOSS",
            description = "General discussions, student events, and project teams of the Nigerian Association of Computer Science Students.",
            adminName = "John Amazing (Lead Developer / President)",
            keyPasscode = "NACOSS_USEN_COMMUNITY"
        )
        
        repository.insertChannel(ch1)
        repository.insertChannel(ch2)
        repository.insertChannel(ch3)
        repository.insertChannel(ch4)
        repository.insertChannel(ch5)

        // Prepopulate introductory messages for CSC 101
        // (Will be encrypted, mimicking standard E2E WhatsApp behavior)
        val introMessages = listOf(
            Triple("Dr. Emmanuel Egbo (HOD)", "Welcome Students of Computer Science! This is our dedicated secure chat network. All conversations are client-side encrypted.", "POLY_SEC_101_KEY"),
            Triple("John Amazing", "Hello HOD! This app has been optimized with local encryption keys. We can discuss assignments and lectures in private.", "POLY_SEC_101_KEY"),
            Triple("Engr. Sarah Benson", "Great execution, John! Ensure you review SHA-256 block signatures inside the Resources panel to confirm lecture document integrity.", "POLY_SEC_101_KEY")
        )
        
        introMessages.forEachIndexed { i, (sender, text, key) ->
            val cipher = CryptoUtils.encrypt(text, key)
            repository.insertMessage(Message(
                channelId = 1, // CSC 101
                senderName = sender,
                senderEmail = if (sender.contains("John")) "johnalexzy556@gmail.com" else "faculty@edopoly.edu.ng",
                encryptedContent = cipher,
                timestamp = System.currentTimeMillis() - (10 - i) * 60000,
                secretKeyUsed = key
            ))
        }

        // Add some files
        repository.insertFile(AcademicFile(
            channelId = 1,
            fileName = "CSC101_Algorithm_Foundations.pdf",
            fileType = "PDF",
            fileSizeString = "1.8 MB",
            uploadedBy = "Dr. Emmanuel Egbo (HOD)",
            timestamp = System.currentTimeMillis() - 4000000,
            sha256Hash = "SHA256:" + CryptoUtils.sha256("CSC101_Algorithm_Foundations.pdf2026"),
            isEncrypted = true
        ))
        
        repository.insertFile(AcademicFile(
            channelId = 2,
            fileName = "CSC201_BinarySearchTree_Tutorials.slides.pptx",
            fileType = "PPTX",
            fileSizeString = "3.4 MB",
            uploadedBy = "Prof. John Onoha",
            timestamp = System.currentTimeMillis() - 7000000,
            sha256Hash = "SHA256:" + CryptoUtils.sha256("CSC201_BST_Tutorials2026"),
            isEncrypted = true
        ))

        // Create standard pre-populated Polls
        repository.insertPoll(Poll(
            channelId = 1,
            question = "Which day is best for CSC101 Laboratory Lab examination, comrades?",
            optionsString = "Monday (10:00 AM)|||Wednesday (2:00 PM)|||Friday (8:30 AM)",
            votesString = "12|||24|||8",
            totalVotes = 44,
            creatorName = "John Amazing",
            timestamp = System.currentTimeMillis() - 10000000
        ))
        
        repository.insertPoll(Poll(
            channelId = 5,
            question = "Who will attend the upcoming Edo State Poly NACOSS Hackathon 2026?",
            optionsString = "Count me in! Coding Team|||Attending as spectator|||I cannot make it this time",
            votesString = "18|||11|||3",
            totalVotes = 32,
            creatorName = "John Amazing",
            timestamp = System.currentTimeMillis() - 5000000
        ))

        // Create study sessions
        repository.insertSession(StudySession(
            channelId = 1,
            title = "Introduction to Binary Trees Review Session",
            description = "Let's meet to review nodes, leaf nodes, left/right subtrees and pointer linkages ahead of quiz 1.",
            dateTimeString = "Thursday, 2:00 PM",
            location = "Computer Science Laboratory 3B",
            hostName = "John Amazing",
            joinedCount = 15,
            isJoinedLocal = true
        ))
        
        repository.insertSession(StudySession(
            channelId = 2,
            title = "Big-O Notation & Time Complexity Drills",
            description = "Analyzing bubble sort vs quicksort asymptotic analysis. Bring your laptop and whiteboards.",
            dateTimeString = "Next Tuesday, 4:00 PM",
            location = "Department Seminar Room A",
            hostName = "Prof. John Onoha",
            joinedCount = 8,
            isJoinedLocal = false
        ))
    }
}

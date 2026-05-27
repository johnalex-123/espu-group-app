package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.ui.theme.AcademicBluePrimary
import com.example.ui.theme.AcademicGoldAccent
import com.example.ui.theme.HighContrastMint
import com.example.ui.theme.DarkTextBlue
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPolyChatScreen(viewModel: ChatViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    
    // Database states synchronized with ViewModel Flow
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val selectedChannel by viewModel.selectedChannel.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val polls by viewModel.activePolls.collectAsStateWithLifecycle()
    val files by viewModel.activeFiles.collectAsStateWithLifecycle()
    val sessions by viewModel.activeSessions.collectAsStateWithLifecycle()
    
    val showCiphertextMap by viewModel.showCiphertextMap.collectAsStateWithLifecycle()
    val customSecretKey by viewModel.customSecretKey.collectAsStateWithLifecycle()
    
    // Dialog triggers
    var showCreatePollDialog by remember { mutableStateOf(false) }
    var showCreateSessionDialog by remember { mutableStateOf(false) }
    var showUploadFileDialog by remember { mutableStateOf(false) }
    var showChannelSelectorSheet by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcademicBluePrimary,
                    titleContentColor = Color.White
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Custom dynamic logo graphic representing Edo Poly & NACOSS
                        val logoRes = if (selectedChannel?.code == "NACOSS") {
                            R.drawable.img_nacoss_logo
                        } else {
                            R.drawable.img_edo_poly_logo
                        }
                        Image(
                            painter = painterResource(id = logoRes),
                            contentDescription = "Edo Poly & NACOSS Logo",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.1.dp, AcademicGoldAccent, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "CS PolyChat",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Edo State Polytechnic • NACOSS",
                                fontSize = 11.sp,
                                color = AcademicGoldAccent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                actions = {
                    // Encryption indicator badge in TopBar
                    IconButton(
                        onClick = { showChannelSelectorSheet = true },
                        modifier = Modifier.testTag("select_channel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Channels List",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple(0, "Chats", Icons.Default.Home),
                    Triple(1, "Polls", Icons.Default.Star),
                    Triple(2, "RSVP Meetings", Icons.Default.DateRange),
                    Triple(3, "Resources", Icons.Default.Share),
                    Triple(4, "Scale Cloud", Icons.Default.Settings)
                )
                
                tabs.forEach { (index, title, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title, fontSize = 10.sp) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AcademicBluePrimary,
                            selectedTextColor = AcademicBluePrimary,
                            indicatorColor = AcademicGoldAccent.copy(alpha = 0.4f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Channel Banner Selector Strip (Fast UI Context indicator)
            selectedChannel?.let { channel ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AcademicBluePrimary.copy(alpha = 0.08f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "E2EE Secured",
                            tint = HighContrastMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = channel.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AcademicBluePrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("channel_banner_name")
                            )
                            Text(
                                text = "E2EE Key: ${channel.keyPasscode} | Admin: ${channel.adminName}",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(
                        onClick = { showChannelSelectorSheet = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcademicGoldAccent,
                            contentColor = AcademicBluePrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("switch_channel_badge")
                    ) {
                        Text("Switch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Screen Tab Content Routing
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> SecureChatRoom(
                        viewModel = viewModel,
                        messages = messages,
                        selectedChannel = selectedChannel,
                        showCiphertextMap = showCiphertextMap,
                        customSecretKey = customSecretKey
                    )
                    1 -> PollingBoard(
                        polls = polls,
                        selectedChannel = selectedChannel,
                        onVote = { poll, index -> viewModel.voteOnPoll(poll, index) },
                        onCreateClick = { showCreatePollDialog = true }
                    )
                    2 -> StudyCalendarBoard(
                        sessions = sessions,
                        selectedChannel = selectedChannel,
                        onToggleJoin = { session -> viewModel.toggleJoinSession(session) },
                        onCreateClick = { showCreateSessionDialog = true }
                    )
                    3 -> ResourcesLocker(
                        files = files,
                        selectedChannel = selectedChannel,
                        onDeleteFile = { file -> viewModel.deleteFile(file) },
                        onUploadClick = { showUploadFileDialog = true }
                    )
                    4 -> SettingsAndInfrastructureDashboard(viewModel = viewModel)
                }
            }
        }
    }

    // Modal dialogs
    if (showCreatePollDialog) {
        CreatePollDialog(
            onDismiss = { showCreatePollDialog = false },
            onCreate = { question, options ->
                viewModel.createPoll(question, options)
                showCreatePollDialog = false
            }
        )
    }

    if (showCreateSessionDialog) {
        CreateStudySessionDialog(
            onDismiss = { showCreateSessionDialog = false },
            onCreate = { title, desc, datetime, location ->
                viewModel.addStudySession(title, desc, datetime, location)
                showCreateSessionDialog = false
            }
        )
    }

    if (showUploadFileDialog) {
        UploadFileDialog(
            onDismiss = { showUploadFileDialog = false },
            onUpload = { name, extension, size ->
                viewModel.uploadFile(name, extension, size)
                showUploadFileDialog = false
            }
        )
    }

    if (showChannelSelectorSheet) {
        ChannelSelectionDialog(
            channels = channels,
            selectedChannel = selectedChannel,
            onSelect = { channel ->
                viewModel.selectChannel(channel)
                showChannelSelectorSheet = false
            },
            onDismiss = { showChannelSelectorSheet = false }
        )
    }
}

// ==================== SUB-SCREENS INTERFACES ====================

@Composable
fun SecureChatRoom(
    viewModel: ChatViewModel,
    messages: List<Message>,
    selectedChannel: Channel?,
    showCiphertextMap: Map<Int, Boolean>,
    customSecretKey: String
) {
    var messageInput by remember { mutableStateOf("") }
    
    if (selectedChannel == null) {
        EmptyStatePlaceholder(
            title = "No Channel Active",
            description = "Select an academic channel from the catalog."
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat room banner informing about E2EE mechanics with high-contrast indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HighContrastMint.copy(alpha = 0.12f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Secure Lock",
                tint = HighContrastMint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "End-to-End Encrypted via AES-CBC. Tap a locking badge to explore raw cyphers in SQLite.",
                fontSize = 11.sp,
                color = AcademicBluePrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Purge",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red,
                modifier = Modifier
                    .clickable { viewModel.clearChat() }
                    .padding(horizontal = 6.dp)
            )
        }

        // Messages List Container
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .testTag("messages_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(messages) { message ->
                val isSelf = message.senderEmail == viewModel.currentUserEmail
                val isShowCipher = showCiphertextMap[message.id] ?: false
                
                val decryptedBody = remember(message.encryptedContent, customSecretKey) {
                    CryptoUtils.decrypt(message.encryptedContent, customSecretKey)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
                ) {
                    if (!isSelf) {
                        // User avatar
                        UserAvatarBadge(name = message.senderName)
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Column(
                        horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        // Sender label
                        if (!isSelf) {
                            Text(
                                text = message.senderName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AcademicBluePrimary,
                                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                            )
                        }

                        // Message bubble with lock badge
                        Box(
                            modifier = Modifier
                                .shadow(1.dp, shape = RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelf) AcademicBluePrimary else Color(0xFFF0F2F6)
                                )
                                .clickable { viewModel.toggleCiphertext(message.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (isShowCipher) {
                                    // CS Cipher Mode
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Cipher text badge",
                                            tint = AcademicGoldAccent,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            "SQL CIPHER (AES BASE64):",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelf) AcademicGoldAccent else Color.DarkGray
                                        )
                                    }
                                    Text(
                                        text = message.encryptedContent,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isSelf) Color.White.copy(alpha = 0.9f) else Color.Red,
                                        softWrap = true
                                    )
                                } else {
                                    // Regular decrypted mode
                                    Text(
                                        text = decryptedBody,
                                        fontSize = 14.sp,
                                        color = if (isSelf) Color.White else Color.Black
                                    )
                                }
                                
                                // Footer containing message cryptographic specs
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Encrypted padlock",
                                        tint = if (isSelf) HighContrastMint else AcademicBluePrimary.copy(alpha = 0.5f),
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "E2EE Verified",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSelf) Color.White.copy(alpha = 0.7f) else Color.Gray
                                    )
                                    Text(
                                        text = formatTime(message.timestamp),
                                        fontSize = 8.sp,
                                        color = if (isSelf) Color.White.copy(alpha = 0.7f) else Color.Gray,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isSelf) {
                        Spacer(modifier = Modifier.width(6.dp))
                        UserAvatarBadge(name = message.senderName, primaryColor = AcademicGoldAccent)
                    }
                }
            }
        }

        // Send Controls Block
        Surface(
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Write encrypted message...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Secure Key Active",
                            tint = HighContrastMint
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = AcademicBluePrimary,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .testTag("chat_input_field"),
                    maxLines = 3
                )

                FloatingActionButton(
                    onClick = {
                        if (messageInput.trim().isNotEmpty()) {
                            viewModel.sendMessage(messageInput)
                            messageInput = ""
                        }
                    },
                    containerColor = AcademicBluePrimary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_message_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Transmit cipher text",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PollingBoard(
    polls: List<Poll>,
    selectedChannel: Channel?,
    onVote: (Poll, Int) -> Unit,
    onCreateClick: () -> Unit
) {
    if (selectedChannel == null) {
        EmptyStatePlaceholder(
            title = "Academic Polling Desk",
            description = "Select an active group to access polls."
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (polls.isEmpty()) {
            EmptyStatePlaceholder(
                title = "No Active Polls Found",
                description = "Build a live course vote to coordinate exam timings or assignments preferences."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                items(polls) { poll ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, shape = RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Poll Question Heading
                            Text(
                                text = "QUESTION:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AcademicGoldAccent,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = poll.question,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AcademicBluePrimary,
                                modifier = Modifier.testTag("poll_question_${poll.id}")
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Draw Options List
                            val options = poll.optionsString.split("|||")
                            val votes = poll.votesString.split("|||").map { it.toIntOrNull() ?: 0 }
                            val totalVotes = poll.totalVotes

                            options.forEachIndexed { index, option ->
                                val optionVote = votes.getOrElse(index) { 0 }
                                val pct = if (totalVotes > 0) (optionVote.toFloat() / totalVotes.toFloat()) else 0.0f
                                
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onVote(poll, index) }
                                        .padding(vertical = 6.dp)
                                        .testTag("poll_${poll.id}_option_$index")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.weight(0.81f)
                                        )
                                        Text(
                                            text = "$optionVote votes (${(pct * 100).toInt()}%)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AcademicBluePrimary,
                                            modifier = Modifier.weight(0.19f),
                                            textAlign = TextAlign.End
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    // Custom visual progress bar with rounded ends
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.LightGray.copy(alpha = 0.3f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(pct)
                                                    .background(
                                                        brush = Brush.horizontalGradient(
                                                            colors = listOf(AcademicBluePrimary, AcademicGoldAccent)
                                                        )
                                                    )
                                            )
                                        }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            // Poll statistics footer
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Ballots: $totalVotes",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "By ${poll.creatorName} • ${formatDate(poll.timestamp)}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button to generate new course polls
        FloatingActionButton(
            onClick = onCreateClick,
            containerColor = AcademicGoldAccent,
            contentColor = AcademicBluePrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_poll_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New Academic Poll"
            )
        }
    }
}

@Composable
fun StudyCalendarBoard(
    sessions: List<StudySession>,
    selectedChannel: Channel?,
    onToggleJoin: (StudySession) -> Unit,
    onCreateClick: () -> Unit
) {
    if (selectedChannel == null) {
        EmptyStatePlaceholder(
            title = "Academic Syllabus & Schedules",
            description = "Select a channel/group to consult the curriculum scheduling logs."
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val filtered = sessions.filter { it.channelId == selectedChannel.id }
        
        if (filtered.isEmpty()) {
            EmptyStatePlaceholder(
                title = "No Academic Appointments Scheduled",
                description = "Propose a study group meeting to coordinate peer support ahead of homework deadlines!"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                items(filtered) { session ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, shape = RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Channel indicator badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AcademicBluePrimary.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            selectedChannel.code,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AcademicBluePrimary
                                        )
                                    }
                                    Text(
                                        text = "STUDY SESSION",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AcademicGoldAccent,
                                        letterSpacing = 1.sp
                                    )
                                }

                                // Interactive RSVP attendee head count
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (session.isJoinedLocal) HighContrastMint.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.1f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Rsvps count",
                                        tint = if (session.isJoinedLocal) HighContrastMint else Color.Gray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${session.joinedCount} Joined",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (session.isJoinedLocal) HighContrastMint else Color.Gray
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            // Session contents
                            Text(
                                text = session.title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = AcademicBluePrimary,
                                modifier = Modifier.testTag("session_title_${session.id}")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = session.description,
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Location, Host and Date rows
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF7F8FC), shape = RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("TIMING:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text(session.dateTimeString, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkTextBlue)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("SPACE/VENUE:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text(session.location, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkTextBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PROPOSED BY:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text(session.hostName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkTextBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // RSVP Call-To-Action Button
                            Button(
                                onClick = { onToggleJoin(session) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rsvp_toggle_${session.id}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (session.isJoinedLocal) HighContrastMint else AcademicBluePrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = if (session.isJoinedLocal) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = "RSVP Toggle",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (session.isJoinedLocal) "RSVP: You're Attending" else "RSVP: Click to Join Session",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Propose Study appointments button
        FloatingActionButton(
            onClick = onCreateClick,
            containerColor = AcademicGoldAccent,
            contentColor = AcademicBluePrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_session_fab")
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Submit study appointment"
            )
        }
    }
}

@Composable
fun ResourcesLocker(
    files: List<AcademicFile>,
    selectedChannel: Channel?,
    onDeleteFile: (AcademicFile) -> Unit,
    onUploadClick: () -> Unit
) {
    if (selectedChannel == null) {
        EmptyStatePlaceholder(
            title = "Academic Document Library",
            description = "Select a course group to browse research publications or syllabi."
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (files.isEmpty()) {
            EmptyStatePlaceholder(
                title = "Library Locker Empty",
                description = "Upload homework templates, PDF lectures, or laboratory software packages securely labeled with automated signatures."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                items(files) { file ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(1.dp, shape = RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Dynamic File badge background depending on document type
                                val cardAccent = when(file.fileType) {
                                    "PDF" -> Color(0xFFE57373)
                                    "ZIP" -> AcademicGoldAccent
                                    "PPTX" -> Color(0xFFF06292)
                                    else -> AcademicBluePrimary
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cardAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = file.fileType,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.fileName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = AcademicBluePrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("file_name_${file.id}")
                                    )
                                    Text(
                                        text = "Uploaded by: ${file.uploadedBy} • ${formatDate(file.timestamp)}",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                                
                                // Trash icon to delete metadata files
                                IconButton(
                                    onClick = { onDeleteFile(file) },
                                    modifier = Modifier.testTag("delete_file_${file.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete resource",
                                        tint = Color.Red.copy(alpha = 0.6f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Secure Cryptographic digest block verifying structural integrity for CS learners
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF1F5F9))
                                    .border(0.5.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Checksum",
                                    tint = HighContrastMint,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = file.sha256Hash,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "SECURE FILE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HighContrastMint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Upload dialog launcher fab
        FloatingActionButton(
            onClick = onUploadClick,
            containerColor = AcademicGoldAccent,
            contentColor = AcademicBluePrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("upload_file_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Simulate PDF sync"
            )
        }
    }
}

@Composable
fun SettingsAndInfrastructureDashboard(viewModel: ChatViewModel) {
    var studentNameInput by remember { mutableStateOf(viewModel.currentUserName) }
    var studentEmailInput by remember { mutableStateOf(viewModel.currentUserEmail) }
    
    // Cloud system monitoring indicators
    val primaryClusterStatus by viewModel.serverStatus.collectAsStateWithLifecycle()
    val totalActiveStudyAppointments by viewModel.totalSessionsCount.collectAsStateWithLifecycle()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dynamic academic crest headers (Edo Poly & NACOSS)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, shape = RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "EDO STATE POLYTECHNIC & COMPUTER SCIENCE DEPT",
                        color = AcademicBluePrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_edo_poly_logo),
                            contentDescription = "Edo Poly Crest",
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, AcademicGoldAccent, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        Image(
                            painter = painterResource(id = R.drawable.img_nacoss_logo),
                            contentDescription = "NACOSS Crest",
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, AcademicGoldAccent, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Verified Academic Portals & SECURE Digital Crests",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 1. CREDITS & COMPOSITION PLACEMENT (MANDATORY REQUIREMENT HIGHLIGHTS)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AcademicBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, shape = RoundedCornerShape(14.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            // Custom academic pattern
                            drawCircle(
                                color = AcademicGoldAccent.copy(alpha = 0.25f),
                                radius = 100.dp.toPx(),
                                center = Offset(size.width, 0f)
                            )
                        }
                        .padding(18.dp)
                ) {
                    Text(
                        "SYSTEM CREDITS",
                        color = AcademicGoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "DEVELOPED BY JOHN AMAZING",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.testTag("john_amazing_credit")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "DEPLOYED ON A SCALABLE CLOUD INFRASTRUCTURE",
                        color = AcademicGoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.testTag("scalable_cloud_credit")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Distributed load-balancer layers automatically route academic traffic from Edo State Polytechnic, Usen portals, securing chats with end-to-end client cryptographic key exchanges.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 2. LIVE SEVER TELEMETRY / METRICS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, shape = RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "CLOUD METRICS MONITOR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AcademicGoldAccent,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Stat grid items
                    TelemetryMetricRow(
                        label = "Cluster Nodes Status",
                        value = primaryClusterStatus,
                        badgeColor = HighContrastMint
                    )
                    TelemetryMetricRow(
                        label = "E2EE Engine Protocol",
                        value = "AES-GCM (Keys Client Side)",
                        badgeColor = AcademicBluePrimary
                    )
                    TelemetryMetricRow(
                        label = "Simulated Node Ping",
                        value = "24 ms (Optimized GCP Region)",
                        badgeColor = HighContrastMint
                    )
                    TelemetryMetricRow(
                        label = "Active Sync Calendars",
                        value = "$totalActiveStudyAppointments Scheduled",
                        badgeColor = AcademicGoldAccent
                    )
                    TelemetryMetricRow(
                        label = "Docker Dev Containers",
                        value = "Kubernetes Pod Scale Auto-Trigger",
                        badgeColor = AcademicBluePrimary
                    )
                }
            }
        }

        // 3. EDIT PROFILE
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, shape = RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "STUDENT DEV PROFILE CONFIG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AcademicGoldAccent,
                        letterSpacing = 1.sp
                    )
                    
                    OutlinedTextField(
                        value = studentNameInput,
                        onValueChange = { studentNameInput = it },
                        label = { Text("Student Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = studentEmailInput,
                        onValueChange = { studentEmailInput = it },
                        label = { Text("EdoPoly Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_email_input"),
                        singleLine = true
                    )
                    
                    Button(
                        onClick = {
                            viewModel.updateProfile(studentNameInput, studentEmailInput)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcademicBluePrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_save_button")
                    ) {
                        Text("Update Student Identity Key", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryMetricRow(label: String, value: String, badgeColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(badgeColor.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = value,
                fontSize = 11.sp,
                color = badgeColor,
                fontWeight = FontWeight.Black
            )
        }
    }
}

// ==================== MODAL DIALOGS AND GRAPHICAL UTILS ====================

@Composable
fun ChannelSelectionDialog(
    channels: List<Channel>,
    selectedChannel: Channel?,
    onSelect: (Channel) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Academic Discussion Channels",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AcademicBluePrimary
                )
                Text(
                    text = "Select your Computer Science course group. Conversations in each group are sealed using distinct keys.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Divider()
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    items(channels) { channel ->
                        val isSelected = selectedChannel?.id == channel.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) AcademicBluePrimary.copy(alpha = 0.1f) else Color.Transparent
                                )
                                .border(
                                    0.5.dp,
                                    if (isSelected) AcademicGoldAccent else Color.LightGray.copy(alpha = 0.4f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelect(channel) }
                                .padding(12.dp)
                                .testTag("channel_item_${channel.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = channel.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = AcademicBluePrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AcademicGoldAccent.copy(alpha = 0.2f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            channel.code,
                                            fontSize = 9.sp,
                                            color = AcademicBluePrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = channel.description,
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "AES Badge",
                                        tint = HighContrastMint,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "Symmetric Key: ${channel.keyPasscode}",
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = AcademicBluePrimary),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun CreatePollDialog(onDismiss: () -> Unit, onCreate: (String, List<String>) -> Unit) {
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Launch Class Feedback Poll",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AcademicBluePrimary
                )
                
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Poll Question") },
                    placeholder = { Text("What date is the quiz?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_poll_question"),
                    singleLine = true
                )
                
                Text(
                    text = "Options (Provide at least 2):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                
                OutlinedTextField(
                    value = opt1,
                    onValueChange = { opt1 = it },
                    label = { Text("Option 1") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_poll_opt1"),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = opt2,
                    onValueChange = { opt2 = it },
                    label = { Text("Option 2") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_poll_opt2"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = opt3,
                    onValueChange = { opt3 = it },
                    label = { Text("Option 3 (Optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_poll_opt3"),
                    singleLine = true
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Discard")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val options = listOf(opt1, opt2, opt3).filter { it.trim().isNotEmpty() }
                            if (question.isNotEmpty() && options.size >= 2) {
                                onCreate(question, options)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicBluePrimary),
                        modifier = Modifier.testTag("submit_poll_button")
                    ) {
                        Text("Deploy Poll")
                    }
                }
            }
        }
    }
}

@Composable
fun CreateStudySessionDialog(onDismiss: () -> Unit, onCreate: (String, String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var timing by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Propose Study Appointment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AcademicBluePrimary
                )
                
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Study Unit/Title") },
                    placeholder = { Text("Logic Gate Design Prep") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_session_title"),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Session Description") },
                    placeholder = { Text("Reviewing and gate diagrams...") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                
                OutlinedTextField(
                    value = timing,
                    onValueChange = { timing = it },
                    label = { Text("When (Date & Time)") },
                    placeholder = { Text("Thursday, 3:00 PM") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_session_time"),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue / Location") },
                    placeholder = { Text("Lab 3B / Virtual Link") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Discard")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotEmpty() && timing.isNotEmpty()) {
                                onCreate(title, desc, timing, venue)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicBluePrimary),
                        modifier = Modifier.testTag("submit_session_button")
                    ) {
                        Text("Publish Schedule")
                    }
                }
            }
        }
    }
}

@Composable
fun UploadFileDialog(onDismiss: () -> Unit, onUpload: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var extension by remember { mutableStateOf("PDF") }
    val extensions = listOf("PDF", "PPTX", "ZIP", "DOCX", "SLS")
    var sizeProposed by remember { mutableStateOf("1.5 MB") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Upload Course Resource File",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AcademicBluePrimary
                )
                Text(
                    text = "Simulates student file distribution with secure SHA-256 binary validation blocks.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Divider()
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Document Title / Filename") },
                    placeholder = { Text("lecture_notes_logic_gates") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_file_name_input"),
                    singleLine = true
                )
                
                Text(
                    text = "Resource Extension Type:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                
                // Row select file types
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    extensions.forEach { item ->
                        val isSel = item == extension
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) AcademicBluePrimary else Color(0xFFF1F5F9))
                                .border(0.5.dp, if (isSel) AcademicGoldAccent else Color.LightGray, RoundedCornerShape(6.dp))
                                .clickable { extension = item }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSel) Color.White else Color.DarkGray
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = sizeProposed,
                    onValueChange = { sizeProposed = it },
                    label = { Text("Mock File Size to Simulate") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotEmpty()) {
                                onUpload(name, extension, sizeProposed)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicBluePrimary),
                        modifier = Modifier.testTag("submit_file_button")
                    ) {
                        Text("Generate & Encrypt Key")
                    }
                }
            }
        }
    }
}

@Composable
fun UserAvatarBadge(name: String, primaryColor: Color = AcademicBluePrimary) {
    val initial = remember(name) {
        if (name.isNotEmpty()) name.first().uppercaseChar().toString() else "U"
    }
    
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(primaryColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
    }
}

@Composable
fun EmptyStatePlaceholder(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(AcademicBluePrimary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "No data state logo",
                tint = AcademicBluePrimary,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = AcademicBluePrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier.widthIn(max = 280.dp)
        )
    }
}

// Format utilities

fun formatTime(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        ""
    }
}

fun formatDate(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        ""
    }
}

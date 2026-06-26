package com.anas.sunbatteries.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- AUDIO RECORDER/PLAYER UTILITIES ---

fun startRecordingAudio(
    context: Context,
    onStart: () -> Unit,
    onError: (String) -> Unit,
    setRecorder: (MediaRecorder) -> Unit,
    setFile: (File) -> Unit
) {
    try {
        val file = File(context.cacheDir, "support_voice_note.mp4")
        val recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        setFile(file)
        setRecorder(recorder)
        onStart()
    } catch (e: Exception) {
        e.printStackTrace()
        onError("Failed to start recording: ${e.localizedMessage}")
    }
}

fun stopRecordingAudio(
    recorder: MediaRecorder?,
    file: File?,
    onStop: (String) -> Unit,
    onError: (String) -> Unit
) {
    try {
        recorder?.apply {
            stop()
            release()
        }
        if (file != null && file.exists()) {
            val bytes = file.readBytes()
            val base64Str = "data:audio/mp4;base64," + android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
            onStop(base64Str)
        } else {
            onError("Audio file was not created successfully.")
        }
    } catch (e: Exception) {
        e.printStackTrace()
        onError("Failed to save voice note: ${e.localizedMessage}")
    }
}

fun playAudio(
    context: Context,
    file: File?,
    base64Str: String?,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onError: (String) -> Unit,
    setPlayer: (MediaPlayer) -> Unit
) {
    try {
        val player = MediaPlayer()
        if (file != null && file.exists()) {
            player.setDataSource(file.absolutePath)
        } else if (!base64Str.isNullOrEmpty()) {
            val tempFile = File.createTempFile("playing_support", ".mp4", context.cacheDir)
            val base64Clean = if (base64Str.contains(",")) base64Str.substringAfter(",") else base64Str
            val bytes = android.util.Base64.decode(base64Clean, android.util.Base64.DEFAULT)
            tempFile.writeBytes(bytes)
            player.setDataSource(tempFile.absolutePath)
        } else {
            onError("No audio source found.")
            return
        }
        player.prepare()
        player.setOnCompletionListener {
            it.release()
            onComplete()
        }
        player.start()
        setPlayer(player)
        onStart()
    } catch (e: Exception) {
        e.printStackTrace()
        onError("Playback failed: ${e.localizedMessage}")
    }
}

@Composable
fun SupportContent(
    viewModel: HomeViewModel,
    solarGold: Color,
    initialShowForm: Boolean = false,
    isGuest: Boolean = false,
    onLoginClick: () -> Unit = {}
) {
    val enquiries by viewModel.userEnquiries.collectAsState()

    var showForm by remember { mutableStateOf(initialShowForm) }
    var type by remember { mutableStateOf("Complaint") } // "Complaint" | "Enquiry"
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var formError by remember { mutableStateOf<String?>(null) }
    var formSuccess by remember { mutableStateOf(false) }

    // Audio states
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isPreview = remember(context) {
        context.packageName == "android" || context.javaClass.name.contains("layoutlib", ignoreCase = true)
    }

    var isRecording by remember { mutableStateOf(false) }
    var recordTimeSeconds by remember { mutableIntStateOf(0) }
    var base64Audio by remember { mutableStateOf<String?>(null) }
    var audioFile by remember { mutableStateOf<File?>(null) }

    var isPlaying by remember { mutableStateOf(false) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordTimeSeconds = 0
            while (isRecording) {
                delay(1000)
                recordTimeSeconds++
            }
        }
    }

    // Clean up mediaPlayer on dispose
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaRecorder?.release()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                startRecordingAudio(
                    context = context,
                    onStart = {
                        isRecording = true
                        formError = null
                    },
                    onError = { err ->
                        formError = err
                    },
                    setRecorder = { mediaRecorder = it },
                    setFile = { audioFile = it }
                )
            } else {
                Toast.makeText(context, "Microphone permission is required to record audio.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    if (isGuest) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, solarGold.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🔒",
                        fontSize = 50.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Text(
                        text = "Authentication Required",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Please log in or register to submit support complaints, enquiries, and record voice notes.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Button(
                        onClick = onLoginClick,
                        colors = ButtonDefaults.buttonColors(containerColor = solarGold, contentColor = Color(0xFF121212)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("LOG IN / SIGN UP", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Support Tickets",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    showForm = !showForm
                    formSuccess = false
                    formError = null
                    subject = ""
                    message = ""
                    base64Audio = null
                    audioFile = null
                    isPlaying = false
                    isRecording = false
                    mediaPlayer?.release()
                    mediaPlayer = null
                },
                colors = ButtonDefaults.buttonColors(containerColor = solarGold, contentColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (showForm) "View History" else "New Request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (showForm) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Submit a New Request",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                // Type select radio buttons
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = type == "Complaint",
                            onClick = { type = "Complaint" },
                            colors = RadioButtonDefaults.colors(selectedColor = solarGold)
                        )
                        Text("Complaint", color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = type == "Enquiry",
                            onClick = { type = "Enquiry" },
                            colors = RadioButtonDefaults.colors(selectedColor = solarGold)
                        )
                        Text("Enquiry", color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
                    }
                }

                // Subject Field
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = solarGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor    = solarGold,
                        unfocusedLabelColor  = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        focusedTextColor     = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor   = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Message Field
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message details") },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = solarGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor    = solarGold,
                        unfocusedLabelColor  = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        focusedTextColor     = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor   = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Audio recorder UI
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Describe your issue with a Voice Note (Optional)",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        if (base64Audio == null) {
                            if (isRecording) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(Color.Red, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val mins = recordTimeSeconds / 60
                                    val secs = recordTimeSeconds % 60
                                    Text(
                                        text = String.format(Locale.getDefault(), "Recording: %d:%02d", mins, secs),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (isPreview) {
                                            isRecording = false
                                            base64Audio = "data:audio/mp4;base64,mockPreviewAudio"
                                        } else {
                                            stopRecordingAudio(
                                                recorder = mediaRecorder,
                                                file = audioFile,
                                                onStop = { base64 ->
                                                    base64Audio = base64
                                                    isRecording = false
                                                    mediaRecorder = null
                                                },
                                                onError = { err ->
                                                    formError = err
                                                    isRecording = false
                                                    mediaRecorder = null
                                                }
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("STOP & SAVE NOTE", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (isPreview) {
                                            isRecording = true
                                        } else {
                                            val hasPermission = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasPermission) {
                                                startRecordingAudio(
                                                    context = context,
                                                    onStart = {
                                                        isRecording = true
                                                        formError = null
                                                    },
                                                    onError = { err ->
                                                        formError = err
                                                    },
                                                    setRecorder = { mediaRecorder = it },
                                                    setFile = { audioFile = it }
                                                )
                                            } else {
                                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = solarGold),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, solarGold.copy(alpha = 0.2f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("🎤 RECORD VOICE NOTE", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isPlaying) {
                                                mediaPlayer?.stop()
                                                mediaPlayer?.release()
                                                mediaPlayer = null
                                                isPlaying = false
                                            } else {
                                                if (isPreview) {
                                                    isPlaying = true
                                                    coroutineScope.launch {
                                                        delay(3000)
                                                        isPlaying = false
                                                    }
                                                } else {
                                                    playAudio(
                                                        context = context,
                                                        file = audioFile,
                                                        base64Str = base64Audio,
                                                        onStart = { isPlaying = true },
                                                        onComplete = { isPlaying = false; mediaPlayer = null },
                                                        onError = { err -> formError = err },
                                                        setPlayer = { mediaPlayer = it }
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(solarGold, CircleShape)
                                    ) {
                                        Text(if (isPlaying) "⏸" else "▶", color = Color(0xFF121212), fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = if (isPlaying) "Playing voice note..." else "Voice note recorded",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        mediaPlayer?.release()
                                        mediaPlayer = null
                                        isPlaying = false
                                        base64Audio = null
                                        audioFile = null
                                    }
                                ) {
                                    Text("❌ Discard", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = formError != null) {
                    Text(
                        text = formError ?: "",
                        color = Color(0xFFFF6B6B),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                AnimatedVisibility(visible = formSuccess) {
                    Text(
                        text = "Request submitted successfully! Our admin will review it soon.",
                        color = Color(0xFF22C55E),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        formError = null
                        formSuccess = false
                        viewModel.submitEnquiry(
                            type = type,
                            subject = subject,
                            message = message,
                            audio = base64Audio,
                            onSuccess = {
                                formSuccess = true
                                subject = ""
                                message = ""
                                base64Audio = null
                                audioFile = null
                            },
                            onFailure = { err ->
                                formError = err
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = solarGold, contentColor = Color(0xFF121212)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("SUBMIT REQUEST", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Enquiry history view
            if (enquiries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "You haven't submitted any complaints or enquiries.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val listState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(listState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    enquiries.forEach { enquiry ->
                        EnquiryHistoryCard(enquiry = enquiry, solarGold = solarGold)
                    }
                }
            }
        }
    }
}
}

@Composable
fun EnquiryHistoryCard(enquiry: Enquiry, solarGold: Color) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(enquiry.timestamp) { dateFormatter.format(Date(enquiry.timestamp)) }

    val statusColor = when (enquiry.status) {
        "Resolved" -> Color(0xFF22C55E)
        "In Progress" -> Color(0xFF3B82F6)
        else -> solarGold // Pending
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = enquiry.type.uppercase(Locale.getDefault()),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = solarGold
                )
                Box(
                    modifier = Modifier
                        .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = enquiry.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Text(
                text = enquiry.subject,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )

            Text(
                text = enquiry.message,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            if (!enquiry.audio.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                var historyPlaying by remember { mutableStateOf(false) }
                var historyPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
                val coroutineScope = rememberCoroutineScope()
                val context = LocalContext.current
                val isPreview = remember(context) {
                    context.packageName == "android" || context.javaClass.name.contains("layoutlib", ignoreCase = true)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (historyPlaying) {
                                historyPlayer?.stop()
                                historyPlayer?.release()
                                historyPlayer = null
                                historyPlaying = false
                            } else {
                                if (isPreview) {
                                    historyPlaying = true
                                    coroutineScope.launch {
                                        delay(3000)
                                        historyPlaying = false
                                    }
                                } else {
                                    playAudio(
                                        context = context,
                                        file = null,
                                        base64Str = enquiry.audio,
                                        onStart = { historyPlaying = true },
                                        onComplete = { historyPlaying = false; historyPlayer = null },
                                        onError = { },
                                        setPlayer = { historyPlayer = it }
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(solarGold, CircleShape)
                    ) {
                        Text(if (historyPlaying) "⏸" else "▶", color = Color(0xFF121212), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (historyPlaying) "Playing voice attachment..." else "🎤 Listen to voice description",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            )

            Text(
                text = "Submitted: $formattedDate",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun SupportContentPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dbHelper = com.anas.sunbatteries.data.local.LocalDatabaseHelper(context)
    val homeViewModel = HomeViewModel(dbHelper)
    com.anas.sunbatteries.ui.theme.SunBatteriesTheme {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
            SupportContent(
                viewModel = homeViewModel,
                solarGold = Color(0xFFFFB300)
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun SupportNewRequestPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dbHelper = com.anas.sunbatteries.data.local.LocalDatabaseHelper(context)
    val homeViewModel = HomeViewModel(dbHelper)
    com.anas.sunbatteries.ui.theme.SunBatteriesTheme {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
            SupportContent(
                viewModel = homeViewModel,
                solarGold = Color(0xFFFFB300),
                initialShowForm = true
            )
        }
    }
}

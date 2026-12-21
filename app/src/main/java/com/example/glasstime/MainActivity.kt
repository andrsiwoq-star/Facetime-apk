package com.example.glasstime

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

private data class GlassContact(
    val id: Int,
    val name: String,
    val detail: String,
    val tint: Color
)

private enum class ScreenMode {
    HOME,
    CALLING_TEST,
    INCOMING_TEST,
    AUTO_ANSWER_TEST,
    ACTIVE_CALL
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                GlassTimeApp()
            }
        }
    }
}

@Composable
private fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.clip(shape),
        shape = shape,
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.58f),
                    Color.White.copy(alpha = 0.14f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.05f)
                    )
                )
            )
        ) {
            content()
        }
    }
}

@Composable
private fun GlassTimeApp() {
    val context = LocalContext.current
    val contacts = remember {
        listOf(
            GlassContact(1, "Verity", "FaceTime Video", Color(0xFF23324D)),
            GlassContact(2, "Alex", "Today · 9:30 AM", Color(0xFF33264A)),
            GlassContact(3, "Tablet", "FaceTime Video", Color(0xFF3A2438)),
            GlassContact(4, "Group", "3 People", Color(0xFF1F383C))
        )
    }

    var selectedContact by remember { mutableStateOf(contacts.first()) }
    var screenMode by remember { mutableStateOf(ScreenMode.HOME) }
    var showTestMenu by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("FaceTime Ready") }

    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasContactsPermission = granted
        statusText = if (granted) "Contacts Enabled" else "Contacts Off"
    }

    LaunchedEffect(screenMode, selectedContact) {
        when (screenMode) {
            ScreenMode.CALLING_TEST -> {
                statusText = "Calling ${selectedContact.name}..."
                delay(1800L)
                if (screenMode == ScreenMode.CALLING_TEST) {
                    screenMode = ScreenMode.ACTIVE_CALL
                    statusText = "Connected · ${selectedContact.name}"
                }
            }

            ScreenMode.AUTO_ANSWER_TEST -> {
                statusText = "Auto-answering ${selectedContact.name}..."
                delay(2000L)
                if (screenMode == ScreenMode.AUTO_ANSWER_TEST) {
                    screenMode = ScreenMode.ACTIVE_CALL
                    statusText = "Answered · ${selectedContact.name}"
                }
            }

            else -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF162033),
                        Color(0xFF090C12),
                        Color(0xFF22142F)
                    )
                )
            )
    ) {
        when (screenMode) {
            ScreenMode.HOME -> {
                HomeScreen(
                    contacts = contacts,
                    statusText = statusText,
                    hasContactsPermission = hasContactsPermission,
                    showTestMenu = showTestMenu,
                    onToggleMenu = { showTestMenu = !showTestMenu },
                    onRequestContacts = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onCallingTest = { contact ->
                        showTestMenu = false
                        selectedContact = contact
                        screenMode = ScreenMode.CALLING_TEST
                    },
                    onIncomingTest = { contact ->
                        showTestMenu = false
                        selectedContact = contact
                        statusText = "Incoming from ${contact.name}"
                        screenMode = ScreenMode.INCOMING_TEST
                    },
                    onAutoAnswerTest = { contact ->
                        showTestMenu = false
                        selectedContact = contact
                        screenMode = ScreenMode.AUTO_ANSWER_TEST
                    }
                )
            }

            ScreenMode.CALLING_TEST -> {
                CallPromptBox(
                    title = "FaceTime Video",
                    contactName = selectedContact.name,
                    subtitle = "Connecting...",
                    showAnswer = false,
                    onAnswer = { screenMode = ScreenMode.ACTIVE_CALL },
                    onDismiss = {
                        screenMode = ScreenMode.HOME
                        statusText = "Call Cancelled"
                    }
                )
            }

            ScreenMode.INCOMING_TEST, ScreenMode.AUTO_ANSWER_TEST -> {
                CallPromptBox(
                    title = if (screenMode == ScreenMode.AUTO_ANSWER_TEST) {
                        "Incoming · Auto-Answer 2s"
                    } else {
                        "Incoming FaceTime"
                    },
                    contactName = selectedContact.name,
                    subtitle = "Video Call",
                    showAnswer = true,
                    onAnswer = {
                        screenMode = ScreenMode.ACTIVE_CALL
                        statusText = "Connected · ${selectedContact.name}"
                    },
                    onDismiss = {
                        screenMode = ScreenMode.HOME
                        statusText = "Call Declined"
                    }
                )
            }

            ScreenMode.ACTIVE_CALL -> {
                ActiveCallView(
                    contact = selectedContact,
                    onEndCall = {
                        screenMode = ScreenMode.HOME
                        statusText = "Call Ended"
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    contacts: List<GlassContact>,
    statusText: String,
    hasContactsPermission: Boolean,
    showTestMenu: Boolean,
    onToggleMenu: () -> Unit,
    onRequestContacts: () -> Unit,
    onCallingTest: (GlassContact) -> Unit,
    onIncomingTest: (GlassContact) -> Unit,
    onAutoAnswerTest: (GlassContact) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCard(
                cornerRadius = 20.dp,
                modifier = Modifier.clickable(onClick = onRequestContacts)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Contacts",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (hasContactsPermission) "Contacts" else "Allow",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "FaceTime",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }

            LiquidGlassCard(
                cornerRadius = 20.dp,
                modifier = Modifier.clickable(onClick = onToggleMenu)
            ) {
                Box(
                    modifier = Modifier.padding(9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Options",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LiquidGlassCard(
            cornerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCallingTest(contacts.first()) }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34C759)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "New FaceTime",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Tap to start video call",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
                Text(
                    text = "Video",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF34C759)
                )
            }
        }

        if (showTestMenu) {
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassCard(
                cornerRadius = 22.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Call Simulations",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCallingTest(contacts.first()) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Outgoing", maxLines = 1)
                        }
                        Button(
                            onClick = { onIncomingTest(contacts.first()) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Incoming", maxLines = 1)
                        }
                    }
                    Button(
                        onClick = { onAutoAnswerTest(contacts.first()) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Auto-Answer (2s)")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(contacts, key = { it.id }) { item ->
                LiquidGlassCard(
                    cornerRadius = 26.dp,
                    modifier = Modifier
                        .height(186.dp)
                        .clickable { onCallingTest(item) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        item.tint.copy(alpha = 0.78f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.name.take(1),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallPromptBox(
    title: String,
    contactName: String,
    subtitle: String,
    showAnswer: Boolean,
    onAnswer: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            cornerRadius = 32.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Tex

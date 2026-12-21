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
import androidx.compose.material3.IconButton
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
                    Color.White.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.12f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.04f)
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
            GlassContact(1, "Verity", "Video · Ready", Color(0xFF23324D)),
            GlassContact(2, "Alex", "Video · 9:30 AM", Color(0xFF33264A)),
            GlassContact(3, "Tablet", "Video · Recent", Color(0xFF3A2438)),
            GlassContact(4, "Group", "Video · 2 others", Color(0xFF1F383C))
        )
    }

    var selectedContact by remember { mutableStateOf(contacts.first()) }
    var screenMode by remember { mutableStateOf(ScreenMode.HOME) }
    var showTestMenu by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("GlassTime ready") }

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
        statusText = if (granted) "Contacts permission on" else "Contacts permission denied"
    }

    LaunchedEffect(screenMode, selectedContact) {
        when (screenMode) {
            ScreenMode.CALLING_TEST -> {
                statusText = "Calling ${selectedContact.name}..."
                delay(1800L)
                if (screenMode == ScreenMode.CALLING_TEST) {
                    screenMode = ScreenMode.ACTIVE_CALL
                    statusText = "In call with ${selectedContact.name}"
                }
            }

            ScreenMode.AUTO_ANSWER_TEST -> {
                statusText = "Auto-answering ${selectedContact.name}..."
                delay(2000L)
                if (screenMode == ScreenMode.AUTO_ANSWER_TEST) {
                    screenMode = ScreenMode.ACTIVE_CALL
                    statusText = "Auto-answered ${selectedContact.name}"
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
                        Color(0xFF1A2538),
                        Color(0xFF0B0F17),
                        Color(0xFF231630)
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
                        statusText = "Incoming test from ${contact.name}"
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
                    title = "Calling Test",
                    contactName = selectedContact.name,
                    subtitle = "Connecting video call...",
                    showAnswer = false,
                    onAnswer = { screenMode = ScreenMode.ACTIVE_CALL },
                    onDismiss = {
                        screenMode = ScreenMode.HOME
                        statusText = "Call test cancelled"
                    }
                )
            }

            ScreenMode.INCOMING_TEST, ScreenMode.AUTO_ANSWER_TEST -> {
                CallPromptBox(
                    title = if (screenMode == ScreenMode.AUTO_ANSWER_TEST) {
                        "Incoming Test · Auto-Answer in 2s"
                    } else {
                        "Incoming Call Test"
                    },
                    contactName = selectedContact.name,
                    subtitle = "GlassTime Video",
                    showAnswer = true,
                    onAnswer = {
                        screenMode = ScreenMode.ACTIVE_CALL
                        statusText = "Answered ${selectedContact.name}"
                    },
                    onDismiss = {
                        screenMode = ScreenMode.HOME
                        statusText = "Incoming test closed"
                    }
                )
            }

            ScreenMode.ACTIVE_CALL -> {
                ActiveCallView(
                    contact = selectedContact,
                    onEndCall = {
                        screenMode = ScreenMode.HOME
                        statusText = "Ended call with ${selectedContact.name}"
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
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Contacts permission",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (hasContactsPermission) "On" else "Perm",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "GlassTime",
                    style = MaterialTheme.typography.headlineSmall,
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
                    modifier = Modifier.padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Test menu",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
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
                        text = "Test Menu",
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
                            Text("Calling Test", maxLines = 1)
                        }
                        Button(
                            onClick = { onIncomingTest(contacts.first()) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Incoming Test", maxLines = 1)
                        }
                    }
                    Button(
                        onClick = { onAutoAnswerTest(contacts.first()) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Auto-Answer Test (2s)")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(contacts, key = { it.id }) { item ->
                LiquidGlassCard(
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .height(190.dp)
                        .clickable { onCallingTest(item) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        item.tint.copy(alpha = 0.72f),
                                        Color.White.copy(alpha = 0.06f)
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                }
            }
        }

        Button(
            onClick = { onCallingTest(contacts.first()) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34C759)),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(50.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = " New Call",
                color = Color.White
            )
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
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            cornerRadius = 28.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = contactName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (showAnswer) {
                        Button(
                            onClick = onAnswer,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34C759)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Answer", color = Color.White)
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (showAnswer) "Decline" else "Cancel", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveCallView(
    contact: GlassContact,
    onEndCall: () -> Unit
) {
    var cameraOff by remember { mutableStateOf(false) }
    var micMuted by remember { mutableStateOf(false) }
    var frontCamera by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        contact.tint.copy(alpha = 0.65f),
                        Color(0xFF10151F),
                        Color(0xFF1A1224)
                    )
                )
            )
            .padding(16.dp)
    ) {
        LiquidGlassCard(
            cornerRadius = 20.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        ) {
            Text(
                text = "${contact.name} · ${if (cameraOff) "Camera Off" else "In Call"}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }

       

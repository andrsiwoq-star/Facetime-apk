package com.example.glasstime

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

private enum class CallScreenState {
    INCOMING,
    ACTIVE_CALL,
    HOME_GRID
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                GlassTimeRoot()
            }
        }
    }
}

private fun isPermissionGranted(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

private fun loadContactsList(context: Context): List<String> {
    if (!isPermissionGranted(context, Manifest.permission.READ_CONTACTS)) {
        return listOf("Contact", "Alex", "Tablet", "Group")
    }
    val names = mutableListOf<String>()
    context.contentResolver.query(
        ContactsContract.Contacts.CONTENT_URI,
        arrayOf(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
        null,
        null,
        "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC"
    )?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
        while (cursor.moveToNext() && names.size < 8) {
            if (nameIndex >= 0) {
                val displayName = cursor.getString(nameIndex)?.trim()
                if (!displayName.isNullOrEmpty()) {
                    names.add(displayName)
                }
            }
        }
    }
    return if (names.isEmpty()) listOf("Contact", "Alex", "Tablet", "Group") else names
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.clip(shape),
        shape = shape,
        color = Color.White.copy(alpha = 0.15f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f),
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
private fun GlassTimeRoot() {
    val context = LocalContext.current
    val startupPermissions = remember {
        arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS
        )
    }

    var contactName by remember { mutableStateOf("Contact") }
    var people by remember { mutableStateOf(loadContactsList(context)) }
    var screenState by remember { mutableStateOf(CallScreenState.INCOMING) }
    var quickNote by remember { mutableStateOf("FaceTime Video") }

    var cameraGranted by remember {
        mutableStateOf(isPermissionGranted(context, Manifest.permission.CAMERA))
    }
    var micGranted by remember {
        mutableStateOf(isPermissionGranted(context, Manifest.permission.RECORD_AUDIO))
    }
    var contactsGranted by remember {
        mutableStateOf(isPermissionGranted(context, Manifest.permission.READ_CONTACTS))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        cameraGranted = result[Manifest.permission.CAMERA] ?: isPermissionGranted(context, Manifest.permission.CAMERA)
        micGranted = result[Manifest.permission.RECORD_AUDIO] ?: isPermissionGranted(context, Manifest.permission.RECORD_AUDIO)
        contactsGranted = result[Manifest.permission.READ_CONTACTS] ?: isPermissionGranted(context, Manifest.permission.READ_CONTACTS)
        val loaded = loadContactsList(context)
        people = loaded
        if (contactsGranted && loaded.isNotEmpty()) {
            contactName = loaded.first()
        }
    }

    LaunchedEffect(Unit) {
        val loaded = loadContactsList(context)
        people = loaded
        if (contactsGranted && loaded.isNotEmpty()) {
            contactName = loaded.first()
        }
        val missing = startupPermissions.filter { !isPermissionGranted(context, it) }.toTypedArray()
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
        }
    }

    LaunchedEffect(screenState, quickNote) {
        if (quickNote == "Auto-Answer 2s" && screenState == CallScreenState.INCOMING) {
            delay(2000L)
            if (screenState == CallScreenState.INCOMING) {
                quickNote = "FaceTime Video"
                screenState = CallScreenState.ACTIVE_CALL
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A2232),
                        Color(0xFF0A0D12),
                        Color(0xFF1D1528)
                    )
                )
            )
    ) {
        when (screenState) {
            CallScreenState.INCOMING -> {
                IncomingContactScreen(
                    contactName = contactName,
                    subtitle = quickNote,
                    cameraGranted = cameraGranted,
                    micGranted = micGranted,
                    contactsGranted = contactsGranted,
                    onRequestPermissions = {
                        permissionLauncher.launch(startupPermissions)
                    },
                    onAnswer = {
                        quickNote = "FaceTime Video"
                        screenState = CallScreenState.ACTIVE_CALL
                    },
                    onDecline = {
                        screenState = CallScreenState.HOME_GRID
                    },
                    onAutoAnswerTwoSec = {
                        quickNote = "Auto-Answer 2s"
                    }
                )
            }

            CallScreenState.ACTIVE_CALL -> {
                ActiveVideoCallScreen(
                    contactName = contactName,
                    cameraGranted = cameraGranted,
                    micGranted = micGranted,
                    onRequestMediaPermissions = {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                        )
                    },
                    onEndCall = {
                        screenState = CallScreenState.HOME_GRID
                    },
                    onOpenContacts = {
                        screenState = CallScreenState.HOME_GRID
                    }
                )
            }

            CallScreenState.HOME_GRID -> {
                ContactsAndCallLauncherScreen(
                    people = people,
                    cameraGranted = cameraGranted,
                    micGranted = micGranted,
                    contactsGranted = contactsGranted,
                    onRequestPermissions = {
                        permissionLauncher.launch(startupPermissions)
                    },
                    onCallContact = { name ->
                        contactName = name
                        quickNote = "FaceTime Video"
                        screenState = CallScreenState.ACTIVE_CALL
                    },
                    onSimulateIncoming = { name ->
                        contactName = name
                        quickNote = "FaceTime Video"
                        screenState = CallScreenState.INCOMING
                    }
                )
            }
        }
    }
}

@Composable
private fun IncomingContactScreen(
    contactName: String,
    subtitle: String,
    cameraGranted: Boolean,
    micGranted: Boolean,
    contactsGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onAutoAnswerTwoSec: () -> Unit
) {
    var dragTotal by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = contactName,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                cornerRadius = 16.dp,
                modifier = Modifier.clickable(onClick = onRequestPermissions)
            ) {
                Text(
                    text = "Cam ${if (cameraGranted) "OK" else "Off"} · Mic ${if (micGranted) "OK" else "Off"} · Contacts ${if (contactsGranted) "OK" else "Off"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(0.75f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(onClick = onAutoAnswerTwoSec)
                ) {
                    Text(
                        text = "Auto 2s",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Test",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(onClick = onDecline)
                ) {
                    Text(
                        text = "Decline",
                        style = MaterialTheme.typography.label

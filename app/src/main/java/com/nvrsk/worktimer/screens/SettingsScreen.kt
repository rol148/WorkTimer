package com.nvrsk.worktimer.screens


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nvrsk.worktimer.auth.AuthViewModel
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme

@Composable
fun SettingsRoute(authViewModel: AuthViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    SettingsScreen(
        displayName = currentUser?.displayName ?: "—",
        email = currentUser?.email ?: "—",
        photoUrl = currentUser?.photoUrl?.toString(),
        onSignOut = { authViewModel.signOut() }
    )
}

@Composable
fun SettingsScreen(
    displayName: String,
    email: String,
    photoUrl: String? = null,
    onSignOut: () -> Unit = {},
) {
    val openSignOutDialog = remember { mutableStateOf(false) }

    if (openSignOutDialog.value) {
        SignOutConfirmDialog(
            onDismiss = { openSignOutDialog.value = false },
            onConfirm = {
                onSignOut()
                openSignOutDialog.value = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Avatar",
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = displayName,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { openSignOutDialog.value = true },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {

                Text(
                    text = "Sign Out",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun SignOutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Выйти из аккаунта?") },
        text = { Text("Вы уверены, что хотите выйти?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Да")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Нет")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    WorkTimerTheme {
        SettingsScreen(
            displayName = "Egor Ivanov",
            email = "egor@example.com"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SignOutConfirmDialogPreview() {
    WorkTimerTheme {
        SignOutConfirmDialog(
            onDismiss = {},
            onConfirm = {}
        )
    }
}


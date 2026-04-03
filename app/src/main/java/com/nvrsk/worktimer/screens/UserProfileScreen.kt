package com.nvrsk.worktimer.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nvrsk.worktimer.auth.AuthViewModel
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme

@Composable
fun UserProfileScreen(authViewModel: AuthViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()

    UserProfileContent(
        displayName = currentUser?.displayName ?: "—",
        email = currentUser?.email ?: "—",
        uid = currentUser?.uid ?: "—",
        phoneNumber = currentUser?.phoneNumber ?: "—",
        isEmailVerified = currentUser?.isEmailVerified?.toString() ?: "—",
        onSignOut = { authViewModel.signOut() }
    )
}

@Composable
fun UserProfileContent(
    displayName: String,
    email: String,
    uid: String,
    phoneNumber: String,
    isEmailVerified: String,
    onSignOut: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.displaySmall)

        OutlinedTextField(
            value = displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Display Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = {},
            readOnly = true,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uid,
            onValueChange = {},
            readOnly = true,
            label = { Text("User ID") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {},
            readOnly = true,
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = isEmailVerified,
            onValueChange = {},
            readOnly = true,
            label = { Text("Email Verified") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Sign Out")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserProfileScreenPreview() {
    WorkTimerTheme {
        UserProfileContent(
            displayName = "Egor Ivanov",
            email = "egor@example.com",
            uid = "abc123xyz",
            phoneNumber = "+7 999 123 45 67",
            isEmailVerified = "true"
        )
    }
}


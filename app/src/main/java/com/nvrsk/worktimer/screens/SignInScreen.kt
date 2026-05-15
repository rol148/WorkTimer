package com.nvrsk.worktimer.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nvrsk.worktimer.R
import com.nvrsk.worktimer.auth.AuthViewModel
import com.nvrsk.worktimer.ui.theme.WorkTimerTheme

@Composable
fun SignInRoute(authViewModel: AuthViewModel) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        authViewModel.signInWithBottomSheet(context)
    }
    SignInScreen(
        onSignInWithGoogle = { authViewModel.signInWithButton(context) }
    )
}

@Composable
fun SignInScreen(
    onSignInWithGoogle: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Icon(
            modifier = Modifier
                .width(96.dp)
                .height(96.dp),
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "App icon"
        )
        Text("Sign in", style = MaterialTheme.typography.displaySmall)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Email", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Password", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(
                    text = "Forgot password?",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { TODO() },
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.End
                )

                Button(
                    onClick = { TODO() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign in")
                }

                TextButton(
                    onClick = { TODO() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create an account")
                }

                Row() {
                    HorizontalDivider(Modifier.weight(1f))
                    Text("or", modifier = Modifier.padding(horizontal = 8.dp))
                    HorizontalDivider(Modifier.weight(1f))
                }
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    onClick = { onSignInWithGoogle() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                    ),
                    border = BorderStroke(1.dp, Color.LightGray),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {

                    Icon(
                        painter = painterResource(id = R.drawable.google_rd),
                        contentDescription = "Google Icon",
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.CenterVertically),
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Continue with Google", color = Color.Black)

                }
            }
        }
    }
}

/*
@Preview(showBackground = true)
@Composable
fun SignInScreenPreview(){
    WorkTimerTheme {
        SignInScreen()
    }
}*/

@Preview(showBackground = true)
@Composable
fun SignInScreenPreview() {
    WorkTimerTheme {
        SignInScreen()
    }
}

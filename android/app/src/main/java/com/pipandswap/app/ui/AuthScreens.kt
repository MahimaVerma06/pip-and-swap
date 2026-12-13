package com.pipandswap.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onSignIn: () -> Unit, onSignUp: () -> Unit, onGuest: () -> Unit, onKids: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Mascot(GColors.Momo, dp = 64.dp, ears = 1)
            Mascot(GColors.Pip, dp = 110.dp, ears = 2, hat = Look.hat)
            Mascot(GColors.Giggi, dp = 64.dp, ears = 0)
        }
        Spacer(Modifier.height(12.dp))
        Text("Pip & Swap", fontSize = 52.sp, fontWeight = FontWeight.Black, color = GColors.Accent)
        Text(
            "The fast, friendly trading card game",
            color = GColors.Dim, fontSize = 16.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        BigButton("Sign in", onSignIn)
        Spacer(Modifier.height(12.dp))
        BigButton("Create account", onSignUp, color = GColors.Mint)
        Spacer(Modifier.height(12.dp))
        BigButton("Play as guest", onGuest, color = GColors.CardHi, textColor = Color.White)
        Spacer(Modifier.height(24.dp))
        BigButton("🎈 Kids Zone", onKids, color = GColors.Rose, textColor = Color.White)
        Spacer(Modifier.height(8.dp))
        Text("Kids Zone needs no account and collects no data.", color = GColors.Dim, fontSize = 12.sp)
        PrivacyLink()
    }
}

@Composable
fun SignInScreen(onSubmit: (email: String, password: String) -> String?, onBack: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    FormScaffold("Welcome back", onBack) {
        EmailField(email) { email = it }
        PasswordField(password) { password = it }
        error?.let { Text(it, color = GColors.Rose) }
        BigButton("Sign in", { error = onSubmit(email, password) })
        Text(
            "Accounts in this version live only on this phone.",
            color = GColors.Dim, fontSize = 12.sp,
        )
        PrivacyLink()
    }
}

@Composable
fun SignUpScreen(onSubmit: (name: String, email: String, password: String) -> String?, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var adult by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    FormScaffold("Create your account", onBack) {
        OutlinedTextField(
            value = name, onValueChange = { name = it }, label = { Text("Name") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        EmailField(email) { email = it }
        PasswordField(password) { password = it }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = adult, onCheckedChange = { adult = it })
            Text("I am 13 or older", color = Color.White)
        }
        error?.let { Text(it, color = GColors.Rose) }
        BigButton(
            "Create account",
            {
                error = if (!adult) "Accounts are for ages 13+. Younger players can use Kids Zone."
                else onSubmit(name, email, password)
            },
            color = GColors.Mint,
        )
        Text(
            "Your account is saved only on this phone. Nothing is sent to a server.",
            color = GColors.Dim, fontSize = 12.sp,
        )
        PrivacyLink()
    }
}

@Composable
private fun FormScaffold(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = GColors.Dim, fontSize = 16.sp) }
        Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
        content()
    }
}

@Composable
private fun EmailField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text("Email") }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text("Password (8+ characters)") },
        singleLine = true, visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
}

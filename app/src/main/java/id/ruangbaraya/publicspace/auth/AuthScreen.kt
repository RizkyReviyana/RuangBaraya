package id.ruangbaraya.publicspace.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private enum class AuthRoute {
    Login,
    Register,
    ForgotPassword
}

@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val uiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onLoginSuccess()
        }
    }

    NavHost(navController = navController, startDestination = AuthRoute.Login.name) {
        composable(AuthRoute.Login.name) {
            LoginScreen(navController = navController, viewModel = authViewModel, uiState = uiState)
        }
        composable(AuthRoute.Register.name) {
            RegisterScreen(navController = navController, viewModel = authViewModel, uiState = uiState)
        }
        composable(AuthRoute.ForgotPassword.name) {
            ForgotPasswordScreen(navController = navController, viewModel = authViewModel, uiState = uiState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel,
    uiState: AuthUIState
) {
    var email by remember { mutableStateOf("") } // Dikosongkan
    var password by remember { mutableStateOf("") } // Dikosongkan
    val snackbarHostState = remember { SnackbarHostState() }
    val customGreen = Color(0xFF10B981)

    LaunchedEffect(uiState.error, uiState.infoMessage) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(message = it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
        uiState.infoMessage?.let {
            snackbarHostState.showSnackbar(message = it, duration = SnackbarDuration.Long)
            viewModel.clearMessages()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            Text(
                buildAnnotatedString {
                    append("Selamat Datang di\n")
                    withStyle(style = SpanStyle(color = customGreen, fontWeight = FontWeight.Bold)) {
                        append("Ruang Baraya")
                    }
                },
                fontSize = 28.sp, textAlign = TextAlign.Center, lineHeight = 36.sp
            )
            Text("Login untuk melanjutkan", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
            Spacer(modifier = Modifier.height(48.dp))

            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearMessages() }, // Hapus error saat diketik
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = uiState.passwordError != null, // Kolom menjadi merah jika ada error
                supportingText = { // Tampilkan pesan error di bawah kolom
                    if (uiState.passwordError != null) {
                        Text(uiState.passwordError, color = MaterialTheme.colorScheme.error)
                    }
                }
            )

            ClickableText(
                text = AnnotatedString("Lupa Password?"),
                onClick = { navController.navigate(AuthRoute.ForgotPassword.name) },
                modifier = Modifier.align(Alignment.End).padding(vertical = 8.dp),
                style = androidx.compose.ui.text.TextStyle(color = customGreen)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.login(email, password) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = customGreen)
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White) else Text("Login")
            }

            Row(modifier = Modifier.padding(vertical = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Divider(modifier = Modifier.weight(1f))
                Text("Atau", modifier = Modifier.padding(horizontal = 8.dp), color = Color.Gray)
                Divider(modifier = Modifier.weight(1f))
            }

            OutlinedButton(onClick = { viewModel.signInAsGuest() }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Masuk sebagai Tamu")
            }

            Spacer(modifier = Modifier.weight(1f))

            ClickableText(
                text = buildAnnotatedString {
                    append("Belum punya akun? ")
                    withStyle(style = SpanStyle(color = customGreen, fontWeight = FontWeight.Bold)) { append("Daftar di sini") }
                },
                onClick = { navController.navigate(AuthRoute.Register.name) },
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel,
    uiState: AuthUIState
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    var passError by remember { mutableStateOf<String?>(null) }
    val customGreen = Color(0xFF10B981)

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(message = it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            Text("Buat Akun Baru", fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it; passError = null }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it; passError = null }, label = { Text("Konfirmasi Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true, isError = passError != null, supportingText = { if (passError != null) Text(passError!!) })
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (password == confirmPassword) {
                        viewModel.register(username, email, password)
                    } else {
                        passError = "Password tidak cocok"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = customGreen)
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White) else Text("Daftar")
            }
            Spacer(modifier = Modifier.weight(1f))
            ClickableText(
                text = buildAnnotatedString {
                    append("Sudah punya akun? ")
                    withStyle(style = SpanStyle(color = customGreen, fontWeight = FontWeight.Bold)) { append("Login") }
                },
                onClick = { navController.navigate(AuthRoute.Login.name) },
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForgotPasswordScreen(
    navController: NavController,
    viewModel: AuthViewModel,
    uiState: AuthUIState
) {
    var email by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val customGreen = Color(0xFF10B981)

    LaunchedEffect(uiState.error, uiState.infoMessage) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(message = it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
        uiState.infoMessage?.let {
            snackbarHostState.showSnackbar(message = it, duration = SnackbarDuration.Long)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            Text("Lupa Password Anda?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Masukkan email Anda dan kami akan mengirimkan tautan untuk mengatur ulang password Anda.",
                textAlign = TextAlign.Center,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                placeholder = { Text("you@example.com") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.sendPasswordReset(email) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = customGreen)
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White) else Text("Kirim Tautan Reset")
            }
            TextButton(onClick = { navController.navigateUp() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Kembali ke Login")
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
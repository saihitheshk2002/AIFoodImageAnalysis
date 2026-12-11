package app.hithesh.aifoodimageanalysis


import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import app.hithesh.aifoodimageanalysis.ui.theme.AIFoodImageAnalysisTheme
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AIFoodImageAnalysisTheme {
                NutritionApp()
            }
        }
    }
}

private enum class Screen {
    Splash,
    Login,
    Register,
    Home
}

@Composable
private fun NutritionApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    var screen by remember { mutableStateOf(Screen.Splash) }
    var loginMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(900.milliseconds)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUid = prefs.getString("uid", null)
        val firebaseUid = auth.currentUser?.uid

        screen = if (
            prefs.getBoolean("is_logged_in", false) &&
            firebaseUid != null &&
            firebaseUid == savedUid
        ) {
            Screen.Home
        } else {
            clearUserSession(context)
            Screen.Login
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            Screen.Splash -> SplashScreen()

            Screen.Login -> LoginScreen(
                message = loginMessage,
                onLoginSuccess = { screen = Screen.Home },
                onRegisterClick = {
                    loginMessage = null
                    screen = Screen.Register
                }
            )

            Screen.Register -> RegisterScreen(
                onRegisterSuccess = {
                    // Registration is complete, but the user must log in.
                    auth.signOut()
                    clearUserSession(context)
                    loginMessage = "Account created. Please log in."
                    screen = Screen.Login
                },
                onLoginClick = { screen = Screen.Login }
            )

            Screen.Home -> HomeScreen(
                onSignOut = {
                    auth.signOut()
                    clearUserSession(context)
                    screen = Screen.Login
                }
            )
        }
    }
}

@Composable
private fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("NutriTrack", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("Your meals, made easier to understand")
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator()
    }
}

@Composable
private fun LoginScreen(
    message: String?,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    AuthPage(title = "Welcome back") {
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardType = KeyboardType.Email
        )
        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            password = true
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            onClick = {
                error = null

                if (email.isBlank() || password.isBlank()) {
                    error = "Enter your email and password."
                    return@Button
                }

                loading = true

                FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(email.trim(), password)
                    .addOnSuccessListener { authResult ->
                        val user = authResult.user

                        if (user == null) {
                            loading = false
                            error = "Could not load your account."
                            return@addOnSuccessListener
                        }

                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(user.uid)
                            .get()
                            .addOnSuccessListener { document ->
                                loading = false

                                if (!document.exists()) {
                                    FirebaseAuth.getInstance().signOut()
                                    clearUserSession(context)
                                    error = "Your profile was not found. Please register again."
                                    return@addOnSuccessListener
                                }

                                saveUserSession(
                                    context = context,
                                    uid = user.uid,
                                    profile = document.data ?: emptyMap()
                                )
                                onLoginSuccess()
                            }
                            .addOnFailureListener { exception ->
                                loading = false
                                FirebaseAuth.getInstance().signOut()
                                clearUserSession(context)
                                error = exception.localizedMessage
                                    ?: "Could not load your profile."
                            }
                    }
                    .addOnFailureListener { exception ->
                        loading = false
                        error = exception.localizedMessage ?: "Login failed."
                    }
            }
        ) {
            Text(if (loading) "Signing in…" else "Log in")
        }

        TextButton(onClick = onRegisterClick) {
            Text("New here? Create an account")
        }
    }
}

@Composable
private fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var age by remember { mutableStateOf("") }
    var heightCm by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf("") }
    var activityLevel by remember { mutableStateOf("Moderate") }
    var goal by remember { mutableStateOf("Maintain weight") }

    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    AuthPage(title = "Create your account") {
        AppTextField(name, { name = it }, "Full name")
        AppTextField(
            email,
            { email = it },
            "Email",
            keyboardType = KeyboardType.Email
        )
        AppTextField(password, { password = it }, "Password", password = true)

        HorizontalDivider()

        Text("Your profile", style = MaterialTheme.typography.titleMedium)

        AppTextField(
            age,
            { age = it },
            "Age",
            keyboardType = KeyboardType.Number
        )
        AppTextField(
            heightCm,
            { heightCm = it },
            "Height (cm)",
            keyboardType = KeyboardType.Decimal
        )
        AppTextField(
            weightKg,
            { weightKg = it },
            "Weight (kg)",
            keyboardType = KeyboardType.Decimal
        )

        SimpleDropdown(
            label = "Activity level",
            selected = activityLevel,
            options = listOf("Low", "Light", "Moderate", "High", "Very high"),
            onSelected = { activityLevel = it }
        )

        SimpleDropdown(
            label = "Goal",
            selected = goal,
            options = listOf(
                "Lose weight",
                "Maintain weight",
                "Gain weight",
                "Eat healthier"
            ),
            onSelected = { goal = it }
        )

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            onClick = {
                error = validateProfile(
                    name = name,
                    email = email,
                    password = password,
                    age = age,
                    heightCm = heightCm,
                    weightKg = weightKg
                )

                if (error != null) return@Button

                loading = true
                val auth = FirebaseAuth.getInstance()
                val firestore = FirebaseFirestore.getInstance()

                auth.createUserWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { createTask ->
                        if (!createTask.isSuccessful) {
                            loading = false
                            error = createTask.exception?.localizedMessage
                                ?: "Could not create account."
                            return@addOnCompleteListener
                        }

                        val user = auth.currentUser
                        if (user == null) {
                            loading = false
                            error = "Account created, but user details could not be loaded."
                            return@addOnCompleteListener
                        }

                        val profile = hashMapOf(
                            "uid" to user.uid,
                            "name" to name.trim(),
                            "email" to email.trim(),
                            "age" to age.toInt(),
                            "heightCm" to heightCm.toDouble(),
                            "weightKg" to weightKg.toDouble(),
                            "activityLevel" to activityLevel,
                            "goal" to goal,
                            "createdAt" to Timestamp.now()
                        )

                        firestore.collection("users")
                            .document(user.uid)
                            .set(profile)
                            .addOnCompleteListener { saveTask ->
                                loading = false

                                if (saveTask.isSuccessful) {
                                    onRegisterSuccess()
                                } else {
                                    error = saveTask.exception?.localizedMessage
                                        ?: "Account created, but profile could not be saved."
                                }
                            }
                    }
            }
        ) {
            Text(if (loading) "Creating account…" else "Register")
        }

        TextButton(onClick = onLoginClick) {
            Text("Already have an account? Log in")
        }
    }
}

private fun validateProfile(
    name: String,
    email: String,
    password: String,
    age: String,
    heightCm: String,
    weightKg: String
): String? {
    if (name.isBlank()) return "Enter your name."
    if (email.isBlank() || !email.contains("@")) return "Enter a valid email address."
    if (password.length < 6) return "Password must be at least 6 characters."
    if (age.toIntOrNull() == null) return "Enter a valid age."
    if (heightCm.toDoubleOrNull() == null) return "Enter a valid height."
    if (weightKg.toDoubleOrNull() == null) return "Enter a valid weight."
    return null
}


@Composable
private fun AuthPage(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = {
            Spacer(Modifier.height(20.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            content()
        }
    )
}

@Composable
private fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        }
    )
}

@Composable
private fun SimpleDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { expanded = true }
            ) {
                Text(selected)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
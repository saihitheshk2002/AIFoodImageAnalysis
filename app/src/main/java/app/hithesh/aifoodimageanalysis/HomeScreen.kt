package app.hithesh.aifoodimageanalysis

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class HomeTab(val label: String, val symbol: String) {
    Home("Home", "⌂"),
    Meals("Meals", "▤"),
    Insights("Insights", "◷"),
    Profile("Profile", "●")
}

@Composable
fun HomeScreen(onSignOut: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val name = prefs.getString("name", "User") ?: "User"
    val email = prefs.getString("email", "") ?: ""
    val goal = prefs.getString("goal", "Set your goal") ?: "Set your goal"
    val age = prefs.getInt("age", 0)
    val height = prefs.getFloat("height_cm", 0f)
    val weight = prefs.getFloat("weight_kg", 0f)

    var selectedTab by remember { mutableStateOf(HomeTab.Home) }


    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedPhotoUri = uri
    }

    Scaffold(
        containerColor = Color(0xFFF5F7F3),
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                HomeTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(
                                text = tab.symbol,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = { Text(tab.label) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1F5B43),
                            selectedTextColor = Color(0xFF1F5B43),
                            indicatorColor = Color(0xFFE4F0E8)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        when {
            selectedTab == HomeTab.Home && selectedPhotoUri != null -> {
                MealPhotoPreviewScreen(
                    photoUri = selectedPhotoUri!!,
                    contentPadding = innerPadding,
                    onBack = { selectedPhotoUri = null },
                    onChooseAnother = {
                        photoPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    onContinue = {
                        Toast.makeText(
                            context,
                            "Photo preview is ready. Nutrition analysis is the next step.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

            selectedTab == HomeTab.Home -> {
                HomeDashboard(
                    name = name,
                    goal = goal,
                    onSignOut = onSignOut,
                    contentPadding = innerPadding,
                    onAnalyzeMeal = {
                        photoPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                )
            }

            selectedTab == HomeTab.Meals -> {
                ComingSoonPage(
                    title = "Your meals",
                    message = "Meals you analyze will appear here, along with their nutrition estimates.",
                    symbol = "▤",
                    contentPadding = innerPadding
                )
            }

            selectedTab == HomeTab.Insights -> {
                ComingSoonPage(
                    title = "Your insights",
                    message = "As you log meals, this space can show daily nutrition summaries and patterns.",
                    symbol = "◷",
                    contentPadding = innerPadding
                )
            }

            else -> {
                ProfilePage(
                    name = name,
                    email = email,
                    goal = goal,
                    age = age,
                    height = height,
                    weight = weight,
                    onSignOut = onSignOut,
                    contentPadding = innerPadding
                )
            }
        }
//        when (selectedTab) {
//             HomeTab.Home && selectedPhotoUri != null -> {
//                MealPhotoPreviewScreen(
//                    photoUri = selectedPhotoUri!!,
//                    contentPadding = innerPadding,
//                    onBack = { selectedPhotoUri = null },
//                    onChooseAnother = {
//                        photoPicker.launch(
//                            PickVisualMediaRequest(
//                                ActivityResultContracts.PickVisualMedia.ImageOnly
//                            )
//                        )
//                    },
//                    onContinue = {
//                        Toast.makeText(
//                            context,
//                            "Photo preview is ready. Nutrition analysis is the next step.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                )
//            }
//
//            HomeTab.Home -> HomeDashboard(
//                name = name,
//                goal = goal,
//                onSignOut = onSignOut,
//                contentPadding = innerPadding,
//                onAnalyzeMeal = {
//                    Toast.makeText(
//                        context,
//                        "Meal photo analysis is the next feature to add.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            )
//
//            HomeTab.Meals -> ComingSoonPage(
//                title = "Your meals",
//                message = "Meals you analyze will appear here, along with their nutrition estimates.",
//                symbol = "▤",
//                contentPadding = innerPadding
//            )
//
//            HomeTab.Insights -> ComingSoonPage(
//                title = "Your insights",
//                message = "As you log meals, this space can show daily nutrition summaries and patterns.",
//                symbol = "◷",
//                contentPadding = innerPadding
//            )
//
//            HomeTab.Profile -> ProfilePage(
//                name = name,
//                email = email,
//                goal = goal,
//                age = age,
//                height = height,
//                weight = weight,
//                onSignOut = onSignOut,
//                contentPadding = innerPadding
//            )
//        }
    }
}

@Composable
private fun HomeDashboard(
    name: String,
    goal: String,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues,
    onAnalyzeMeal: () -> Unit
) {
    val firstName = name.trim().substringBefore(" ").ifBlank { "there" }
    val date = remember {
        java.text.SimpleDateFormat(
            "EEEE, d MMM",
            java.util.Locale.getDefault()
        ).format(java.util.Date())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = date.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF718077),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Hi, $firstName",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C3025)
                )
            }

            TextButton(onClick = onSignOut) {
                Text("Sign out", color = Color(0xFF426451))
            }
        }

        // Main nutrition summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF194B38),
                                Color(0xFF2D7452),
                                Color(0xFF4A8B62)
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                "TODAY’S INTAKE",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFD4E7D9),
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    "0",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "kcal",
                                    modifier = Modifier.padding(bottom = 9.dp),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFD4E7D9)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    Color(0x33FFFFFF),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "No meals yet",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0x55FFFFFF))

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            "Your goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFD4E7D9)
                        )
                        Text(
                            goal,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Daily targets will be shown here when configured.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD4E7D9)
                        )
                    }
                }
            }
        }

        // Macronutrients
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading(
                title = "Macronutrients",
                subtitle = "Your intake for today"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MacroCard(
                    modifier = Modifier.weight(1f),
                    name = "Protein",
                    amount = "0 g",
                    color = Color(0xFFE6F1E8),
                    accent = Color(0xFF2F7049)
                )
                MacroCard(
                    modifier = Modifier.weight(1f),
                    name = "Carbs",
                    amount = "0 g",
                    color = Color(0xFFFFF0D9),
                    accent = Color(0xFFAE7627)
                )
                MacroCard(
                    modifier = Modifier.weight(1f),
                    name = "Fat",
                    amount = "0 g",
                    color = Color(0xFFEAEAF7),
                    accent = Color(0xFF6468A0)
                )
            }
        }

        // Meal photo action
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFE8F2EA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("＋", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF276044))
                    }

                    Spacer(Modifier.width(14.dp))

                    Column {
                        Text(
                            "Add your first meal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF22352A)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Start with a photo of your plate.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF718077)
                        )
                    }
                }

                Button(
                    onClick = onAnalyzeMeal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF245B41)
                    )
                ) {
                    Text(
                        "Analyze a meal",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Recent meals
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading(
                title = "Recent meals",
                subtitle = "Your latest meal activity"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🍽️", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Nothing logged today",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF26382D)
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Your meal history will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF718077),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF22352A)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF718077)
        )
    }
}

@Composable
private fun MacroCard(
    modifier: Modifier,
    name: String,
    amount: String,
    color: Color,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(accent, CircleShape)
            )
            Text(
                name,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF526057)
            )
            Text(
                amount,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF22352A)
            )
        }
    }
}

@Composable
private fun ComingSoonPage(
    title: String,
    message: String,
    symbol: String,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(Color(0xFFE4F0E8), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                symbol,
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF245B41)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF718077),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfilePage(
    name: String,
    email: String,
    goal: String,
    age: Int,
    height: Float,
    weight: Float,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ProfileRow("Name", name)
                ProfileRow("Email", email)
                ProfileRow("Goal", goal)
                if (age > 0) ProfileRow("Age", "$age years")
                if (height > 0f) ProfileRow("Height", "${height.toInt()} cm")
                if (weight > 0f) ProfileRow("Weight", "${weight} kg")
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Sign out")
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF718077))
        Text(value, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF22352A))
    }
}
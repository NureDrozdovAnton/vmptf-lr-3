package vmptf.lr2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import vmptf.lr2.network.ApiClient
import vmptf.lr2.network.Course
import vmptf.lr2.network.User
import vmptf.lr2.ui.theme.*

@Composable
fun CoursesScreen(
    onNavigateToCourse: (String) -> Unit,
    onNavigateToSignIn: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    var courses by remember { mutableStateOf<List<Course>>(emptyList()) }
    var currentUser by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val meResponse = ApiClient.service.me()
            currentUser = meResponse.user
        } catch (_: Exception) {
            currentUser = null
        }
        try {
            courses = ApiClient.service.getCourses()
            error = ""
        } catch (e: Exception) {
            error = "Error loading courses: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    fun calculateAverageRating(course: Course): Double {
        if (course.reviews.isEmpty()) return 0.0
        val total = course.reviews.sumOf { it.rating }
        return kotlin.math.round(total.toDouble() / course.reviews.size * 10.0) / 10.0
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Gray50
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Loading courses...", modifier = Modifier.padding(top = 64.dp))
            }
        } else if (error.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Courses",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (currentUser != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentUser!!.name,
                                    color = Gray700,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            try {
                                                ApiClient.service.signOut()
                                                ApiClient.cookieJar.clear()
                                                currentUser = null
                                            } catch (_: Exception) {}
                                        }
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Red600)
                                ) {
                                    Text("Sign Out")
                                }
                            }
                        } else {
                            Row {
                                TextButton(onClick = onNavigateToSignIn) {
                                    Text("Sign In", color = Gray700)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Button(
                                    onClick = onNavigateToSignUp,
                                    colors = ButtonDefaults.buttonColors(containerColor = Blue600)
                                ) {
                                    Text("Sign Up")
                                }
                            }
                        }
                    }
                }

                items(courses) { course ->
                    val rating = calculateAverageRating(course)
                    CourseCard(
                        course = course,
                        rating = rating,
                        onClick = { onNavigateToCourse(course.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CourseCard(
    course: Course,
    rating: Double,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = course.image,
                contentDescription = course.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = course.description,
                    color = Gray600,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 8.dp),
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "★", color = Yellow400, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        if (rating > 0) {
                            Text(
                                text = rating.toString(),
                                fontWeight = FontWeight.Medium,
                                color = Gray700
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${course.reviews.size})",
                                color = Gray500,
                                fontSize = 13.sp
                            )
                        } else {
                            Text(text = "No ratings", color = Gray500)
                        }
                    }
                    if (course.isSubscribed && course.progress != null) {
                        Text(
                            text = "${course.progress.percentage}% complete",
                            color = Gray600,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

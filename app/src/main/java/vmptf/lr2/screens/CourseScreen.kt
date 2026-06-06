package vmptf.lr2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import vmptf.lr2.network.ApiClient
import vmptf.lr2.network.CourseDetails
import vmptf.lr2.network.CreateReviewRequest
import vmptf.lr2.network.Review
import vmptf.lr2.ui.theme.*

@Composable
fun CourseScreen(
    courseId: String,
    onNavigateBack: () -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    var course by remember { mutableStateOf<CourseDetails?>(null) }
    var isAuthenticated by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(0) } // 0 = Chapters, 1 = Reviews
    var reviews by remember { mutableStateOf<List<Review>>(emptyList()) }
    var reviewsLoading by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    var reviewSubmitting by remember { mutableStateOf(false) }
    var reviewError by remember { mutableStateOf("") }
    var subscribing by remember { mutableStateOf(false) }
    var completingChapterId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(courseId) {
        isLoading = true
        try {
            val meResponse = ApiClient.service.me()
            isAuthenticated = meResponse.user != null
        } catch (_: Exception) {
            isAuthenticated = false
        }
        try {
            course = ApiClient.service.getCourseById(courseId)
            errorMsg = ""
        } catch (e: Exception) {
            errorMsg = "Failed to load course: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(activeTab, courseId) {
        if (activeTab == 1) {
            reviewsLoading = true
            try {
                val resp = ApiClient.service.getReviewsByCourseId(courseId)
                reviews = resp.data ?: emptyList()
            } catch (_: Exception) {
                reviews = emptyList()
            } finally {
                reviewsLoading = false
            }
        }
    }

    fun calculateAverageRating(): Double {
        val r = course?.reviews ?: return 0.0
        if (r.isEmpty()) return 0.0
        val total = r.sumOf { it.rating }
        return kotlin.math.round(total.toDouble() / r.size * 10.0) / 10.0
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Gray50) {
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            errorMsg.isNotEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = errorMsg, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = onNavigateBack) { Text("← Back") }
                    }
                }
            }
            course == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Course not found", color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {
                val c = course!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        // Back button
                        TextButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
                        ) {
                            Text("← Back to Courses", color = Blue600)
                        }
                    }

                    item {
                        // Course header card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                AsyncImage(
                                    model = c.image,
                                    contentDescription = c.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = c.title,
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = c.description,
                                                color = Gray600,
                                                fontSize = 14.sp
                                            )
                                        }
                                        if (!c.isSubscribed && isAuthenticated) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = {
                                                    subscribing = true
                                                    scope.launch {
                                                        try {
                                                            ApiClient.service.subscribeCourse(courseId)
                                                            course = ApiClient.service.getCourseById(courseId)
                                                        } catch (_: Exception) {}
                                                        subscribing = false
                                                    }
                                                },
                                                enabled = !subscribing,
                                                colors = ButtonDefaults.buttonColors(containerColor = Blue600)
                                            ) {
                                                Text(if (subscribing) "..." else "Subscribe")
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("★", color = Yellow400, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        val avg = calculateAverageRating()
                                        Text(
                                            text = "${String.format("%.1f", avg)} (${c.reviews.size} reviews)",
                                            fontWeight = FontWeight.Medium,
                                            color = Gray700
                                        )
                                        if (c.progress != null) {
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Text(
                                                text = "Progress: ${c.progress.completed}/${c.progress.total} (${c.progress.percentage}%)",
                                                color = Gray600,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }

                    item {
                        // Tabs
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                TabRow(selectedTabIndex = activeTab) {
                                    Tab(
                                        selected = activeTab == 0,
                                        onClick = { activeTab = 0 },
                                        text = { Text("Chapters") }
                                    )
                                    Tab(
                                        selected = activeTab == 1,
                                        onClick = { activeTab = 1 },
                                        text = { Text("Reviews") }
                                    )
                                }

                                if (activeTab == 0) {
                                    // Chapters tab
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        c.chapters.forEachIndexed { index, chapter ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 12.dp),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(16.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = "${index + 1}. ",
                                                                color = Gray500
                                                            )
                                                            Text(
                                                                text = chapter.title,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            if (chapter.progress?.isCompleted == true) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("✓", color = Green600, fontSize = 16.sp)
                                                            }
                                                        }
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = chapter.description,
                                                            color = Gray600,
                                                            fontSize = 14.sp
                                                        )
                                                    }
                                                    if (c.isSubscribed && chapter.progress?.isCompleted != true) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Button(
                                                            onClick = {
                                                                completingChapterId = chapter.id
                                                                scope.launch {
                                                                    try {
                                                                        ApiClient.service.completeChapter(courseId, chapter.id)
                                                                        course = ApiClient.service.getCourseById(courseId)
                                                                    } catch (_: Exception) {}
                                                                    completingChapterId = null
                                                                }
                                                            },
                                                            enabled = completingChapterId != chapter.id,
                                                            colors = ButtonDefaults.buttonColors(containerColor = Green600)
                                                        ) {
                                                            Text(
                                                                text = if (completingChapterId == chapter.id) "..." else "Complete",
                                                                fontSize = 13.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Reviews tab
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        if (isAuthenticated) {
                                            // Review form
                                            Text(
                                                "Leave a Review",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Rating", color = Gray700)
                                            Row {
                                                (1..5).forEach { star ->
                                                    TextButton(
                                                        onClick = { reviewRating = star },
                                                        contentPadding = PaddingValues(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "★",
                                                            fontSize = 28.sp,
                                                            color = if (star <= reviewRating) Yellow400 else Gray300
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Comment", color = Gray700)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = reviewComment,
                                                onValueChange = { reviewComment = it },
                                                placeholder = { Text("Share your thoughts about this course...") },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 4
                                            )
                                            if (reviewError.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(reviewError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Button(
                                                onClick = {
                                                    reviewSubmitting = true
                                                    reviewError = ""
                                                    scope.launch {
                                                        try {
                                                            ApiClient.service.createReview(
                                                                CreateReviewRequest(courseId, reviewRating, reviewComment)
                                                            )
                                                            reviewComment = ""
                                                            reviewRating = 5
                                                            val resp = ApiClient.service.getReviewsByCourseId(courseId)
                                                            reviews = resp.data ?: emptyList()
                                                        } catch (e: Exception) {
                                                            reviewError = "Error submitting review. Please try again."
                                                        } finally {
                                                            reviewSubmitting = false
                                                        }
                                                    }
                                                },
                                                enabled = !reviewSubmitting && reviewComment.isNotBlank(),
                                                colors = ButtonDefaults.buttonColors(containerColor = Blue600)
                                            ) {
                                                Text(if (reviewSubmitting) "Submitting..." else "Submit Review")
                                            }
                                            Spacer(modifier = Modifier.height(24.dp))
                                        } else {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Please ")
                                                    TextButton(
                                                        onClick = onNavigateToSignIn,
                                                        contentPadding = PaddingValues(0.dp)
                                                    ) {
                                                        Text(
                                                            "sign in",
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Blue600
                                                        )
                                                    }
                                                    Text(" to leave a review.")
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                        }

                                        // All reviews
                                        Text(
                                            "All Reviews",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        when {
                                            reviewsLoading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                            reviews.isEmpty() -> Text("No reviews yet.", color = Gray500)
                                            else -> reviews.forEach { review ->
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 8.dp),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Row {
                                                                (1..5).forEach { star ->
                                                                    Text(
                                                                        text = "★",
                                                                        fontSize = 18.sp,
                                                                        color = if (star <= review.rating) Yellow400 else Gray300
                                                                    )
                                                                }
                                                            }
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = try {
                                                                    java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
                                                                        .format(java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                                                                            .parse(review.createdAt) ?: java.util.Date())
                                                                } catch (_: Exception) { review.createdAt },
                                                                color = Gray500,
                                                                fontSize = 12.sp
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(review.comment, color = Gray700)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

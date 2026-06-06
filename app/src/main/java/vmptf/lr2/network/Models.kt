package vmptf.lr2.network

data class User(
    val id: String,
    val email: String,
    val name: String
)

data class CourseProgress(
    val total: Int,
    val completed: Int,
    val percentage: Int
)

data class Review(
    val id: String,
    val rating: Int,
    val comment: String,
    val userId: String,
    val courseId: String,
    val createdAt: String,
    val updatedAt: String
)

data class Course(
    val id: String,
    val title: String,
    val description: String,
    val image: String,
    val reviews: List<Review> = emptyList(),
    val isSubscribed: Boolean = false,
    val progress: CourseProgress? = null,
    val createdAt: String,
    val updatedAt: String
)

data class ChapterProgress(
    val startedAt: String,
    val completedAt: String?,
    val isCompleted: Boolean
)

data class Chapter(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val image: String,
    val progress: ChapterProgress? = null,
    val createdAt: String,
    val updatedAt: String
)

data class CourseDetails(
    val id: String,
    val title: String,
    val description: String,
    val image: String,
    val reviews: List<Review> = emptyList(),
    val isSubscribed: Boolean = false,
    val progress: CourseProgress? = null,
    val chapters: List<Chapter> = emptyList(),
    val createdAt: String,
    val updatedAt: String
)

data class ApiResponse<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: String? = null,
    val user: User? = null
)

data class SignInRequest(
    val email: String,
    val password: String
)

data class SignUpRequest(
    val email: String,
    val password: String,
    val name: String
)

data class CreateReviewRequest(
    val courseId: String,
    val rating: Int,
    val comment: String
)

package vmptf.lr2.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // Auth
    @GET("/auth/me")
    suspend fun me(): ApiResponse<User>

    @POST("/auth/sign-up")
    suspend fun signUp(@Body data: SignUpRequest): ApiResponse<Void>

    @POST("/auth/sign-in")
    suspend fun signIn(@Body data: SignInRequest): ApiResponse<Void>

    @POST("/auth/sign-out")
    suspend fun signOut(): ApiResponse<Void>

    // Courses
    @GET("/courses")
    suspend fun getCourses(): List<Course>

    @GET("/courses/{id}")
    suspend fun getCourseById(@Path("id") id: String): CourseDetails

    @POST("/courses/{id}/subscribe")
    suspend fun subscribeCourse(@Path("id") id: String): ApiResponse<Void>

    @POST("/courses/{courseId}/chapters/{chapterId}/complete")
    suspend fun completeChapter(
        @Path("courseId") courseId: String,
        @Path("chapterId") chapterId: String
    ): ApiResponse<Void>

    // Reviews
    @GET("/reviews/{courseId}")
    suspend fun getReviewsByCourseId(@Path("courseId") courseId: String): ApiResponse<List<Review>>

    @POST("/reviews")
    suspend fun createReview(@Body data: CreateReviewRequest): ApiResponse<Review>
}

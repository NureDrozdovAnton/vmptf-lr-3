package vmptf.lr2

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import vmptf.lr2.screens.CourseScreen
import vmptf.lr2.screens.CoursesScreen
import vmptf.lr2.screens.SignInScreen
import vmptf.lr2.screens.SignUpScreen

object Routes {
    const val COURSES = "courses"
    const val COURSE = "courses/{id}"
    const val SIGN_IN = "sign-in"
    const val SIGN_UP = "sign-up"

    fun course(id: String) = "courses/$id"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.COURSES) {
        composable(Routes.COURSES) {
            CoursesScreen(
                onNavigateToCourse = { id ->
                    navController.navigate(Routes.course(id))
                },
                onNavigateToSignIn = {
                    navController.navigate(Routes.SIGN_IN)
                },
                onNavigateToSignUp = {
                    navController.navigate(Routes.SIGN_UP)
                }
            )
        }

        composable(
            route = Routes.COURSE,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("id") ?: return@composable
            CourseScreen(
                courseId = courseId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToSignIn = {
                    navController.navigate(Routes.SIGN_IN)
                }
            )
        }

        composable(Routes.SIGN_IN) {
            SignInScreen(
                onSignInSuccess = {
                    navController.navigate(Routes.COURSES) {
                        popUpTo(Routes.COURSES) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Routes.SIGN_UP)
                },
                onNavigateToCourses = {
                    navController.navigate(Routes.COURSES) {
                        popUpTo(Routes.COURSES) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Routes.COURSES) {
                        popUpTo(Routes.COURSES) { inclusive = true }
                    }
                },
                onNavigateToSignIn = {
                    navController.navigate(Routes.SIGN_IN)
                },
                onNavigateToCourses = {
                    navController.navigate(Routes.COURSES) {
                        popUpTo(Routes.COURSES) { inclusive = true }
                    }
                }
            )
        }
    }
}

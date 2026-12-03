package com.carlosmonjaraz.fotosbx.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.carlosmonjaraz.fotosbx.core.navigation.model.PhotoDetailRoute
import com.carlosmonjaraz.fotosbx.core.navigation.model.PhotosRoute
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.ui.PhotoDetailActionableScreen
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.PhotosActionableScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = PhotosRoute,
        modifier = modifier
    ) {
        composable<PhotosRoute> { backStackEntry ->
            PhotosActionableScreen(
                onNavigateToPhotoDetail = { photoId ->
                    if (backStackEntry.isResumed()) navController.navigate(PhotoDetailRoute(photoId = photoId))
                }
            )
        }
        composable<PhotoDetailRoute> {
            PhotoDetailActionableScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
    }
}

private fun NavBackStackEntry.isResumed(): Boolean = lifecycle.currentState == Lifecycle.State.RESUMED

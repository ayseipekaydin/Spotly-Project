package com.example.spotly

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.spotly.data.remote.RetrofitClient
import com.example.spotly.data.repository.PlaceRepository
import com.example.spotly.ui.theme.SpotlyTheme
import com.example.spotly.ui.view.*
import com.example.spotly.ui.viewmodel.PlaceViewModel
import com.example.spotly.utils.LocationHelper

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: PlaceViewModel
    private lateinit var locationHelper: LocationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val apiService = RetrofitClient.apiService
        val repository = PlaceRepository(apiService)
        viewModel = PlaceViewModel(application, repository)
        locationHelper = LocationHelper(this)

        val locationPermissionRequest = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fineLocationGranted = permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false)
            val coarseLocationGranted = permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false)

            if (fineLocationGranted || coarseLocationGranted) {
                locationHelper.getCurrentLocation { latLng ->
                    viewModel.updateLocation(this@MainActivity, latLng)
                }
            } else {
                viewModel.updateLocation(this@MainActivity, "PERMISSION_DENIED")
            }
        }

        locationPermissionRequest.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))

        setContent {
            SpotlyTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onPlaceClick = { id -> navController.navigate("detail/$id") },
                            onFavoritesClick = { navController.navigate("favorites") }
                        )
                    }

                    composable("favorites") {
                        FavoritesScreen(
                            viewModel = viewModel,
                            onPlaceClick = { id -> navController.navigate("detail/$id") },
                            onHomeClick = { navController.navigate("home") }
                        )
                    }

                    composable(
                        route = "detail/{placeId}",
                        arguments = listOf(navArgument("placeId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("placeId")

                        val place = viewModel.places.value.find { it.id == id }
                            ?: viewModel.favoritePlaces.value.find { it.id == id }

                        if (place != null) {
                            PlaceDetailScreen(
                                place = place,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}
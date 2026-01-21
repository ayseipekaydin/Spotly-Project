package com.example.spotly.ui.viewmodel

import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotly.data.local.AppDatabase
import com.example.spotly.data.local.PlaceEntity
import com.example.spotly.data.model.Place
import com.example.spotly.data.repository.PlaceRepository
import com.example.spotly.utils.Constants
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class PlaceViewModel(application: Application, private val repository: PlaceRepository) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).placeDao()

    private val _allPlaces = mutableStateOf<List<Place>>(emptyList())
    private val _filteredPlaces = mutableStateOf<List<Place>>(emptyList())
    val places: State<List<Place>> = _filteredPlaces

    private val _favoritePlaces = mutableStateOf<List<Place>>(emptyList())
    val favoritePlaces: State<List<Place>> = _favoritePlaces

    private val _currentLocation = mutableStateOf("")
    val currentLocation: State<String> = _currentLocation

    private val _currentAddress = mutableStateOf("Locating...")
    val currentAddress: State<String> = _currentAddress

    private val _selectedCategory = mutableStateOf("All")
    val selectedCategory: State<String> = _selectedCategory

    private var favoriteIds = setOf<String>()

    init {
        viewModelScope.launch {
            dao.getAllFavorites().collectLatest { entities ->
                favoriteIds = entities.map { it.id }.toSet()

                _favoritePlaces.value = entities.map { entity ->
                    Place(
                        id = entity.id,
                        name = entity.name,
                        rating = entity.rating,
                        address = entity.address,
                        latitude = entity.latitude,
                        longitude = entity.longitude,
                        photoUrl = entity.photoUrl,
                        isSaved = true,
                        description = "Welcome to ${entity.name}."
                    )
                }

                _allPlaces.value = _allPlaces.value.map { it.copy(isSaved = favoriteIds.contains(it.id)) }
                _filteredPlaces.value = _filteredPlaces.value.map { it.copy(isSaved = favoriteIds.contains(it.id)) }
            }
        }
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(place: Place) {
        viewModelScope.launch {
            val entity = PlaceEntity(
                id = place.id,
                name = place.name,
                rating = place.rating,
                address = place.address,
                latitude = place.latitude,
                longitude = place.longitude,
                photoUrl = place.photoUrl
            )

            if (dao.isFavorite(place.id)) {
                dao.deleteFavorite(entity)
            } else {
                dao.insertFavorite(entity)
            }
        }
    }

    fun fetchPlaceDescription(place: Place, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val details = repository.getPlaceDetails(place.id, Constants.MAPS_API_KEY)
                val description = details.result.editorialSummary?.overview

                if (description != null) {
                    onResult(description)
                } else {
                    onResult("Welcome to ${place.name}. Discover more about this location's atmosphere and services by visiting.")
                }
            } catch (e: Exception) {
                onResult("Welcome to ${place.name}. Discover more about this location's atmosphere and services by visiting.")
            }
        }
    }

    fun filterPlaces(query: String) {
        if (query.isEmpty()) {
            _filteredPlaces.value = _allPlaces.value
        } else {
            _filteredPlaces.value = _allPlaces.value.filter {
                it.name.contains(query, ignoreCase = true)
            }
        }
    }

    fun fetchPlaces(location: String, query: String = "All") {
        if (location.isEmpty() || location == "PERMISSION_DENIED") return

        val encodedQuery = Uri.encode(query)

        viewModelScope.launch {
            try {
                val response = when (query) {
                    "All" -> repository.getNearbyPlaces(location, 3000, "restaurant", Constants.MAPS_API_KEY, "cafe|dining|bakery|fast food")
                    "Cafes" -> repository.getNearbyPlaces(location, 3000, "cafe", Constants.MAPS_API_KEY, null)
                    "Restaurants" -> repository.getNearbyPlaces(location, 3000, "restaurant", Constants.MAPS_API_KEY, "dining")
                    "Bakeries" -> repository.getNearbyPlaces(location, 3000, "bakery", Constants.MAPS_API_KEY, null)
                    "Fast Food" -> repository.getNearbyPlaces(location, 3000, "restaurant", Constants.MAPS_API_KEY, "fast food")
                    else -> repository.getNearbyPlaces(location, 3000, "food", Constants.MAPS_API_KEY, encodedQuery)
                }

                val foodTypes = listOf("restaurant", "cafe", "bakery", "food", "bar", "meal_takeaway")

                val mapped = response.results
                    .filter { placeModel ->
                        placeModel.types?.any { it in foodTypes } == true
                    }
                    .map { googlePlace ->
                        Place(
                            id = googlePlace.id,
                            name = googlePlace.name,
                            rating = googlePlace.rating?.toDouble(),
                            address = googlePlace.address,
                            latitude = googlePlace.geometry.location.lat,
                            longitude = googlePlace.geometry.location.lng,
                            photoUrl = if (!googlePlace.photos.isNullOrEmpty()) {
                                "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photo_reference=${googlePlace.photos[0].photoReference}&key=${Constants.MAPS_API_KEY}"
                            } else {
                                ""
                            },
                            isSaved = favoriteIds.contains(googlePlace.id),
                            description = "Loading description..."
                        )
                    }
                _allPlaces.value = mapped
                _filteredPlaces.value = mapped
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateLocation(context: Context, newLocation: String) {
        _currentLocation.value = newLocation

        if (newLocation == "PERMISSION_DENIED" || newLocation.isEmpty()) {
            _currentAddress.value = "Location permission denied"
            _allPlaces.value = emptyList()
            _filteredPlaces.value = emptyList()
            return
        }

        viewModelScope.launch {
            try {
                val coords = newLocation.split(",")
                val lat = coords[0].toDouble()
                val lng = coords[1].toDouble()
                val geocoder = Geocoder(context, Locale.getDefault())

                val handleAddresses: (List<android.location.Address>?) -> Unit = { addresses ->
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val primary = addr.subLocality ?: addr.locality ?: ""
                        val secondary = if (primary != addr.adminArea) addr.adminArea ?: "" else addr.countryName ?: ""

                        _currentAddress.value = when {
                            primary.isNotEmpty() && secondary.isNotEmpty() -> "$primary, $secondary"
                            primary.isNotEmpty() -> primary
                            secondary.isNotEmpty() -> secondary
                            else -> "Unknown Location"
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= 33) {
                    geocoder.getFromLocation(lat, lng, 1) { handleAddresses(it) }
                } else {
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    handleAddresses(addresses)
                }
            } catch (e: Exception) {
                _currentAddress.value = "Location not found"
            }
        }
        fetchPlaces(newLocation, _selectedCategory.value)
    }
}
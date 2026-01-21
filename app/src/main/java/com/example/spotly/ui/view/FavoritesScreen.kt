package com.example.spotly.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotly.ui.theme.*
import com.example.spotly.ui.viewmodel.PlaceViewModel

@Composable
fun FavoritesScreen(
    viewModel: PlaceViewModel,
    onPlaceClick: (String) -> Unit,
    onHomeClick: () -> Unit
) {
    val favoritePlacesFromDb = viewModel.favoritePlaces.value

    val displayedPlaces = remember { mutableStateOf(favoritePlacesFromDb) }

    LaunchedEffect(favoritePlacesFromDb.isEmpty()) {
        if (favoritePlacesFromDb.isEmpty()) {
            displayedPlaces.value = emptyList()
        }
    }

    Scaffold(
        bottomBar = {
            Surface(
                color = SearchBarGray,
                modifier = Modifier.height(80.dp).fillMaxWidth(),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onHomeClick) {
                        Icon(Icons.Default.Home, null, modifier = Modifier.size(32.dp), tint = Color.Gray)
                    }
                    IconButton(onClick = {  }) {
                        Icon(Icons.Default.Favorite, null, modifier = Modifier.size(32.dp), tint = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SpotlyBlack)
                .padding(padding)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Your Collection",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "Saved Places",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (displayedPlaces.value.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FavoriteBorder, null, tint = Color.DarkGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "No saved places yet.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(displayedPlaces.value) { place ->
                        val isStillFavorite = favoritePlacesFromDb.any { it.id == place.id }

                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaceClick(place.id) }
                        ) {
                            PlaceItem(place = place.copy(isSaved = isStillFavorite))
                        }
                    }
                }
            }
        }
    }
}
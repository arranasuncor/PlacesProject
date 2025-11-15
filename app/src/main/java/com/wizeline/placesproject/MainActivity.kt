package com.wizeline.placesproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wizeline.placesproject.ui.theme.PlacesProjectTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel by lazy { PlacesViewModel() }
    private val analytics by lazy { FakeAnalytics() }

    private var isFirstLaunch = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (isFirstLaunch) {
            println("This is the first launch!!")
            isFirstLaunch = false
        }

        setContent {
            PlacesProjectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PlacesScreen(viewModel, Modifier.padding(innerPadding))
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        analytics.trackEvent("MainActivity Created")
    }
}

@Composable
fun PlacesScreen(viewModel: PlacesViewModel, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val places by viewModel.places.observeAsState(emptyList())
    val filteredPlaces by viewModel.filteredPlaces.observeAsState(emptyList())
    val placeCount by viewModel.placeCount.observeAsState(0)
    val isDarkTheme by viewModel.isDarkTheme.observeAsState(false)

    var newPlace by remember { mutableStateOf("") }
    var filterQuery by remember { mutableStateOf("") }

    val backgroundColor = if (isDarkTheme) Color.DarkGray else Color.White
    val textColor = if (isDarkTheme) Color.White else Color.Black

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
    ) {
        TextField(
            modifier = Modifier.testTag("PlaceInput"),
            value = newPlace,
            onValueChange = { newPlace = it },
            label = { Text("Add a place", color = textColor) }
        )
        Button(modifier = Modifier.testTag("AddPlaceButton"), onClick = {
            scope.launch {
                viewModel.addPlace(newPlace)
                newPlace = ""
            }
        }) {
            Text("Add Place")
        }

        TextField(
            value = filterQuery,
            onValueChange = {
                filterQuery = it
                viewModel.filterPlaces(it)
            },
            label = { Text("Filter places", color = textColor) }
        )

        Text("Total places: $placeCount", color = textColor)

        if(filterQuery.isEmpty()){
            places.map {
                PlaceItem(it, textColor, onDelete = { viewModel.deletePlace(it) })
            }
        }else{
            filteredPlaces.map {
                PlaceItem(it, textColor, onDelete = { viewModel.deletePlace(it) })
            }
        }

        Button(onClick = { viewModel.toggleTheme() }) {
            Text("Toggle Theme")
        }
    }
}

@Composable
fun PlaceItem(place: String, textColor: Color, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = place, modifier = Modifier.weight(1f), color = textColor)
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Close, contentDescription = "Delete")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PlacesProjectTheme {
        PlacesScreen(viewModel = PlacesViewModel())
    }
}

class FakeAnalytics {
    private var eventCount = 0

    fun trackEvent(event: String) {
        eventCount++
        println("Tracked event: $event (Total events: $eventCount)")
    }
}
package com.wizeline.placesproject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wizeline.placesproject.models.VMState
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlacesViewModel : ViewModel() {
    private val repository = FakePlaceRepository()

    private val vmState = MutableStateFlow<VMState>()
    val uiState = vmState.asStateFlow().toUIStateFlow()


    init {
        loadPlaces()
    }

    private fun loadPlaces() {
        viewModelScope.launch {
            places.postValue(repository.getPlaces())
            updatePlaceCount()
        }
    }

    suspend fun addPlace(place: String) {
        if (place.isBlank()) return
        repository.addPlace(place)
        places.value = repository.getPlaces()
        updatePlaceCount()
    }

    suspend fun editPlace(oldPlace: String, newPlace: String) {
        repository.editPlace(oldPlace, newPlace)
        places.value = repository.getPlaces()
        updatePlaceCount()
    }

    fun deletePlace(place: String) {
        repository.deletePlace(place)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                viewModelScope.launch {
                    places.value = repository.getPlaces()
                }
                updatePlaceCount()
            }, {

            })
    }

    fun filterPlaces(query: String) {
        filteredPlaces.value = places.value?.filter { it.contains(query, ignoreCase = true) }
    }

    private fun updatePlaceCount() {
        placeCount.value = places.value?.size
    }

    fun toggleTheme() {
        isDarkTheme.value = !isDarkTheme.value!!
    }
}

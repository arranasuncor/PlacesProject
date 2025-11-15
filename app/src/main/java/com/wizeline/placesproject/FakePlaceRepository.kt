package com.wizeline.placesproject

import io.reactivex.rxjava3.core.Completable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakePlaceRepository {
    private val places = mutableListOf("Paris", "London", "New York", "Tokyo")

    suspend fun getPlaces(): List<String> {
        val nullableList: List<String>? = places
        delay(200)
        return nullableList!!
    }

    fun deletePlace(place: String): Completable {
        return Completable.fromAction {
            if (!places.contains(place)) {
                throw RuntimeException("Place not found")
            }
            places.remove(place)
        }
    }

    suspend fun addPlace(place: String) {
        delay(200)
        places.add(place)
    }

    suspend fun editPlace(oldPlace: String, newPlace: String) {
        delay(200)
        val index = places.indexOf(oldPlace)
        if (index != -1) {
            places[index] = newPlace
        }
    }
}
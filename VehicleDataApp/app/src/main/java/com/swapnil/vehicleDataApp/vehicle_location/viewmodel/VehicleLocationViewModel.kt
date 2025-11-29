package com.swapnil.vehicleDataApp.vehicle_location.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swapnil.vehicleDataApp.vehicle_location.repository.LocationRepository
import com.swapnil.vehicleDataApp.data.algorithm.VehicleAlgorithmFactory
import com.swapnil.vehicleDataApp.data.datasource.VehicleLocationService
import com.swapnil.vehicleDataApp.data.model.CarModel
import com.swapnil.vehicleDataApp.data.model.VehicleLocationData
import com.swapnil.vehicleDataApp.data.model.ProcessedLocationPoint
import com.swapnil.vehicleDataApp.data.model.RawLocationPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for managing location updates and processing.
 * It uses a car-model-specific algorithm to filter raw location data,
 * stores processed data in memory and persists it via a repository.
 *
 * Dependencies are injected via Hilt:
 * - VehicleLocationService: provides location data (mock or real)
 * - LocationRepository: handles persistence of location history
 * - VehicleAlgorithmFactory: maps car models to filtering algorithms
 */
@HiltViewModel
class VehicleLocationViewModel @Inject constructor(
    private val locationService: VehicleLocationService,
    private val repository: LocationRepository,
    private val vehicleAlgorithmFactory: VehicleAlgorithmFactory,
) : ViewModel() {

    // Currently hardcoded car model; can be made dynamic later (e.g., from user settings or config)
    private val carModel = CarModel.MODEL_A

    // Holds the latest processed location points in memory
    private val _currentLocation = MutableStateFlow<List<VehicleLocationData>>(emptyList())
    val currentLocation: StateFlow<List<VehicleLocationData>> = _currentLocation

    // Exposes location history from repository as a StateFlow
    val locationHistory = repository.getHistory().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    /**
     * Starts location updates using the mock location service.
     * Applies the car-model-specific filtering algorithm to each location point.
     */
    fun startLocationUpdates() {
        val algorithm = vehicleAlgorithmFactory.forCarModel(carModel)
        viewModelScope.launch {
            locationService.startMockLocationUpdates { location ->
                location?.let { locationData ->
                    val data = RawLocationPoint(
                        latitude = locationData.latitude,
                        longitude = locationData.longitude,
                        timestamp = System.currentTimeMillis(),
                    )
                    // Apply filtering algorithm
                    val processedPoints = algorithm.process(listOf(data))
                    // Save each processed point
                    processedPoints.forEach { saveLocation(it) }
                }
            }
        }
    }


    /**
     * Saves a processed location point to memory and repository.
     */
    private fun saveLocation(location: ProcessedLocationPoint) {
        viewModelScope.launch {
            location.let { locationData ->
                val data = VehicleLocationData(
                    latitude = locationData.latitude,
                    longitude = locationData.longitude,
                    timestamp = System.currentTimeMillis(),
                    carModel = carModel.displayName,
                    algorithmId = locationData.algorithmId
                )

                // Update current location (in-memory)
                _currentLocation.value += data
                // Persist to repository
                repository.saveLocation(data)
            }
        }
    }


    /**
     * Stops mock location updates.
     * Should be called from lifecycle-aware components (e.g., onStop).
     */
    fun stopMockLocationUpdates() {
        locationService.stopMockLocationUpdates()
    }
}

Vehicle (Car) Location Filtering App

Project Overview
----------------
This micro-project presents location-based data such as charging stations and restaurants based on real-time location. 
To ensure high-quality data presentation, the app applies car-model-specific filtering algorithms to raw location data. 
Filtering algorithms are provided by a neighboring team and vary depending on the car model. 
The app also stores location history while running, allowing users to view past data.

Key Features
------------
- Real-time location tracking (mocked for demo purposes)
- Car-model-specific location filtering algorithms
- In-memory and persistent storage of location history
- Jetpack Compose UI for displaying location data
- Hilt for dependency injection
- Room database for local data persistence
- Runtime location permission handling

Architecture
------------
- MVVM (Model-View-ViewModel) for separation of concerns
- Hilt for dependency injection
- Room for local database storage
- StateFlow for reactive data updates
- Jetpack Compose for declarative UI rendering

Modules and Components
----------------------
1. VehicleLocationService
   - Handles location updates using mock data
   - Real location retrieval is implemented but currently disabled

2. VehicleLocationViewModel
   - Manages location data
   - Applies filtering algorithms
   - Interacts with repository layer

3. LocationRepository
   - Provides access to Room database
   - Saves and retrieves location history

4. LocationDao
   - Defines database operations for LocationData entity

5. AppDatabase
   - Room database configuration
   - Registers LocationDao

6. VehicleAlgorithmFactory
   - Maps car models to their respective filtering algorithms

7. LocationFilterAlgorithm
   - Interface for filtering algorithms
   - Enables extensibility for new car models

Use Cases
---------
- Start the app manually to begin location tracking
- View real-time location updates (mocked)
- Apply car-model-specific filtering to raw location data
- Store and retrieve location history while the app is running

Notes
-----
- The app does not store data when not running
- Filtering algorithms are external and integrated via a factory
- Location permission is requested at runtime

Setup Instructions
------------------
1. Clone the repository
2. Open in Android Studio
3. Build and run the app on an emulator or device

Future Improvements
-------------------
- Fetch car models dynamically from Vehicle HAL
- Integrate real GPS location updates
- Make car model selection dynamic
- Add permission rationale and settings fallback
- Add maps integration (Google Maps / Mapbox)
- Add unit tests for filtering and repository layers

Tech Stack
----------
- Kotlin
- Jetpack Compose
- Hilt
- Room
- StateFlow
- MVVM

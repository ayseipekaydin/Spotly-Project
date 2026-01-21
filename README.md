# Spotly - Location-Based Service Application

Spotly is a mobile application developed for the Android platform that enables users to discover and manage nearby points of interest. The application integrates real-time location data with external APIs to provide a seamless search and navigation experience.

## Technical Specifications
* **Location Processing:** Implements Google Maps Geocoder API for precise real-time address resolution.
* **Data Retrieval:** Utilizes Google Places API for dynamic search queries and comprehensive venue metadata.
* **Local Persistence:** Features a local relational database using Room Persistence Library to ensure data availability for user-favorited locations.
* **Category Filtering:** Provides optimized query endpoints for specific venue classifications including restaurants, cafes, and bakeries.
* **System Integration:** Facilitates external navigation through Google Maps via Android Intent services.
* **Character Encoding:** Implements robust query sanitization using Uri.encode to ensure compatibility with international characters and special symbols.

## Architectural Overview
The application is built on the **MVVM (Model-View-ViewModel)** architectural pattern, ensuring a clean separation of concerns and maintainable code structure:
* **UI Layer:** Developed using **Jetpack Compose**, leveraging a modern declarative approach for the interface.
* **Business Logic:** Managed via ViewModels and Coroutines for asynchronous data handling.
* **Data Layer:** Employs the Repository pattern to abstract data sources, managing communication between the Retrofit-based network layer and the Room-based local storage.

## Development Stack
* **Language:** Kotlin
* **Dependency Injection & Architecture:** Android Architecture Components (ViewModel, State)
* **Networking:** Retrofit & OkHttp
* **Local Database:** Room
* **Asynchronous Programming:** Kotlin Coroutines & Flow
* **Image Handling:** Coil

## Configuration
1. Clone the repository to your local environment.
2. Insert a valid Google Maps API Key into the `Constants.kt` file within the utility package.
3. Synchronize the Gradle project and execute on an Android device with API level 24 or higher.

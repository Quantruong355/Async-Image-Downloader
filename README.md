# Async Image Downloader

A sample Android application demonstrating background processing, state management, and image caching architectures.

## Key Features

* Background Downloading: Uses WorkManager to handle bulk image downloads safely in the background.
* Foreground Service: Displays real-time download progress via a persistent system notification.
* Task Cancellation: Allows users to cancel ongoing network requests directly from the notification bar.
* Image Caching: Configured Coil 3 with custom Memory (RAM) and Disk (Storage) cache to optimize scrolling performance and reduce network payload.
* Reactive UI: Built with Jetpack Compose, utilizing StateFlow and list mapping to update specific item progress without triggering full-list recomposition.

## Tech Stack & Architecture

* UI Framework: Jetpack Compose
* Architecture: MVVM (Model-View-ViewModel)
* Background Tasks: WorkManager, CoroutineWorker
* Networking: Retrofit2, OkHttp3
* Image Loading: Coil 3 (with Okio)
* Dependency Injection: Dagger Hilt
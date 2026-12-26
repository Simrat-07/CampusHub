# CampusHub

CampusHub is an Android campus community application built with Kotlin, Jetpack Compose, Material 3, and Firebase. It brings campus events, social discussions, student profiles, and notifications together in one application.

## Features

### Campus Events
- Browse campus events
- Search events by title, location, and category
- Filter events by category
- Create events with posters
- Select event dates and times using pickers
- Validate event form inputs
- Register for events and cancel registrations
- View event details
- Cache events locally using Room

### Campus Feed
- Create text and image posts
- Like and unlike posts
- Comment and reply to comments
- Delete personal posts
- Preview images in fullscreen

### User Profiles
- Register and log in
- Choose a unique username
- Edit username
- Upload profile pictures
- View attending events
- View personal posts
- View event, post, and like statistics

### Notifications
- In-app notification center
- Event registration notifications
- Post interaction notifications
- Unread notification indicators
- Mark notifications as read
- Firebase Cloud Messaging reception

### User Experience
- Material 3 design
- Light and dark themes
- Persistent theme preferences
- Bottom navigation
- Loading and error states

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| Jetpack Compose | Declarative UI |
| Material 3 | UI components and theming |
| MVVM | Application architecture |
| Repository Pattern | Data access abstraction |
| Hilt | Dependency injection |
| Firebase Authentication | User authentication |
| Cloud Firestore | Remote database and real-time updates |
| Room | Local event caching |
| DataStore | Persistent theme preferences |
| Kotlin Coroutines | Asynchronous operations |
| Flow | Reactive data streams |
| StateFlow | UI state management |
| Navigation Compose | Screen navigation |
| Coil | Image loading |
| ImgBB | Image uploads |
| WorkManager | Periodic event synchronization |
| Firebase Cloud Messaging | Push notification reception |
| Retrofit | REST API integration layer |
| OkHttp | HTTP communication |
| Kotlin Serialization | JSON serialization |
| JUnit | Unit testing |
| Turbine | Flow testing |
| Compose UI Testing | UI testing |
| Gradle | Build and dependency management |
| KSP | Code generation |

## Architecture

CampusHub follows an MVVM-style architecture with a repository layer.

```text
Jetpack Compose UI
        |
        v
    ViewModel
        |
        v
    Repository
        |
        +-------------------+
        |                   |
        v                   v
   Cloud Firestore        Room
        |
        v
  Remote Application Data
```

### UI Layer

Compose screens display application state and handle user interactions.

### ViewModel Layer

ViewModels manage UI state, process user actions, and coordinate asynchronous operations using coroutines and StateFlow.

### Repository Layer

Repositories manage data access and provide a consistent interface between ViewModels, Firebase, local storage, and external services.

### Local Caching

Room stores event information locally. Firestore updates synchronize the local event cache, and the event list observes Room through Flow.

```text
Cloud Firestore
        |
        v
EventsRepository
        |
        v
    Room Database
        |
        v
     Room Flow
        |
        v
    ViewModel
        |
        v
   Compose UI
```

This allows previously cached events to remain available when the network is unavailable.

### Dependency Injection

Hilt provides dependencies such as Firebase instances, repositories, and Room database components.

## Project Structure

```text
CampusHub/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/campushub/
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   ├── network/
│   │   │   │   │   └── repository/
│   │   │   │   ├── di/
│   │   │   │   ├── model/
│   │   │   │   ├── service/
│   │   │   │   ├── worker/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── auth/
│   │   │   │   │   ├── home/
│   │   │   │   │   ├── events/
│   │   │   │   │   ├── feed/
│   │   │   │   │   ├── profile/
│   │   │   │   │   ├── notifications/
│   │   │   │   │   └── theme/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── CampusHubApplication.kt
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle.kts
├── gradle/
│   ├── wrapper/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

## Application Screens

| Screen | Description |
|---|---|
| Login | Registration and account login |
| Home | Event browsing, search, and filtering |
| Event Details | Event information and RSVP |
| Feed | Posts, likes, and comments |
| Profile | Profile editing, statistics, and activity |
| Notifications | Notification history and read status |

## Screenshots

| Home | Event Details |
|---|---|
| Add screenshot | Add screenshot |

| Feed | Profile |
|---|---|
| Add screenshot | Add screenshot |

## Getting Started

### Prerequisites

- Android Studio
- Android SDK 37
- A compatible Gradle JDK
- Android emulator or physical device running API 24 or higher
- Internet connection
- Firebase project configuration
- Image-upload service configuration

### 1. Clone the Repository

```bash
git clone https://github.com/Simrat-07/CampusHub.git
cd CampusHub
```

### 2. Open the Project

Open the CampusHub directory in Android Studio.

### 3. Configure External Services

The application requires a Firebase development project for Authentication, Cloud Firestore, and Firebase Cloud Messaging.

The Android app expects its corresponding Firebase configuration in the `app/` module.

Image uploads require the configured image-upload service.

### 4. Sync Gradle

Select **File → Sync Project with Gradle Files**.

Gradle automatically downloads the dependencies declared in

- `app/build.gradle.kts`
- `gradle/libs.versions.toml`

Individual Android libraries do not require manual installation.

### 5. Run the Application

1. Select an emulator or connected Android device.
2. Select the `app` run configuration.
3. Click **Run**.

## Testing

### Unit Tests

```bash
./gradlew testDebugUnitTest
```

### Instrumented Tests

```bash
./gradlew connectedDebugAndroidTest
```

### Windows

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

The project includes ViewModel tests, event form validation tests, Room entity mapping tests, and Compose UI tests.

## Data Flow Example

### Event Registration

```text
Student taps Register
        |
        v
EventDetailScreen
        |
        v
EventDetailViewModel
        |
        v
EventsRepository
        |
        v
Cloud Firestore
        |
        v
Updated event data
        |
        v
Room cache synchronization
        |
        v
Compose UI updates
```

## Data Storage

### Cloud Firestore

Stores remote application data including

- Events
- Posts
- Comments
- Notifications
- Usernames

### Room

Stores event information locally, including descriptions, images, authors, timestamps, and attendee IDs.

### DataStore

Persists the user's dark-mode preference.

## Background Synchronization

WorkManager schedules periodic event synchronization.

The worker refreshes event data from Firestore and updates the Room database.

The repository also observes Firestore changes while the event list is being collected.

## Project Status

Completed

## Author

**Simratpal Singh**

GitHub — [Simrat-07](https://github.com/Simrat-07)

Repository — [CampusHub](https://github.com/Simrat-07/CampusHub)

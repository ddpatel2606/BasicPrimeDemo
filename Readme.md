# Prime Number Demo App
### Screen Shots
<table>
  <tr>
    <td>Prime number List</td>
     <td>Prime number List With Loading</td>
  </tr>
  <tr>
    <td><img src="screen-shots/1.png" width=270></td>
    <td><img src="screen-shots/2.png" width=270></td>
  </tr>
 </table>

## 🎥 Watch Full Demo

- [Download Demo Video (MP4)](screen-shots/3.mp4)

## Try the App
Download & install the <a href="apk/app-debug.apk">APK file<a/> to try the app.


### Tech stack & Open-source libraries
- SDK level 32 to 36 API
- Written in [Kotlin](https://kotlinlang.org/)
- [MVVM design pattern]("https://www.geeksforgeeks.org/android/mvvm-model-view-viewmodel-architecture-pattern-in-android/") with [Clean architecture principles]("https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html").
- Dependency injection with [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- Safe API call with [Retrofit](https://github.com/square/retrofit) & [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- Observing data changes and updating the UI state with [StateFlow](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-state-flow/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose) in one of the module with [Material 3 UI](https://m3.material.io/develop/android/jetpack-compose)
- [Jetpack](https://developer.android.com/jetpack) libraries
  - [Lifecycle](https://developer.android.com/topic/libraries/architecture/lifecycle) - Handling lifecycles with lifecycle-aware component
  - [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel) - Storing and managing UI-related data in a lifecycle-conscious way
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### Testing

- [Junit](https://junit.org/junit4/) (Unit tests)
- [MockK](https://mockk.io/) (mocking library for Kotlin)

## 🎯 Key Implementation and Decisions

### 1. Clean Architecture Implementation

**`Decision:`**
Implement Clean Architecture with strict separation between layers.

**`Rationale:`**
-	Ensures testability, scalability, and maintainability.
-	Enables mocking and independent testing of each layer.
-	Aligns with Android Architecture Guidelines and SOLID principles.

**`Implementation:`**
-	Domain Layer — Pure Kotlin business logic, no Android dependencies.
-	Data Layer — Room database, DAOs, and repository implementations.
-	Presentation Layer — Jetpack Compose UI + ViewModel-driven state.
-	Dependency Inversion — Interfaces define behavior; concrete implementations are injected via Hilt.



## Test Setup

- **`androidTest/`** → Instrumentation tests using **Espresso** and **Hilt Test** libraries.
- **`test/`** → Unit tests with **MockK**, and **Hilt**.

---

## Project Requirements

- Java 21+
- Android Studio Otter | 2025.2.1
- AGP 8.0+



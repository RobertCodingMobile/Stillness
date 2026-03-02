# 🌿 Stillness

**Stillness** is a minimalist, modern Android application designed to help you find your center. Escape the digital noise with curated ambient soundscapes and a focused meditation timer.

---

## ✨ Features

-   **🎯 Minimalist Focus**: A clean, distraction-free interface designed for immediate calm.
-   **🎧 Curated Ambient Sounds**: High-quality loops including Ocean Waves, Forest Atmosphere, Rainfall, and more.
-   **⏱️ Meditation Timer**: Integrated circular timer to track your sessions effortlessly.
-   **🎨 Material 3 Design**: Utilizing the latest Android design standards with a soothing dark theme.
-   **🚀 Modern Tech Stack**: Built with the latest experimental and stable Android libraries.

---

## 🛠️ Tech Stack

Stillness is built using cutting-edge Android development tools and best practices:

-   **Language**: [Kotlin](https://kotlinlang.org/) (2.2.20)
-   **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3
-   **Architecture**: MVVM (Model-View-ViewModel)
-   **Dependency Injection**: [Koin](https://insert-koin.io/) (4.1.1)
-   **Navigation**: [Navigation 3](https://developer.android.com/guide/navigation/navigation-3) (Experimental)
-   **Asynchronous Programming**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlinlang.org/docs/flow.html)
-   **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
-   **Serialization**: [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization)
-   **Testing**:
    -   Unit Testing: [JUnit 4](https://junit.org/junit4/)
    -   Mocking: [MockK](https://mockk.io/)
    -   Flow Testing: [Turbine](https://github.com/cashapp/turbine)

---

## 🏗️ Project Structure

The project follows a clean, modular structure:

-   `ui/`: Composable screens and custom components (like `CircularTimer`).
-   `viewModel/`: Logic and state management using `StillnessPlayerViewModel`.
-   `model/`: Data structures and domain models.
-   `sound/`: Media playback logic.
-   `di/`: Dependency injection modules using Koin.
-   `navigation/`: App routing using the new Navigation 3 API.

---

## Got Help from AI (Gemini and Claude)
- Gemini provided from UI refactor for adaptive screen
- Claude provided the MusicPlayer
- Documentation files have been provided by AI. First read, then act!

---

## 📸 Getting Started

1.  **Clone the repository**.
2.  **Open in Android Studio** (Ladybug or newer recommended).
3.  **Sync Gradle** and run on a device or emulator.

---

*“Peace is the result of retraining your mind to process life as it is, rather than as you think it should be.”*

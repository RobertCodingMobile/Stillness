# Jetpack Navigation 3 Guide

A comprehensive guide to mastering navigation in Jetpack Compose with Navigation 3, based on official Google documentation and best practices.

## Table of Contents

1. [Introduction](#introduction)
2. [Core Concepts](#core-concepts)
3. [Back Stack Management](#back-stack-management)
4. [Type-Safe Routes](#type-safe-routes)
5. [Nested Navigation Graphs](#nested-navigation-graphs)
6. [Passing Data Between Destinations](#passing-data-between-destinations)
7. [Graph Communication Patterns](#graph-communication-patterns)
8. [Testing Navigation](#testing-navigation)
9. [Best Practices](#best-practices)
10. [Real-World Example](#real-world-example)

---

## Introduction

Navigation 3 is a modern navigation library built from the ground up specifically for Jetpack Compose. It represents a fundamental reimagining of how navigation should work in modern Android applications, replacing the older Navigation 2 library with a Compose-first approach that gives developers complete control over navigation state.

### Key Features

- **Full back stack control** - You own the back stack as a simple, mutable state list
- **Type-safe routes** with Kotlin Serialization (no string-based routes)
- **Declarative state management** - Navigation is integrated with Compose state
- **Nested navigation graphs** for modular architecture
- **Adaptive layouts** - Support for multi-pane displays (list-detail, two-pane)
- **Deep linking** support
- **State scoping** for destinations on the back stack
- **Testable** navigation logic with no black-box internals
- **Predictive back** gesture support

### Key Differences from Navigation 2

| Aspect | Navigation 2 | Navigation 3 |
|--------|-------------|------------|
| Routes | String-based (error-prone) | Type-safe Kotlin objects |
| Back Stack | Hidden in library | Developer-controlled via state |
| API | `navController.navigate()` | `backStack.add()` |
| Display | `NavHost { composable() }` | `NavDisplay { entry() }` |
| Layout | Single pane only | Multi-pane via Scenes API |
| Control | Library controls navigation | You control navigation |

---

## Core Concepts

### NavKey and Routes

Routes define destinations in your navigation graph. In Navigation 3, routes are simple Kotlin objects that implement `NavKey` and are annotated with `@Serializable`.

```kotlin
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Simple destination (no arguments)
@Serializable
data object Home : NavKey

// Destination with required arguments
@Serializable
data class UserProfile(val userId: String) : NavKey

// Destination with optional arguments
@Serializable
data class Settings(
    val userId: String,
    val theme: String = "light",
    val notificationsEnabled: Boolean = true
) : NavKey

// Destination with complex types
@Serializable
data class SearchResults(
    val query: String,
    val filters: List<String> = emptyList()
) : NavKey
```

### Back Stack

The back stack is a `SnapshotStateList<Any>` that represents your navigation state. It's reactive and automatically observable by Compose.

```kotlin
val backStack = remember { mutableStateListOf<Any>(Home) }

// Navigate by adding to back stack
backStack.add(UserProfile(userId = "user123"))

// Go back by removing from back stack
backStack.removeLastOrNull()

// Clear back stack and start fresh
backStack.clear()
backStack.add(Home)
```

### NavDisplay

`NavDisplay` is a composable that observes the back stack and renders the appropriate content for each entry.

```kotlin
@Composable
fun AppNavigation(
    backStack: MutableList<Any> = remember { mutableStateListOf(Home) }
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is Home -> NavEntry(route) { HomeScreen() }
                is UserProfile -> NavEntry(route) { UserScreen(userId = route.userId) }
                is Settings -> NavEntry(route) { SettingsScreen() }
                else -> NavEntry(route) { Text("Unknown destination") }
            }
        }
    )
}
```

### NavEntry

`NavEntry` represents a single destination on the back stack. It wraps your content composable with the route information.

```kotlin
entry(route) {
    // Your composable content here
    ScreenContent()
}
```

---

## Back Stack Management

### Setup Dependencies

Add Navigation 3 dependencies to your `build.gradle.kts`:

```kotlin
// build.gradle.kts (app module)
plugins {
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    // Navigation 3 runtime
    implementation("androidx.navigation3:navigation3-runtime:1.0.0")
    
    // Navigation 3 UI (for NavDisplay)
    implementation("androidx.navigation3:navigation3-ui:1.0.0")
    
    // JSON serialization library
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.1")
    
    // Lifecycle components for state scoping
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.0")
}
```

### Creating and Managing Back Stack

```kotlin
@Composable
fun MyApp() {
    // Create a saveable back stack that persists across recompositions
    val backStack = rememberNavBackStack(
        initialKey = Home,
        saveableStateHolder = rememberSaveableStateHolder()
    )
    
    NavDisplay(
        backStack = backStack,
        onBack = { 
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = { route ->
            // Convert routes to NavEntry objects
            when (route) {
                is Home -> entry(route) { HomeScreen() }
                is UserProfile -> entry(route) { UserScreen(route.userId) }
                else -> entry(route) { Text("Unknown") }
            }
        }
    )
}
```

### Navigation Operations

```kotlin
// Add a new destination (navigate forward)
backStack.add(UserProfile(userId = "123"))

// Remove last destination (go back)
backStack.removeLastOrNull()

// Replace current destination
backStack.apply {
    removeLastOrNull()
    add(NewDestination())
}

// Pop to specific destination
backStack.apply {
    while (isNotEmpty() && last() !is Home) {
        removeLastOrNull()
    }
}

// Clear and start fresh
backStack.apply {
    clear()
    add(AuthScreen)
}

// Check current destination
val currentDestination = backStack.lastOrNull()
val isOnHome = currentDestination is Home
```

---

## Type-Safe Routes

Navigation 3 enforces type safety at compile time through Kotlin Serialization.

### Defining Routes

```kotlin
// All routes must implement NavKey and be @Serializable
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Screen : NavKey {
    @Serializable
    data object Home : Screen()
    
    @Serializable
    data class Profile(val userId: String) : Screen()
    
    @Serializable
    data class PostDetail(
        val postId: String,
        val authorId: String
    ) : Screen()
}

// Alternative: Using separate classes
@Serializable
data object HomeScreen : NavKey

@Serializable
data class ProfileScreen(val userId: String) : NavKey

@Serializable
data class SettingsScreen(
    val userId: String,
    val section: String = "general"
) : NavKey
```

### Navigating with Type Safety

```kotlin
// ✅ Type-safe navigation
backStack.add(ProfileScreen(userId = "user123"))
backStack.add(SettingsScreen(userId = "user123", section = "privacy"))

// ❌ Compiler catches errors at compile time
// backStack.add(ProfileScreen()) // Missing required parameter
// backStack.add(UnknownScreen()) // Not a valid NavKey
```

### Extracting Route Arguments

Routes automatically provide their arguments as properties:

```kotlin
when (val route = backStack.lastOrNull()) {
    is ProfileScreen -> {
        val userId = route.userId // Type-safe access
        UserProfileContent(userId = userId)
    }
    is SettingsScreen -> {
        val section = route.section // Type-safe access with default
        SettingsContent(section = section)
    }
    is HomeScreen -> HomeContent()
    else -> Text("Unknown screen")
}
```

---

## Nested Navigation Graphs

Nested graphs organize related screens into self-contained modules, improving code organization and scalability.

### Benefits of Nested Graphs

1. **Modularity**: Group related screens together
2. **Encapsulation**: Internal destinations are logically grouped
3. **Reusability**: Graph patterns can be reused across projects
4. **Simplified Management**: Easier to maintain complex navigation flows
5. **Clear Responsibility**: Each graph handles a specific feature or flow

### Architecture for Nested Graphs

```kotlin
// Root-level graph routes
@Serializable
data object AuthGraph : NavKey

@Serializable
data object MainGraph : NavKey

@Serializable
data object SettingsGraph : NavKey

// Auth graph destinations
@Serializable
data object LoginScreen : NavKey

@Serializable
data object RegisterScreen : NavKey

@Serializable
data object ForgotPasswordScreen : NavKey

// Main graph destinations
@Serializable
data object HomeScreen : NavKey

@Serializable
data class ProfileScreen(val userId: String) : NavKey

@Serializable
data object FeedScreen : NavKey

// Settings graph destinations
@Serializable
data object SettingsHomeScreen : NavKey

@Serializable
data object AccountSettingsScreen : NavKey

@Serializable
data object PrivacySettingsScreen : NavKey
```

### Creating Nested Graph Navigation

#### 1. Create Graph-Specific Back Stacks

```kotlin
// AuthGraph.kt
@Composable
fun AuthGraphNavigation(
    backStack: MutableList<Any> = remember { mutableStateListOf(LoginScreen) },
    onAuthSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is LoginScreen -> entry(route) {
                    LoginScreen(
                        onNavigateToRegister = onNavigateToRegister,
                        onLoginSuccess = onAuthSuccess
                    )
                }
                is RegisterScreen -> entry(route) {
                    RegisterScreen(
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onRegisterSuccess = onAuthSuccess
                    )
                }
                is ForgotPasswordScreen -> entry(route) {
                    ForgotPasswordScreen(
                        onNavigateBack = { backStack.removeLastOrNull() }
                    )
                }
                else -> entry(route) { Text("Unknown auth screen") }
            }
        }
    )
}
```

#### 2. Create Root Navigation Controller

```kotlin
@Composable
fun AppNavigation() {
    // Root back stack
    val backStack = remember { 
        mutableStateListOf<Any>(AuthGraph) 
    }
    
    // Graph-specific back stacks
    val authBackStack = remember { 
        mutableStateListOf<Any>(LoginScreen) 
    }
    val mainBackStack = remember { 
        mutableStateListOf<Any>(HomeScreen) 
    }
    val settingsBackStack = remember { 
        mutableStateListOf<Any>(SettingsHomeScreen) 
    }
    
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is AuthGraph -> entry(route) {
                    AuthGraphNavigation(
                        backStack = authBackStack,
                        onAuthSuccess = {
                            backStack.apply {
                                clear()
                                add(MainGraph)
                            }
                        },
                        onNavigateToRegister = {
                            authBackStack.add(RegisterScreen)
                        }
                    )
                }
                
                is MainGraph -> entry(route) {
                    MainGraphNavigation(
                        backStack = mainBackStack,
                        onNavigateToSettings = {
                            backStack.add(SettingsGraph)
                        },
                        onLogout = {
                            backStack.apply {
                                clear()
                                add(AuthGraph)
                            }
                            authBackStack.apply {
                                clear()
                                add(LoginScreen)
                            }
                        }
                    )
                }
                
                is SettingsGraph -> entry(route) {
                    SettingsGraphNavigation(
                        backStack = settingsBackStack,
                        onNavigateBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                
                else -> entry(route) { Text("Unknown graph") }
            }
        }
    )
}
```

#### 3. Main Graph Implementation

```kotlin
// MainGraph.kt
@Composable
fun MainGraphNavigation(
    backStack: MutableList<Any> = remember { 
        mutableStateListOf(HomeScreen) 
    },
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is HomeScreen -> entry(route) {
                    HomeScreen(
                        onNavigateToProfile = { userId ->
                            backStack.add(ProfileScreen(userId = userId))
                        },
                        onNavigateToSettings = onNavigateToSettings
                    )
                }
                
                is ProfileScreen -> entry(route) {
                    ProfileScreen(
                        userId = route.userId,
                        onNavigateBack = { backStack.removeLastOrNull() }
                    )
                }
                
                is FeedScreen -> entry(route) {
                    FeedScreen(
                        onNavigateToProfile = { userId ->
                            backStack.add(ProfileScreen(userId = userId))
                        }
                    )
                }
                
                else -> entry(route) { Text("Unknown main screen") }
            }
        }
    )
}
```

#### 4. Settings Graph Implementation

```kotlin
// SettingsGraph.kt
@Composable
fun SettingsGraphNavigation(
    backStack: MutableList<Any> = remember { 
        mutableStateListOf(SettingsHomeScreen) 
    },
    onNavigateBack: () -> Unit,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { 
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            } else {
                onNavigateBack()
            }
        },
        entryProvider = { route ->
            when (route) {
                is SettingsHomeScreen -> entry(route) {
                    SettingsHomeScreen(
                        onNavigateToAccount = {
                            backStack.add(AccountSettingsScreen)
                        },
                        onNavigateToPrivacy = {
                            backStack.add(PrivacySettingsScreen)
                        },
                        onNavigateBack = onNavigateBack
                    )
                }
                
                is AccountSettingsScreen -> entry(route) {
                    AccountSettingsScreen(
                        onNavigateBack = { backStack.removeLastOrNull() }
                    )
                }
                
                is PrivacySettingsScreen -> entry(route) {
                    PrivacySettingsScreen(
                        onNavigateBack = { backStack.removeLastOrNull() }
                    )
                }
                
                else -> entry(route) { Text("Unknown settings screen") }
            }
        }
    )
}
```

---

## Passing Data Between Destinations

In Navigation 3, data is passed through route arguments. The route object automatically carries the data to the destination.

### Method 1: Route Arguments (Recommended)

```kotlin
// Define route with data
@Serializable
data class UserDetailScreen(
    val userId: String,
    val userName: String,
    val userEmail: String
) : NavKey

// Navigate with data
backStack.add(UserDetailScreen(
    userId = "user123",
    userName = "John Doe",
    userEmail = "john@example.com"
))

// Access data in destination
when (val route = backStack.lastOrNull()) {
    is UserDetailScreen -> {
        UserDetailContent(
            userId = route.userId,
            userName = route.userName,
            email = route.userEmail
        )
    }
}
```

### Method 2: Load Data in ViewModel

For complex objects, pass only identifiers and load data from your data layer:

```kotlin
@Serializable
data class ProductDetailScreen(val productId: String) : NavKey

// ViewModel approach
@Composable
fun ProductDetailDestination(
    productId: String,
    viewModel: ProductDetailViewModel = viewModel(
        factory = ProductDetailViewModel.Factory(productId)
    )
) {
    val product by viewModel.product.collectAsState()
    
    when (product) {
        is Result.Loading -> CircularProgressIndicator()
        is Result.Success -> ProductDetailContent(product = (product as Result.Success).data)
        is Result.Error -> ErrorContent()
    }
}

// Navigation
entry(route) {
    if (route is ProductDetailScreen) {
        ProductDetailDestination(productId = route.productId)
    }
}
```

### Method 3: Graph-Scoped ViewModels

For sharing data within a graph:

```kotlin
@Composable
fun MainGraphNavigation() {
    // Create graph-scoped ViewModel
    val graphViewModel: GraphScopeViewModel = viewModel()
    
    val backStack = remember { mutableStateListOf<Any>(HomeScreen) }
    
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is HomeScreen -> entry(route) {
                    HomeScreen(
                        onSelectUser = { userId ->
                            graphViewModel.setSelectedUser(userId)
                            backStack.add(ProfileScreen(userId = userId))
                        }
                    )
                }
                
                is ProfileScreen -> entry(route) {
                    ProfileScreen(
                        // Can access shared ViewModel
                        sharedViewModel = graphViewModel,
                        userId = route.userId
                    )
                }
                
                else -> entry(route) { Text("Unknown") }
            }
        }
    )
}
```

---

## Graph Communication Patterns

### Pattern 1: Callback-Based Communication

```kotlin
@Composable
fun MainGraphNavigation(
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val backStack = remember { mutableStateListOf<Any>(HomeScreen) }
    
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is HomeScreen -> entry(route) {
                    HomeScreen(
                        onSettingsClick = onNavigateToSettings,
                        onLogoutClick = onLogout
                    )
                }
            }
        }
    )
}
```

### Pattern 2: Shared State Between Graphs

```kotlin
// Shared state holder
class AppStateHolder {
    private val _userState = mutableStateOf<User?>(null)
    val userState: State<User?> = _userState
    
    fun setUser(user: User) {
        _userState.value = user
    }
    
    fun clearUser() {
        _userState.value = null
    }
}

@Composable
fun AppNavigation(appState: AppStateHolder) {
    val backStack = remember { mutableStateListOf<Any>(AuthGraph) }
    val authBackStack = remember { mutableStateListOf<Any>(LoginScreen) }
    val mainBackStack = remember { mutableStateListOf<Any>(HomeScreen) }
    
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is AuthGraph -> entry(route) {
                    AuthGraphNavigation(
                        backStack = authBackStack,
                        onAuthSuccess = { user ->
                            appState.setUser(user)
                            backStack.apply {
                                clear()
                                add(MainGraph)
                            }
                        }
                    )
                }
                
                is MainGraph -> entry(route) {
                    MainGraphNavigation(
                        userState = appState.userState,
                        onLogout = {
                            appState.clearUser()
                            backStack.apply {
                                clear()
                                add(AuthGraph)
                            }
                        }
                    )
                }
            }
        }
    )
}
```

---

## Testing Navigation

### Principle: Decouple Composables from Navigation

**❌ Bad Practice:**
```kotlin
@Composable
fun ProfileScreen(backStack: MutableList<Any>) {
    Button(onClick = { backStack.add(SettingsScreen) }) {
        Text("Settings")
    }
}
```

**✅ Best Practice:**
```kotlin
@Composable
fun ProfileScreen(
    userId: String,
    onNavigateToSettings: () -> Unit
) {
    Button(onClick = onNavigateToSettings) {
        Text("Settings")
    }
}

// In navigation setup
entry(route) {
    ProfileScreen(
        userId = (route as ProfileScreen).userId,
        onNavigateToSettings = { backStack.add(SettingsScreen) }
    )
}
```

### Testing Individual Screens

```kotlin
@Test
fun profileScreen_clickSettings_triggersNavigation() {
    var settingsClicked = false

    composeTestRule.setContent {
        ProfileScreen(
            userId = "test123",
            onNavigateToSettings = { settingsClicked = true }
        )
    }

    composeTestRule.onNodeWithText("Settings").performClick()
    
    assertTrue(settingsClicked)
}
```

### Testing Back Stack Management

```kotlin
class NavigationTest {
    private val backStack = mutableStateListOf<Any>(HomeScreen)

    @Test
    fun backStack_addRoute_updatesBackStack() {
        assertEquals(1, backStack.size)
        assertEquals(HomeScreen, backStack.last())
        
        backStack.add(ProfileScreen(userId = "123"))
        
        assertEquals(2, backStack.size)
        assertEquals(ProfileScreen(userId = "123"), backStack.last())
    }

    @Test
    fun backStack_removeRoute_popsBackStack() {
        backStack.add(ProfileScreen(userId = "123"))
        assertEquals(2, backStack.size)
        
        backStack.removeLastOrNull()
        
        assertEquals(1, backStack.size)
        assertEquals(HomeScreen, backStack.last())
    }

    @Test
    fun backStack_clearAndAdd_clearsNavigation() {
        backStack.add(ProfileScreen(userId = "123"))
        backStack.add(SettingsScreen)
        
        backStack.apply {
            clear()
            add(HomeScreen)
        }
        
        assertEquals(1, backStack.size)
        assertEquals(HomeScreen, backStack.last())
    }
}
```

### Testing Navigation Flows

```kotlin
@Test
fun navigationFlow_authToMain_handlesTransition() {
    val backStack = mutableStateListOf<Any>(AuthGraph)
    
    // Simulate successful auth
    backStack.apply {
        clear()
        add(MainGraph)
    }
    
    assertTrue(backStack.last() is MainGraph)
}
```

---

## Best Practices

### ✅ DO

1. **Own your back stack** - Use a mutable state list for full control
2. **Use type-safe routes** - All routes must be `@Serializable`
3. **Pass only identifiers** - Don't pass large objects; load from data layer
4. **Decouple composables** - Pass callbacks instead of back stack references
5. **Use nested graphs** - Organize screens by feature/flow for modularity
6. **Scope state to graphs** - Use graph-specific ViewModels for data sharing
7. **Handle back correctly** - Check back stack size before popping
8. **Test navigation separately** - Decouple navigation from screen logic
9. **Use state holders** - For cross-graph communication
10. **Document graph boundaries** - Make nested graph responsibilities clear

### ❌ DON'T

1. **Don't pass large objects** via route arguments
2. **Don't expose back stack** to composable functions directly
3. **Don't navigate in ViewModel** - Use callbacks/events instead
4. **Don't create string-based routes** - Use type-safe routes only
5. **Don't ignore thread safety** - Always modify back stack on Main dispatcher
6. **Don't forget to handle empty back stack** - Check size before removeLastOrNull()
7. **Don't duplicate graph logic** - Extract shared functions
8. **Don't make back stack too deeply nested** - Flatten when possible for clarity
9. **Don't mix Navigation 2 and Navigation 3** - Choose one approach per app
10. **Don't ignore state persistence** - Use `rememberSaveableStateHolder()` for config changes

---

## Real-World Example

### Complete App Structure

```kotlin
// 1. Define all routes
@Serializable
sealed class AppRoute : NavKey

@Serializable
data object AuthGraph : AppRoute()

@Serializable
data object LoginScreen : AppRoute()

@Serializable
data object RegisterScreen : AppRoute()

@Serializable
data object MainGraph : AppRoute()

@Serializable
data object HomeScreen : AppRoute()

@Serializable
data class ProfileScreen(val userId: String) : AppRoute()

@Serializable
data object SettingsGraph : AppRoute()

@Serializable
data object SettingsHomeScreen : AppRoute()

@Serializable
data object AccountSettingsScreen : AppRoute()


// 2. Create screen composables (decoupled from navigation)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onNavigateToProfile: (String) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val users by viewModel.users.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            items(users) { user ->
                UserCard(
                    user = user,
                    onClick = { onNavigateToProfile(user.id) }
                )
            }
        }
        Button(onClick = onNavigateToSettings) {
            Text("Settings")
        }
    }
}

@Composable
fun ProfileScreen(
    userId: String,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(userId)
    ),
    onNavigateBack: () -> Unit
) {
    val userState by viewModel.userState.collectAsState()
    
    when (userState) {
        is Result.Loading -> CircularProgressIndicator()
        is Result.Success -> {
            val user = (userState as Result.Success<User>).data
            UserContent(user = user, onBack = onNavigateBack)
        }
        is Result.Error -> ErrorMessage(onRetry = { viewModel.retry() })
    }
}


// 3. Create graph navigation
@Composable
fun AuthGraphNavigation(
    backStack: MutableList<Any> = remember { mutableStateListOf(LoginScreen) },
    onAuthSuccess: () -> Unit
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is LoginScreen -> entry(route) {
                    LoginScreen(
                        onNavigateToRegister = { backStack.add(RegisterScreen) },
                        onLoginSuccess = onAuthSuccess
                    )
                }
                
                is RegisterScreen -> entry(route) {
                    RegisterScreen(
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onRegisterSuccess = onAuthSuccess
                    )
                }
                
                else -> entry(route) { Text("Unknown") }
            }
        }
    )
}

@Composable
fun MainGraphNavigation(
    backStack: MutableList<Any> = remember { mutableStateListOf(HomeScreen) },
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is HomeScreen -> entry(route) {
                    HomeScreen(
                        onNavigateToProfile = { userId ->
                            backStack.add(ProfileScreen(userId = userId))
                        },
                        onNavigateToSettings = onNavigateToSettings
                    )
                }
                
                is ProfileScreen -> entry(route) {
                    ProfileScreen(
                        userId = route.userId,
                        onNavigateBack = { backStack.removeLastOrNull() }
                    )
                }
                
                else -> entry(route) { Text("Unknown") }
            }
        }
    )
}

@Composable
fun SettingsGraphNavigation(
    backStack: MutableList<Any> = remember { mutableStateListOf(SettingsHomeScreen) },
    onNavigateBack: () -> Unit
) {
    NavDisplay(
        backStack = backStack,
        onBack = { 
            if (backStack.size > 1) backStack.removeLastOrNull()
            else onNavigateBack()
        },
        entryProvider = { route ->
            when (route) {
                is SettingsHomeScreen -> entry(route) {
                    SettingsHomeScreen(
                        onNavigateToAccount = { 
                            backStack.add(AccountSettingsScreen) 
                        },
                        onNavigateBack = onNavigateBack
                    )
                }
                
                is AccountSettingsScreen -> entry(route) {
                    AccountSettingsScreen(
                        onNavigateBack = { backStack.removeLastOrNull() }
                    )
                }
                
                else -> entry(route) { Text("Unknown") }
            }
        }
    )
}


// 4. Root navigation
@Composable
fun AppNavigation() {
    val rootBackStack = remember { mutableStateListOf<Any>(AuthGraph) }
    val authBackStack = remember { mutableStateListOf<Any>(LoginScreen) }
    val mainBackStack = remember { mutableStateListOf<Any>(HomeScreen) }
    val settingsBackStack = remember { mutableStateListOf<Any>(SettingsHomeScreen) }
    
    NavDisplay(
        backStack = rootBackStack,
        onBack = { rootBackStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is AuthGraph -> entry(route) {
                    AuthGraphNavigation(
                        backStack = authBackStack,
                        onAuthSuccess = {
                            rootBackStack.apply {
                                clear()
                                add(MainGraph)
                            }
                        }
                    )
                }
                
                is MainGraph -> entry(route) {
                    MainGraphNavigation(
                        backStack = mainBackStack,
                        onNavigateToSettings = { rootBackStack.add(SettingsGraph) },
                        onLogout = {
                            rootBackStack.apply {
                                clear()
                                add(AuthGraph)
                            }
                            authBackStack.apply {
                                clear()
                                add(LoginScreen)
                            }
                        }
                    )
                }
                
                is SettingsGraph -> entry(route) {
                    SettingsGraphNavigation(
                        backStack = settingsBackStack,
                        onNavigateBack = { rootBackStack.removeLastOrNull() }
                    )
                }
                
                else -> entry(route) { Text("Unknown graph") }
            }
        }
    )
}


// 5. MainActivity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAppTheme {
                AppNavigation()
            }
        }
    }
}
```

---

## Additional Resources

### Official Documentation
- Navigation 3 | App architecture | Android Developers
- Navigation 3 provides full control over back stack, allowing navigation as simple as adding and removing items from a list

### Sample Repositories
- [Navigation 3 Recipes](https://github.com/android/nav3-recipes) - Official Google samples for common use cases

### Key Takeaways

1. **You own the back stack** - Full control through a mutable state list
2. **Type-safe routes only** - No string-based routes or runtime crashes
3. **Compose-first design** - Built specifically for Jetpack Compose patterns
4. **Minimal data passing** - Pass IDs, load from data layer
5. **Testable by default** - Decouple composables from navigation logic
6. **Adaptive layouts supported** - Build multi-pane experiences natively
7. **Simple API** - Adding items = navigate, removing items = go back
8. **No black box** - Open, extensible, and observable
9. **Nested graphs** - Organize by feature for modular architecture
10. **State scoping** - Share state within graphs, isolate between graphs

---

**Last Updated**: February 2026
**Navigation 3 Version**: 1.0.0
**Kotlin Version**: 2.0+

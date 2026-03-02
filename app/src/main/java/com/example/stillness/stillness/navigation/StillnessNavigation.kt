package com.example.stillness.stillness.navigation

import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.stillness.stillness.ui.StillnessPlayerScreen
import com.example.stillness.stillness.ui.adaptive.StillnessAdaptiveScreen

@Composable
fun StillnessNavigation(
    modifier: Modifier = Modifier,
) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val backStack = rememberNavBackStack(MainScene)
    val isPlaying = rememberSaveable { mutableStateOf(false) }

    val displayExitPopup = rememberSaveable { mutableStateOf(false) }

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = {
            displayExitPopup.value = isPlaying.value
            if (!isPlaying.value)
                backStack.removeLastOrNull()
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = { route ->
            when (route) {
                is MainScene -> NavEntry(route) {
                    StillnessAdaptiveScreen(windowSizeClass) {
                        backStack.add(StillnessScene(it))
                    }
                }

                is StillnessScene -> NavEntry(route) {
                    StillnessPlayerScreen(
                        soundItem = route.soundItem,
                        displayExitPopup = displayExitPopup.value,
                        onExit = {
                            displayExitPopup.value = false
                            backStack.clear()
                            backStack.add(MainScene)
                        },
                        onDismiss = {
                            displayExitPopup.value = false
                        }) {
                        isPlaying.value = it
                    }
                }

                else -> NavEntry(route) {
                    Text("Unknown screen in stillness graph")
                }
            }

        }
    )
}

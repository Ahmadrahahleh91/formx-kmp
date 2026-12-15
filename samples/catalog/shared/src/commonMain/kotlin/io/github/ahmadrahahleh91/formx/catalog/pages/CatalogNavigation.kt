package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxSize
import io.github.ahmadrahahleh91.formx.catalog.theme.CatalogTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import io.github.ahmadrahahleh91.formx.material3.FormXProvider
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.runtime.entryProvider
import androidx.savedstate.serialization.SavedStateConfiguration
import io.github.ahmadrahahleh91.formx.catalog.screens.CatalogExampleScreen
import io.github.ahmadrahahleh91.formx.catalog.screens.CatalogHomeScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * One navigation graph and one set of screen implementations on Android and iOS.
 * Navigation 3's KMP serializer configuration prevents reflection-based Android-only
 * restoration from being used on Kotlin/Native.
 */
@Serializable
private data object CatalogHome : NavKey

@Serializable
private data class CatalogExample(val destination: String) : NavKey

private val catalogSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(CatalogHome::class, CatalogHome.serializer())
            subclass(CatalogExample::class, CatalogExample.serializer())
        }
    }
}

@Composable
public fun FormXCatalogApp() {
    val backStack = rememberNavBackStack(catalogSavedStateConfiguration, CatalogHome)

    var locale by rememberSaveable { mutableStateOf<String?>(null) }
    CatalogTheme {
      FormXProvider(locale = locale) {
        Surface(modifier = Modifier.fillMaxSize()) {
            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                },
                entryProvider = entryProvider {
                    entry<CatalogHome> {
                        CatalogHomeScreen(catalogExamplePages, locale, { locale = it }) { page ->
                            backStack.add(CatalogExample(page.destination.name))
                        }
                    }
                    entry<CatalogExample> { route ->
                        val destination = CatalogDestination.entries
                            .firstOrNull { it.name == route.destination } ?: CatalogDestination.HOME
                        key(destination) {
                            CatalogExampleScreen(
                                page = destination.page(),
                                onBack = {
                                    if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                                },
                            )
                        }
                    }
                },
            )
        }
    }
  }
}

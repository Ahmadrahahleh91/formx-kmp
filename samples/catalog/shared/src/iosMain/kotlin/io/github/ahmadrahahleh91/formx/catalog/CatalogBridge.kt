package io.github.ahmadrahahleh91.formx.catalog

import androidx.compose.ui.window.ComposeUIViewController
import io.github.ahmadrahahleh91.formx.catalog.pages.FormXCatalogApp
import platform.UIKit.UIViewController

/** Invoked from the tiny Swift host; all screens remain in commonMain. */
public fun createFormXCatalogViewController(): UIViewController =
    ComposeUIViewController { FormXCatalogApp() }

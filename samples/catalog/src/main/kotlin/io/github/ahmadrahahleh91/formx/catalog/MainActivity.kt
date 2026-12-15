package io.github.ahmadrahahleh91.formx.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.ahmadrahahleh91.formx.catalog.pages.FormXCatalogApp

/** Launches the catalog navigation shell. Example implementations live in the pages package. */
public class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FormXCatalogApp() }
    }
}

package com.albert.myvacation

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.albert.myvacation.di.allModules
import kotlinx.browser.document
import org.koin.core.context.startKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    startKoin { modules(allModules) }
    ComposeViewport(document.body!!) {
        App()
    }
}

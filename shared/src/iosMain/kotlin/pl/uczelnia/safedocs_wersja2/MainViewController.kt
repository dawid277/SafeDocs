package pl.uczelnia.safedocs_wersja2

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController {
    App(baza = zaleznosciIos.baza)
}
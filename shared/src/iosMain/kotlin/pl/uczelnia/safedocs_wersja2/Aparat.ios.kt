package pl.uczelnia.safedocs_wersja2

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
actual fun rememberLauncherAparatu(
    onZdjecieZrobione: (WynikZdjecia) -> Unit
): () -> Unit = {}

actual fun wczytajPodgladZdjecia(sciezkaPliku: String): ImageBitmap? = null
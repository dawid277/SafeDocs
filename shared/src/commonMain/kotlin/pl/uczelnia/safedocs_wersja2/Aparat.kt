package pl.uczelnia.safedocs_wersja2

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

data class WynikZdjecia(
    val nazwaPliku: String,
    val rozmiarBajty: Long,
    val sciezkaPliku: String
)

@Composable
expect fun rememberLauncherAparatu(
    onZdjecieZrobione: (WynikZdjecia) -> Unit
): () -> Unit

expect fun wczytajPodgladZdjecia(sciezkaPliku: String): ImageBitmap?
package pl.uczelnia.safedocs_wersja2

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
actual fun rememberLauncherAparatu(
    onZdjecieZrobione: (WynikZdjecia) -> Unit
): () -> Unit {
    val context = LocalContext.current
    var tymczasowyPlik by remember { mutableStateOf<File?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { sukces ->
        val plik = tymczasowyPlik
        if (sukces && plik != null && plik.exists() && plik.length() > 0L) {
            onZdjecieZrobione(
                WynikZdjecia(
                    nazwaPliku = plik.name,
                    rozmiarBajty = plik.length(),
                    sciezkaPliku = plik.absolutePath
                )
            )
        }
    }

    return {
        val katalog = File(context.cacheDir, "zdjecia").apply { mkdirs() }
        val plik = File(katalog, "dokument_${System.currentTimeMillis()}.jpg")
        tymczasowyPlik = plik
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            plik
        )
        launcher.launch(uri)
    }
}

actual fun wczytajPodgladZdjecia(sciezkaPliku: String): ImageBitmap? {
    return runCatching {
        val plik = File(sciezkaPliku)
        if (!plik.exists()) return null
        val opcje = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeFile(plik.absolutePath, opcje)?.asImageBitmap()
    }.getOrNull()
}
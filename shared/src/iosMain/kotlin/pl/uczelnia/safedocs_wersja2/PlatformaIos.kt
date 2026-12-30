package pl.uczelnia.safedocs_wersja2

import androidx.room3.Room
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
@OptIn(ExperimentalForeignApi::class)
private fun katalogDokumentow(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null
    )
    return requireNotNull(url?.path)
}
val zaleznosciIos: Zaleznosci by lazy {
    val baza = tworzBaze(
        Room.databaseBuilder<BazaDanych>(
            name = katalogDokumentow() + "/safedocs.db"
        )
    )
    val ustawienia = tworzUstawienia {
        katalogDokumentow() + "/" + NAZWA_PLIKU_USTAWIEN
    }
    Zaleznosci(baza, ustawienia)
}
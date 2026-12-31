package pl.uczelnia.safedocs_wersja2
import kotlinx.datetime.LocalDateTime
data class Dokument (
    val id: Int,
    val title: String,
    val fileName: String,
    val mimeType: String,
    val sizeInBytes: Long,
    val createdAt: LocalDateTime,
    val category: Int,
    val status: DocumentStatus,
    val isPinned: Boolean,
    val imagePath: String? = null
)

data class DokumentCategory (
    val id: Int,
    val name: String
)

data class  AppSettings (
    val compactView: Boolean = false,
    val darkMode: Boolean = false,
    val biometricLock: Boolean = true,
    val sizeUnit: String = "KB",
    val sortowanie: TrybSortowania = TrybSortowania.NAJNOWSZE
)

enum class DocumentStatus {
    ZABLOKOWANY,
    ODBLOKOWANY,
    ZARCHIWIZOWANY
}

val Kategorie = listOf(
    DokumentCategory(1, "Tożsamość"),
    DokumentCategory(2, "Finanse"),
    DokumentCategory(3, "Zdrowie"),
    DokumentCategory(4, "Praca"),
    DokumentCategory(5, "Edukacja")
)

val przykladoweDokumenty = listOf(
    Dokument(
        id = 1,
        title = "Skan dowodu osobistego",
        fileName = "dowod_osobisty_2026.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 1_450_240L,
        createdAt = LocalDateTime(2026, 1, 15, 9, 12, 0),
        category = Kategorie[0].id, // Tożsamość
        status = DocumentStatus.ZABLOKOWANY,
        isPinned = true
    ),
    Dokument(
        id = 2,
        title = "Paszport biometryczny",
        fileName = "paszport_strona_glowna.jpg",
        mimeType = "image/jpeg",
        sizeInBytes = 2_840_000L,
        createdAt = LocalDateTime(2026, 2, 3, 14, 45, 10),
        category = Kategorie[0].id, // Tożsamość
        status = DocumentStatus.ODBLOKOWANY,
        isPinned = false
    ),
    Dokument(
        id = 3,
        title = "Prawo jazdy kat. B",
        fileName = "prawo_jazdy_skan.png",
        mimeType = "image/png",
        sizeInBytes = 980_500L,
        createdAt = LocalDateTime(2025, 11, 20, 18, 5, 0),
        category = Kategorie[0].id, // Tożsamość
        status = DocumentStatus.ZARCHIWIZOWANY,
        isPinned = false
    ),
    Dokument(
        id = 4,
        title = "Umowa o pracę 2026",
        fileName = "umowa_o_prace_podpisana.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 3_120_640L,
        createdAt = LocalDateTime(2026, 3, 1, 8, 30, 0),
        category = Kategorie[1].id, // Finanse
        status = DocumentStatus.ZABLOKOWANY,
        isPinned = true
    ),
    Dokument(
        id = 5,
        title = "Zeznanie podatkowe PIT-37",
        fileName = "pit_37_upo_2025.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 640_120L,
        createdAt = LocalDateTime(2026, 4, 18, 21, 15, 40),
        category = Kategorie[1].id, // Finanse
        status = DocumentStatus.ODBLOKOWANY,
        isPinned = false
    ),
    Dokument(
        id = 6,
        title = "Polisa ubezpieczeniowa OC/AC",
        fileName = "polisa_auto_2026.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 1_125_000L,
        createdAt = LocalDateTime(2026, 5, 10, 11, 0, 0),
        category = Kategorie[1].id, // Finanse
        status = DocumentStatus.ZABLOKOWANY,
        isPinned = true
    ),
    Dokument(
        id = 7,
        title = "Wyciąg bankowy - lokata",
        fileName = "wyciag_oszczednosciowy.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 415_800L,
        createdAt = LocalDateTime(2026, 6, 2, 16, 20, 15),
        category = Kategorie[1].id, // Finanse
        status = DocumentStatus.ZARCHIWIZOWANY,
        isPinned = false
    ),
    Dokument(
        id = 8,
        title = "Wyniki badań krwi - morfologia",
        fileName = "morfologia_wyniki.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 520_400L,
        createdAt = LocalDateTime(2026, 7, 14, 7, 50, 0),
        category = Kategorie[2].id, // Zdrowie
        status = DocumentStatus.ODBLOKOWANY,
        isPinned = false
    ),
    Dokument(
        id = 9,
        title = "Karta szczepień i grupa krwi",
        fileName = "grupa_krwi_karta.jpg",
        mimeType = "image/jpeg",
        sizeInBytes = 1_890_300L,
        createdAt = LocalDateTime(2026, 8, 22, 13, 10, 5),
        category = Kategorie[2].id, // Zdrowie
        status = DocumentStatus.ZABLOKOWANY,
        isPinned = true
    ),
    Dokument(
        id = 10,
        title = "Wypis ze szpitala - ortopedia",
        fileName = "karta_informacyjna_szpital.pdf",
        mimeType = "application/pdf",
        sizeInBytes = 4_250_000L,
        createdAt = LocalDateTime(2026, 9, 5, 19, 40, 30),
        category = Kategorie[2].id, // Zdrowie
        status = DocumentStatus.ZARCHIWIZOWANY,
        isPinned = false
    )
)

//Funkcja do zamiany id kategorii na string
fun Dokument.pobierzNazweKategorii(): String {
    return Kategorie.firstOrNull { it.id == this.category }?.name ?: "Brak kategorii"
}
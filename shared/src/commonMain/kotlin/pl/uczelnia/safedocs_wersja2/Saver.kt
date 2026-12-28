package pl.uczelnia.safedocs_wersja2

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

// Klasa z 3 polami przechowująca kryteria filtrowania listy
data class StanFiltrow(
    val tekstWyszukiwania: String = "",
    val wybranaKategoriaId: Int? = null,
    val tylkoPrzypiete: Boolean = false
)

val StanFiltrowSaver: Saver<StanFiltrow, Any> = listSaver(
    save = { stan ->
        listOf(
            stan.tekstWyszukiwania,
            stan.wybranaKategoriaId ?: -1,
            stan.tylkoPrzypiete
        )
    },
    restore = { lista ->
        val zapisaneId = lista[1] as Int
        StanFiltrow(
            tekstWyszukiwania = lista[0] as String,
            wybranaKategoriaId = if (zapisaneId == -1) null else zapisaneId,
            tylkoPrzypiete = lista[2] as Boolean
        )
    }
)

// Saver dla klasy DokumentCategory w formularzu
val DokumentCategorySaver: Saver<DokumentCategory, Any> = listSaver(
    save = { kat -> listOf(kat.id, kat.name) },
    restore = { lista -> DokumentCategory(id = lista[0] as Int, name = lista[1] as String) }
)

// Saver dla ustawień aplikacji
val AppSettingsSaver: Saver<AppSettings, Any> = listSaver(
    save = { u -> listOf(u.compactView, u.darkMode, u.biometricLock, u.sizeUnit) },
    restore = { lista ->
        AppSettings(
            compactView = lista[0] as Boolean,
            darkMode = lista[1] as Boolean,
            biometricLock = lista[2] as Boolean,
            sizeUnit = lista[3] as String
        )
    }
)


// Saver dla listy dokumentów
val DokumentListSaver: Saver<List<Dokument>, Any> = listSaver(
    save = { lista ->
        lista.map { d ->
            listOf(
                d.id,
                d.title,
                d.fileName,
                d.mimeType,
                d.sizeInBytes,
                d.createdAt.toString(),
                d.category,
                d.status.name,
                d.isPinned,
                d.imagePath ?: ""
            )
        }
    },
    restore = { zapisane ->
        zapisane.map { element ->
            val pola = element as List<*>
            val katId = pola[6] as Int
            val sciezka = pola[9] as String
            Dokument(
                id = pola[0] as Int,
                title = pola[1] as String,
                fileName = pola[2] as String,
                mimeType = pola[3] as String,
                sizeInBytes = pola[4] as Long,
                createdAt = kotlinx.datetime.LocalDateTime.parse(pola[5] as String),
                category = pola[6] as Int,
                status = DocumentStatus.valueOf(pola[7] as String),
                isPinned = pola[8] as Boolean,
                imagePath = sciezka.ifEmpty { null }
            )
        }
    }
)


package pl.uczelnia.safedocs_wersja2

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

const val NAZWA_PLIKU_USTAWIEN = "ustawienia.preferences_pb"

fun tworzUstawienia(sciezka: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = { sciezka().toPath() }
    )

enum class TrybSortowania(val etykieta: String) {
    NAJNOWSZE("Najnowsze najpierw"),
    NAJSTARSZE("Najstarsze najpierw"),
    ALFABETYCZNIE("Alfabetycznie (A–Z)")
}

interface Ustawienia {
    fun ustawienia(domyslnyCiemnyMotyw: Boolean): Flow<AppSettings>
    suspend fun zapisz(noweUstawienia: AppSettings)
    suspend fun wyczysc()
}

class UstawieniaDataStore(
    private val magazyn: DataStore<Preferences>
) : Ustawienia {

    private val kluczTrybCiemny = booleanPreferencesKey("dark_mode")
    private val kluczWidokKompaktowy = booleanPreferencesKey("compact_view")
    private val kluczBlokada = booleanPreferencesKey("biometric_lock")
    private val kluczSortowanie = stringPreferencesKey("sortowanie")
    private val kluczJednostkaRozmiaru = stringPreferencesKey("size_unit")


    override fun ustawienia(domyslnyCiemnyMotyw: Boolean): Flow<AppSettings> =
        magazyn.data.map { prefs ->
            val zapisaneSortowanie = prefs[kluczSortowanie]
            val trybSortowania = TrybSortowania.entries.firstOrNull { it.name == zapisaneSortowanie }
                ?: TrybSortowania.NAJNOWSZE

            AppSettings(
                darkMode = prefs[kluczTrybCiemny] ?: domyslnyCiemnyMotyw,
                compactView = prefs[kluczWidokKompaktowy] ?: false,
                biometricLock = prefs[kluczBlokada] ?: false,
                sizeUnit = prefs[kluczJednostkaRozmiaru] ?: AppSettings().sizeUnit,
                sortowanie = trybSortowania
            )
        }

    override suspend fun zapisz(noweUstawienia: AppSettings) {
        magazyn.edit { prefs ->
            prefs[kluczTrybCiemny] = noweUstawienia.darkMode
            prefs[kluczWidokKompaktowy] = noweUstawienia.compactView
            prefs[kluczBlokada] = noweUstawienia.biometricLock
            prefs[kluczJednostkaRozmiaru] = noweUstawienia.sizeUnit
            prefs[kluczSortowanie] = noweUstawienia.sortowanie.name
        }
    }

    override suspend fun wyczysc() {
        magazyn.edit { prefs ->
            prefs.clear()
        }
    }
}

class Zaleznosci(
    val baza: BazaDanych,
    val ustawienia: DataStore<Preferences>
)

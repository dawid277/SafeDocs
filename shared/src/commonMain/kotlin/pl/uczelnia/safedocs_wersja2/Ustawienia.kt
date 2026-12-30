package pl.uczelnia.safedocs_wersja2

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath


const val NAZWA_PLIKU_USTAWIEN = "ustawienia.preferences_pb"
fun tworzUstawienia(sciezka: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = { sciezka().toPath() }
    )
interface Ustawienia {
    val najnowszeNajpierw: Flow<Boolean>
    suspend fun ustawKolejnosc(najnowsze: Boolean)
}
class UstawieniaDataStore(
    private val magazyn: DataStore<Preferences>
) : Ustawienia {
    private val klucz = booleanPreferencesKey("najnowsze_najpierw")
    override val najnowszeNajpierw: Flow<Boolean> =
        magazyn.data.map { it[klucz] ?: true }
    override suspend fun ustawKolejnosc(najnowsze: Boolean) {
        magazyn.edit { it[klucz] = najnowsze }
    }
}
class Zaleznosci(
    val baza: BazaDanych,
    val ustawienia: DataStore<Preferences>
)

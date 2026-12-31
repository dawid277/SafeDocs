package pl.uczelnia.safedocs_wersja2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

interface VatRepozytorium {
    val wszystkiePodmioty: Flow<List<PodmiotVat>>
    fun obserwujPoNip(nip: String): Flow<PodmiotVat?>
    suspend fun odswiez(nip: String, data: String): Boolean

    suspend fun usunWszystkie()
}

class VatRepozytoriumPamiec(
    private val api: VatApi = VatApiKtor()
) : VatRepozytorium {
    private val dane = MutableStateFlow(emptyMap<String, PodmiotVat>())

    override val wszystkiePodmioty: Flow<List<PodmiotVat>> =
        dane.map { it.values.toList() }

    override fun obserwujPoNip(nip: String): Flow<PodmiotVat?> =
        dane.map { it[nip] }

    override suspend fun odswiez(nip: String, data: String): Boolean {
        val wynik = api.pobierzPodmiotPoNip(nip, data) ?: return false
        dane.update { it + (wynik.nip to wynik) }
        return true
    }

    override suspend fun usunWszystkie() {
        dane.value = emptyMap()
    }
}

class VatRepozytoriumOffline(
    private val api: VatApi,
    private val dao: PodmiotVatDao
) : VatRepozytorium {

    override val wszystkiePodmioty: Flow<List<PodmiotVat>> =
        dao.obserwujWszystkie().map { lista -> lista.map { it.naModel() } }

    override fun obserwujPoNip(nip: String): Flow<PodmiotVat?> =
        dao.obserwujPoNip(nip).map { it?.naModel() }

    override suspend fun odswiez(nip: String, data: String): Boolean =
        withContext(Dispatchers.IO) {
            val wynik = api.pobierzPodmiotPoNip(nip, data) ?: return@withContext false
            dao.zapisz(wynik.naEncje(dataSprawdzenia = data))
            true
        }

    override suspend fun usunWszystkie() = withContext(Dispatchers.IO) {
        dao.usunWszystkie()
    }
}
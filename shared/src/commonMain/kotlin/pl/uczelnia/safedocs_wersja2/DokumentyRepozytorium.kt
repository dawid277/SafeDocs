package pl.uczelnia.safedocs_wersja2

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

interface DokumentyRepozytorium {
    val dokumenty: Flow<List<Dokument>>

    suspend fun dodaj(dokument: Dokument)
    suspend fun usun(id: Int)
    suspend fun zmienPrzypiecie(id: Int, czyPrzypiety: Boolean)
    suspend fun zablokujWszystkie()
    suspend fun usunWszystkie()
    fun wyszukaj(
        fraza: String,
        kategoriaId: Int?,
        tylkoPrzypiete: Boolean
    ): Flow<List<Dokument>>
    suspend fun aktualizuj(dokument: Dokument)
}

class DokumentyRepozytoriumPamiec(
    danePoczatkowe: List<Dokument> = przykladoweDokumenty
) : DokumentyRepozytorium {

    private val dane = MutableStateFlow(danePoczatkowe)
    override val dokumenty: Flow<List<Dokument>> = dane.asStateFlow()

    override suspend fun dodaj(dokument: Dokument) {
        dane.update { lista ->
            val noweId = (lista.maxOfOrNull { it.id } ?: 0) + 1
            val dokumentZId = if (dokument.id == 0) dokument.copy(id = noweId) else dokument
            listOf(dokumentZId) + lista
        }
    }

    override suspend fun usun(id: Int) {
        dane.update { lista ->
            lista.filterNot { it.id == id }
        }
    }

    override suspend fun zmienPrzypiecie(id: Int, czyPrzypiety: Boolean) {
        dane.update { lista ->
            lista.map { dok ->
                if (dok.id == id) dok.copy(isPinned = czyPrzypiety) else dok
            }
        }
    }

    override suspend fun zablokujWszystkie() {
        dane.update { lista ->
            lista.map { dok ->
                if (dok.status == DocumentStatus.ODBLOKOWANY) {
                    dok.copy(status = DocumentStatus.ZABLOKOWANY)
                } else {
                    dok
                }
            }
        }
    }

    override fun wyszukaj(
        fraza: String,
        kategoriaId: Int?,
        tylkoPrzypiete: Boolean
    ): Flow<List<Dokument>> = dokumenty.map { lista ->
        lista.filter { dok ->
            val pasujeTekst = fraza.isBlank() ||
                    dok.title.contains(fraza, ignoreCase = true) ||
                    dok.fileName.contains(fraza, ignoreCase = true)
            val pasujeKategoria = kategoriaId == null || dok.category == kategoriaId
            val pasujePrzypiecie = !tylkoPrzypiete || dok.isPinned
            pasujeTekst && pasujeKategoria && pasujePrzypiecie
        }
    }

    override suspend fun aktualizuj(dokument: Dokument) {
        dane.update { lista ->
            lista.map { dok -> if (dok.id == dokument.id) dokument else dok }
        }
    }

    override suspend fun usunWszystkie() {
        dane.value = emptyList()
    }
}

class DokumentyRepozytoriumRoom(
    private val kategoriaDao: KategoriaDao,
    private val dokumentDao: DokumentDao
) : DokumentyRepozytorium {

    override val dokumenty: Flow<List<Dokument>> =
        dokumentDao.obserwujWszystkie().map { lista ->
            lista.map { it.naModel() }
        }

    override suspend fun dodaj(dokument: Dokument) = withContext(Dispatchers.IO) {
        val domyslnaKat = Kategorie.firstOrNull { it.id == dokument.category }
        if (domyslnaKat != null) {
            kategoriaDao.wstaw(KategoriaEntity(id = domyslnaKat.id, nazwa = domyslnaKat.name))
        }
        dokumentDao.wstaw(dokument.naEncje())
        Unit
    }

    override suspend fun aktualizuj(dokument: Dokument) = withContext(Dispatchers.IO) {
        val domyslnaKat = Kategorie.firstOrNull { it.id == dokument.category }
        if (domyslnaKat != null) {
            kategoriaDao.wstaw(KategoriaEntity(id = domyslnaKat.id, nazwa = domyslnaKat.name))
        }
        dokumentDao.aktualizuj(dokument.naEncje())
    }

    override suspend fun usun(id: Int) = withContext(Dispatchers.IO) {
        dokumentDao.usun(id)
    }

    override suspend fun zmienPrzypiecie(id: Int, czyPrzypiety: Boolean) = withContext(Dispatchers.IO) {
        val encja = dokumentDao.pobierzPoId(id) ?: return@withContext
        dokumentDao.aktualizuj(encja.copy(isPinned = czyPrzypiety))
    }

    override fun wyszukaj(
        fraza: String,
        kategoriaId: Int?,
        tylkoPrzypiete: Boolean
    ): Flow<List<Dokument>> =
        dokumentDao.wyszukaj(
            fraza = fraza,
            kategoriaId = kategoriaId,
            tylkoPrzypiete = tylkoPrzypiete
        ).map { lista ->
            lista.map { it.naModel() }
        }

    override suspend fun zablokujWszystkie() = withContext(Dispatchers.IO) {
        dokumentDao.zmienStatusWszystkich(
            staryStatus = DocumentStatus.ODBLOKOWANY.name,
            nowyStatus = DocumentStatus.ZABLOKOWANY.name
        )
    }

    override suspend fun usunWszystkie() = withContext(Dispatchers.IO){
        dokumentDao.usunWszystkie()
    }
}

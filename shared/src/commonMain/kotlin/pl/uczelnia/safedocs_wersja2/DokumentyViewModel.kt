package pl.uczelnia.safedocs_wersja2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StanVat(
    val nip: String = "",
    val data: String = "2026-12-29",
    val podmiot: PodmiotVat? = null,
    val ladowanie: Boolean = false,
    val blad: String? = null
)
data class StanAplikacji(
    val dokumenty: List<Dokument> = emptyList(),
    val ustawienia: AppSettings = AppSettings(),
    val wybranaZakladka: Zakladka = Zakladka.DOKUMENTY,
    val wybranyDokumentId: Int? = null,
    val czyFormularzOtwarty: Boolean = false,
    val stanVat: StanVat = StanVat(),
    val komunikatBledu: String? = null,
    val edytowanyDokument: Dokument? = null
)

class DokumentyViewModel(
    private val repozytorium: DokumentyRepozytorium = DokumentyRepozytoriumPamiec(),
    private val vatRepozytorium: VatRepozytorium = VatRepozytoriumPamiec(),
    private val ustawieniaDataStore: Ustawienia? = null,
    domyslnyCiemnyMotyw: Boolean = false
) : ViewModel() {

    private val ustawienia = MutableStateFlow(AppSettings(darkMode = domyslnyCiemnyMotyw))
    init {
        ustawieniaDataStore?.let { ds ->
            viewModelScope.launch {
                ds.ustawienia(domyslnyCiemnyMotyw).collect { wczytane ->
                    ustawienia.value = wczytane
                }
            }
        }
    }
    private val wybranaZakladka = MutableStateFlow(Zakladka.DOKUMENTY)
    private val wybranyDokumentId = MutableStateFlow<Int?>(null)
    private val czyFormularzOtwarty = MutableStateFlow(false)
    private val stanVat = MutableStateFlow(StanVat())
    private val komunikatBledu = MutableStateFlow<String?>(null)
    private val edytowanyDokument = MutableStateFlow<Dokument?>(null)
    private val _aktualnyNip = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    private val podmiotZBazy: StateFlow<PodmiotVat?> = _aktualnyNip
        .flatMapLatest { nip ->
            vatRepozytorium.obserwujPoNip(nip)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val stanLokalny = combine(
        repozytorium.dokumenty,
        ustawienia,
        wybranaZakladka,
        wybranyDokumentId,
        czyFormularzOtwarty
    ) { listaDokumentow, aktualneUstawienia, zakladka, dokumentId, formularzOtwarty ->
        StanAplikacji(
            dokumenty = listaDokumentow,
            ustawienia = aktualneUstawienia,
            wybranaZakladka = zakladka,
            wybranyDokumentId = dokumentId,
            czyFormularzOtwarty = formularzOtwarty
        )
    }
    val stan: StateFlow<StanAplikacji> = combine(
        stanLokalny,
        stanVat,
        podmiotZBazy,
        komunikatBledu,
        edytowanyDokument
    ) { bazowy, vat, zBazy, blad, edytowany ->
        bazowy.copy(stanVat = vat.copy(podmiot = zBazy), komunikatBledu = blad, edytowanyDokument = edytowany)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StanAplikacji(ustawienia = AppSettings(darkMode = domyslnyCiemnyMotyw))
    )

    fun wyczyscBlad() {
        komunikatBledu.value = null
    }

    fun wybierzZakladke(zakladka: Zakladka) {
        wybranaZakladka.value = zakladka
    }

    fun otworzSzczegoly(dokumentId: Int?) {
        wybranyDokumentId.value = dokumentId
    }

    fun otworzEdycje(dokument: Dokument) {
        edytowanyDokument.value = dokument
        czyFormularzOtwarty.value = true
    }
    fun ustawFormularzOtwarty(otwarty: Boolean) {
        czyFormularzOtwarty.value = otwarty
        if (!otwarty) {
            edytowanyDokument.value = null
        }
    }

    fun zmienUstawienia(noweUstawienia: AppSettings) {
        ustawienia.value = noweUstawienia
        ustawieniaDataStore?.let { ds ->
            viewModelScope.launch {
                ds.zapisz(noweUstawienia)
            }
        }
    }

    fun dodajDokument(nowyDokument: Dokument, poZapisie: (Int) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val nastepneId = (stan.value.dokumenty.maxOfOrNull { it.id } ?: 0) + 1
                val dokumentZId =
                    if (nowyDokument.id == 0) nowyDokument.copy(id = nastepneId) else nowyDokument
                repozytorium.dodaj(dokumentZId)
                czyFormularzOtwarty.value = false
                wybranyDokumentId.value = dokumentZId.id
                poZapisie(dokumentZId.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                komunikatBledu.value = "Nie udało się zapisać dokumentu w bazie danych."
            }
        }
    }

    fun aktualizujDokument(dokument: Dokument) {
        viewModelScope.launch {
            try {
                repozytorium.aktualizuj(dokument)
                edytowanyDokument.value = null
                czyFormularzOtwarty.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                komunikatBledu.value = "Nie udało się zaktualizować dokumentu."
            }
        }
    }

    fun usunDokument(id: Int) {
        viewModelScope.launch {
            try {
                repozytorium.usun(id)
                if (wybranyDokumentId.value == id) {
                    wybranyDokumentId.value = null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                komunikatBledu.value = "Nie udało się usunąć dokumentu."
            }
        }
    }

    fun zmienPrzypiecie(id: Int, czyPrzypiety: Boolean) {
        viewModelScope.launch {
            try {
                repozytorium.zmienPrzypiecie(id, czyPrzypiety)
            } catch (e: CancellationException){
                throw  e
            } catch (e: Exception) {
                komunikatBledu.value = "Nie udało się zmienić przypięcia dokumentu."
            }
        }
    }

    fun zablokujSejfJesliWlaczone() {
        if (ustawienia.value.biometricLock) {
            viewModelScope.launch {
                try {
                    repozytorium.zablokujWszystkie()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception){
                    komunikatBledu.value = "Nie udało się zablokować dokumentów."
                }
            }
        }
    }

    fun zmienNip(nowyNip: String) {
        val czysty = nowyNip.filter { ch -> ch.isDigit() }.take(10)
        _aktualnyNip.value = czysty
        stanVat.update { it.copy(nip = czysty, blad = null) }
    }

    fun zmienData(nowaData: String) {
        stanVat.update { it.copy(data = nowaData) }
    }
    fun sprawdzNip(nip: String, data: String) {
        val czystyNip = nip.trim()
        _aktualnyNip.value = czystyNip
        viewModelScope.launch {
            stanVat.update { it.copy(ladowanie = true, blad = null) }
            try {
                val znaleziono = vatRepozytorium.odswiez(czystyNip, data)
                if (!znaleziono) {
                    stanVat.update {
                        it.copy(
                            ladowanie = false,
                            blad = "Nie znaleziono podmiotu dla podanego NIP."
                        )
                    }
                } else {
                    stanVat.update { it.copy(ladowanie = false, blad = null) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                stanVat.update {
                    it.copy(
                        ladowanie = false,
                        blad = opisBledu(e)
                    )
                }
            }
        }
    }
    fun wyczyscWynikVat() {
        stanVat.value = StanVat()
        _aktualnyNip.value = ""
    }
    private val _filtry = MutableStateFlow(StanFiltrow())

    fun zmienFiltry(noweFiltry: StanFiltrow) {
        _filtry.value = noweFiltry
    }

    fun usunWszystkieDane(domyslnyCiemnyMotyw: Boolean = false) {
        viewModelScope.launch {
            try {
                repozytorium.usunWszystkie()
                vatRepozytorium.usunWszystkie()
                ustawieniaDataStore?.wyczysc()

                // Reset stanu w pamięci aplikacji
                ustawienia.value = AppSettings(darkMode = domyslnyCiemnyMotyw)
                wybranyDokumentId.value = null
                edytowanyDokument.value = null
                czyFormularzOtwarty.value = false
                stanVat.value = StanVat()
                _aktualnyNip.value = ""
                _filtry.value = StanFiltrow()
                wybranaZakladka.value = Zakladka.DOKUMENTY
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                komunikatBledu.value = "Nie udało się usunąć wszystkich danych."
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val dokumenty: StateFlow<List<Dokument>> = combine(
        _filtry.flatMapLatest { f ->
            repozytorium.wyszukaj(
                fraza = f.tekstWyszukiwania.trim(),
                kategoriaId = f.wybranaKategoriaId,
                tylkoPrzypiete = f.tylkoPrzypiete
            )
        },
        ustawienia
    ) { lista, aktualneUstawienia ->
        when (aktualneUstawienia.sortowanie) {
            TrybSortowania.NAJNOWSZE -> lista.sortedByDescending { it.id }
            TrybSortowania.NAJSTARSZE -> lista.sortedBy { it.id }
            TrybSortowania.ALFABETYCZNIE -> lista.sortedBy { it.title.lowercase() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )
}

internal fun opisBledu(e: Exception): String = when (e) {
    is HttpRequestTimeoutException ->
        "Serwer nie odpowiada. Spróbuj ponownie."
    is ClientRequestException ->
        "Żądanie odrzucone (kod ${e.response.status.value})."
    is ServerResponseException ->
        "Błąd serwera (kod ${e.response.status.value})."
    is ContentConvertException ->
        "Odpowiedź serwera ma nieoczekiwany format."
    else ->
        "Brak połączenia z Internetem."
}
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
    val stanVat: StanVat = StanVat()
)

class DokumentyViewModel(
    private val repozytorium: DokumentyRepozytorium = DokumentyRepozytoriumPamiec(),
    private val vatApi: VatApi = VatApiKtor(),
    domyslnyCiemnyMotyw: Boolean = false
) : ViewModel() {

    private val ustawienia = MutableStateFlow(AppSettings(darkMode = domyslnyCiemnyMotyw))
    private val wybranaZakladka = MutableStateFlow(Zakladka.DOKUMENTY)
    private val wybranyDokumentId = MutableStateFlow<Int?>(null)
    private val czyFormularzOtwarty = MutableStateFlow(false)
    private val stanVat = MutableStateFlow(StanVat())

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
        stanVat
    ) { bazowy, vat ->
        bazowy.copy(stanVat = vat)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StanAplikacji(ustawienia = AppSettings(darkMode = domyslnyCiemnyMotyw))
    )

    fun wybierzZakladke(zakladka: Zakladka) {
        wybranaZakladka.value = zakladka
    }

    fun otworzSzczegoly(dokumentId: Int?) {
        wybranyDokumentId.value = dokumentId
    }

    fun ustawFormularzOtwarty(otwarty: Boolean) {
        czyFormularzOtwarty.value = otwarty
    }

    fun zmienUstawienia(noweUstawienia: AppSettings) {
        ustawienia.value = noweUstawienia
    }

    fun dodajDokument(nowyDokument: Dokument, poZapisie: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val nastepneId = (stan.value.dokumenty.maxOfOrNull { it.id } ?: 0) + 1
            val dokumentZId = if (nowyDokument.id == 0) nowyDokument.copy(id = nastepneId) else nowyDokument
            repozytorium.dodaj(dokumentZId)
            czyFormularzOtwarty.value = false
            wybranyDokumentId.value = dokumentZId.id
            poZapisie(dokumentZId.id)
        }
    }

    fun usunDokument(id: Int) {
        viewModelScope.launch {
            repozytorium.usun(id)
            if (wybranyDokumentId.value == id) {
                wybranyDokumentId.value = null
            }
        }
    }

    fun zmienPrzypiecie(id: Int, czyPrzypiety: Boolean) {
        viewModelScope.launch {
            repozytorium.zmienPrzypiecie(id, czyPrzypiety)
        }
    }

    fun zablokujSejfJesliWlaczone() {
        if (ustawienia.value.biometricLock) {
            viewModelScope.launch {
                repozytorium.zablokujWszystkie()
            }
        }
    }

    fun zmienNip(nowyNip: String) {
        stanVat.update { it.copy(nip = nowyNip.filter { ch -> ch.isDigit() }.take(10)) }
    }

    fun zmienData(nowaData: String) {
        stanVat.update { it.copy(data = nowaData) }
    }
    fun sprawdzNip(nip: String, data: String) {
        viewModelScope.launch {
            stanVat.update { it.copy(ladowanie = true, blad = null) }
            try {
                val podmiot = vatApi.pobierzPodmiotPoNip(nip.trim(), data)
                if (podmiot != null) {
                    stanVat.update {
                        it.copy(podmiot = podmiot, ladowanie = false, blad = null)
                    }
                } else {
                    stanVat.update {
                        it.copy(
                            podmiot = null,
                            ladowanie = false,
                            blad = "Nie znaleziono podmiotu dla podanego NIP."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                stanVat.update {
                    it.copy(
                        podmiot = null,
                        ladowanie = false,
                        blad = opisBledu(e)
                    )
                }
            }
        }
    }
    fun wyczyscWynikVat() {
        stanVat.value = StanVat()
    }

    private val _filtry = MutableStateFlow(StanFiltrow())

    fun zmienFiltry(noweFiltry: StanFiltrow) {
        _filtry.value = noweFiltry
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val dokumenty: StateFlow<List<Dokument>> = _filtry
        .flatMapLatest { f ->
            repozytorium.wyszukaj(
                fraza = f.tekstWyszukiwania.trim(),
                kategoriaId = f.wybranaKategoriaId,
                tylkoPrzypiete = f.tylkoPrzypiete
            )
        }
        .stateIn(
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
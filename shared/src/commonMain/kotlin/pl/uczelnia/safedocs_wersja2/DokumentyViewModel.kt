package pl.uczelnia.safedocs_wersja2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StanAplikacji(
    val dokumenty: List<Dokument> = emptyList(),
    val ustawienia: AppSettings = AppSettings(),
    val wybranaZakladka: Zakladka = Zakladka.DOKUMENTY,
    val wybranyDokumentId: Int? = null,
    val czyFormularzOtwarty: Boolean = false
)

class DokumentyViewModel(
    private val repozytorium: DokumentyRepozytorium = DokumentyRepozytoriumPamiec(),
    domyslnyCiemnyMotyw: Boolean = false
) : ViewModel() {

    private val ustawienia = MutableStateFlow(AppSettings(darkMode = domyslnyCiemnyMotyw))
    private val wybranaZakladka = MutableStateFlow(Zakladka.DOKUMENTY)
    private val wybranyDokumentId = MutableStateFlow<Int?>(null)
    private val czyFormularzOtwarty = MutableStateFlow(false)

    val stan: StateFlow<StanAplikacji> = combine(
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
}
package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.tab_dokumenty
import safedocs_wersja2.shared.generated.resources.tab_statystyki
import safedocs_wersja2.shared.generated.resources.tab_ustawienia
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState


enum class Zakladka(val tytulRes: StringResource, val ikona: ImageVector) {
    DOKUMENTY(Res.string.tab_dokumenty, Icons.Default.Description),
    STATYSTYKI(Res.string.tab_statystyki, Icons.Default.BarChart),
    USTAWIENIA(Res.string.tab_ustawienia, Icons.Default.Settings)
}

@Composable
fun App(zaleznosci: Zaleznosci) {
    val czySystemowyCiemny = isSystemInDarkTheme()
    val repozytorium = remember(zaleznosci.baza) {
        DokumentyRepozytoriumRoom(
            kategoriaDao = zaleznosci.baza.kategoriaDao(),
            dokumentDao = zaleznosci.baza.dokumentDao()
        )
    }
    val vatRepozytorium = remember(zaleznosci.baza) {
        VatRepozytoriumOffline(
            api = VatApiKtor(),
            dao = zaleznosci.baza.podmiotVatDao()
        )
    }
    val ustawieniaDataStore = remember(zaleznosci.ustawienia) {
        UstawieniaDataStore(zaleznosci.ustawienia)
    }
    val viewModel: DokumentyViewModel = viewModel {
        DokumentyViewModel(
            repozytorium = repozytorium,
            vatRepozytorium = vatRepozytorium,
            ustawieniaDataStore = ustawieniaDataStore,
            domyslnyCiemnyMotyw = czySystemowyCiemny
        )
    }

    val stan by viewModel.stan.collectAsStateWithLifecycle()
    val sekundyWAplikacji = rememberCzasWAplikacji()
    var filtry by rememberSaveable(stateSaver = StanFiltrowSaver) {
        mutableStateOf(StanFiltrow())
    }

    LaunchedEffect(filtry) {
        viewModel.zmienFiltry(filtry)
    }
    val dokumenty by viewModel.dokumenty.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(stan.komunikatBledu) {
        stan.komunikatBledu?.let { komunikat ->
            snackbarHostState.showSnackbar(komunikat)
            viewModel.wyczyscBlad()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val czySzerokiEkran = maxWidth >= 600.dp
        val czyPokazacDolnyPasek =
            !stan.czyFormularzOtwarty && (czySzerokiEkran || stan.wybranyDokumentId == null)

        AppTheme(darkTheme = stan.ustawienia.darkMode) {
            ObserwatorCyklu("App")

            AutomatycznaBlokadaSejfu(
                czyWlaczone = stan.ustawienia.biometricLock,
                onZablokujSejf = { viewModel.zablokujSejfJesliWlaczone() }
            )

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (czyPokazacDolnyPasek) {
                        NavigationBar(
                            modifier = Modifier.height(88.dp),
                            windowInsets = WindowInsets(0.dp)
                        ) {
                            Zakladka.entries.forEach { zakladka ->
                                val czyWybrana = stan.wybranaZakladka == zakladka
                                val etykieta = stringResource(zakladka.tytulRes)
                                NavigationBarItem(
                                    selected = czyWybrana,
                                    onClick = { viewModel.wybierzZakladke(zakladka) },
                                    icon = {
                                        Icon(
                                            imageVector = zakladka.ikona,
                                            contentDescription = etykieta
                                        )
                                    },
                                    label = { Text(etykieta, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val mod = Modifier.padding(innerPadding)

                when {
                    stan.czyFormularzOtwarty -> {
                        EkranFormularza(
                            edytowanyDokument = stan.edytowanyDokument,
                            onPowrot = { viewModel.ustawFormularzOtwarty(false) },
                            onZapisz = { dok ->
                                if (stan.edytowanyDokument == null) {
                                    viewModel.dodajDokument(dok)
                                } else {
                                    viewModel.aktualizujDokument(dok)
                                }
                            },
                            onNipChange = { viewModel.zmienNip(it) },
                            onDataChange = { viewModel.zmienData(it) },
                            stanVat = stan.stanVat,
                            onSprawdzNip = { nip, data -> viewModel.sprawdzNip(nip, data) },
                            modifier = mod
                        )
                    }

                    !czySzerokiEkran && stan.wybranyDokumentId != null -> {
                        val dok = stan.dokumenty.find { it.id == stan.wybranyDokumentId }
                        if (dok != null) {
                            EkranSzczegolow(
                                dokument = dok,
                                onPowrot = { viewModel.otworzSzczegoly(null) },
                                onEdytujKlikniete = { viewModel.otworzEdycje(dok) },
                                onUsunKlikniete = { viewModel.usunDokument(dok.id) },
                                onZmianaPrzypiecia = { czyPrzypiety ->
                                    viewModel.zmienPrzypiecie(dok.id, czyPrzypiety)
                                },
                                onNipChange = { viewModel.zmienNip(it) },
                                onDataChange = { viewModel.zmienData(it) },
                                stanVat = stan.stanVat,
                                onSprawdzNip = { nip, data -> viewModel.sprawdzNip(nip, data) },
                                modifier = mod
                            )
                        } else {
                            LaunchedEffect(stan.wybranyDokumentId) {
                                viewModel.otworzSzczegoly(null)
                            }
                        }
                    }

                    else -> {
                        when (stan.wybranaZakladka) {
                            Zakladka.DOKUMENTY -> {
                                if (czySzerokiEkran) {
                                    // Szeroki ekran (>= 600 dp): Lista i Szczegóły obok siebie
                                    val aktywnyDok = dokumenty.find { it.id == stan.wybranyDokumentId }
                                        ?: dokumenty.firstOrNull()

                                    Row(modifier = mod.fillMaxSize()) {
                                        EkranListy(
                                            dokumenty = dokumenty,
                                            filtry = filtry,
                                            onZmienFiltry = { filtry = it },
                                            widokKompaktowy = stan.ustawienia.compactView,
                                            onDokumentKlikniety = { dok ->
                                                viewModel.otworzSzczegoly(dok.id)
                                            },
                                            onDodajKlikniete = { viewModel.ustawFormularzOtwarty(true) },
                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                        )
                                        VerticalDivider()
                                        if (aktywnyDok != null) {
                                            EkranSzczegolow(
                                                dokument = aktywnyDok,
                                                onPowrot = {},
                                                pokazPowrot = false,
                                                onUsunKlikniete = {
                                                    viewModel.usunDokument(aktywnyDok.id)
                                                },
                                                onEdytujKlikniete = { viewModel.otworzEdycje(aktywnyDok) },
                                                onZmianaPrzypiecia = { czyPrzypiety ->
                                                    viewModel.zmienPrzypiecie(
                                                        aktywnyDok.id,
                                                        czyPrzypiety
                                                    )
                                                },
                                                onNipChange = { viewModel.zmienNip(it) },
                                                onDataChange = { viewModel.zmienData(it) },
                                                stanVat = stan.stanVat,
                                                onSprawdzNip = { nip, data -> viewModel.sprawdzNip(nip, data) },
                                                modifier = Modifier.weight(1f).fillMaxHeight()
                                            )
                                        }
                                    }
                                } else {
                                    EkranListy(
                                        dokumenty = dokumenty,
                                        filtry = filtry,
                                        onZmienFiltry = { filtry = it },
                                        widokKompaktowy = stan.ustawienia.compactView,
                                        onDokumentKlikniety = { dok -> viewModel.otworzSzczegoly(dok.id) },
                                        onDodajKlikniete = { viewModel.ustawFormularzOtwarty(true) },
                                        modifier = mod
                                    )
                                }
                            }

                            Zakladka.STATYSTYKI -> {
                                EkranStatystyk(
                                    dokumenty = stan.dokumenty,
                                    sekundyWAplikacji = sekundyWAplikacji,
                                    modifier = mod
                                )
                            }

                            Zakladka.USTAWIENIA -> {
                                EkranUstawien(
                                    ustawienia = stan.ustawienia,
                                    onZmianaUstawien = { viewModel.zmienUstawienia(it) },
                                    onUsunWszystkieDane = { viewModel.usunWszystkieDane(czySystemowyCiemny) },
                                    modifier = mod
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.stat_laczny_rozmiar
import safedocs_wersja2.shared.generated.resources.stat_licznik_kategorii
import safedocs_wersja2.shared.generated.resources.stat_procent
import safedocs_wersja2.shared.generated.resources.stat_przypiete
import safedocs_wersja2.shared.generated.resources.stat_rozmiar_kb
import safedocs_wersja2.shared.generated.resources.stat_wg_kategorii
import safedocs_wersja2.shared.generated.resources.stat_wszystkie
import safedocs_wersja2.shared.generated.resources.stat_zabezpieczenie_sejfu
import safedocs_wersja2.shared.generated.resources.stat_zablokowane
import safedocs_wersja2.shared.generated.resources.tytul_statystyki

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkranStatystyk(
    dokumenty: List<Dokument> = przykladoweDokumenty,
    sekundyWAplikacji: Int = 0,
    modifier: Modifier = Modifier
) {
    ObserwatorCyklu(nazwa = "EkranStatystyk")
    val wszystkieDokumenty = dokumenty.size
    val zablokowane = dokumenty.count { it.status == DocumentStatus.ZABLOKOWANY }
    val przypiete = dokumenty.count { it.isPinned }
    val lacznyRozmiarKb = dokumenty.sumOf { it.sizeInBytes } / 1024
    val ulamekZablokowanych =
        if (wszystkieDokumenty > 0) zablokowane.toFloat() / wszystkieDokumenty else 0f
    val procentZablokowanych = (ulamekZablokowanych * 100).toInt()

    Scaffold(
        modifier = modifier,
        topBar = {
            NaglowekEkranu(tytul = stringResource(Res.string.tytul_statystyki))
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val czySzerokiEkran = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (czySzerokiEkran) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KartaStatystyki(
                            wartosc = wszystkieDokumenty.toString(),
                            opis = stringResource(Res.string.stat_wszystkie),
                            modifier = Modifier.weight(1f)
                        )
                        KartaStatystyki(
                            wartosc = przypiete.toString(),
                            opis = stringResource(Res.string.stat_przypiete),
                            modifier = Modifier.weight(1f)
                        )
                        KartaStatystyki(
                            wartosc = zablokowane.toString(),
                            opis = stringResource(Res.string.stat_zablokowane),
                            modifier = Modifier.weight(1f)
                        )
                        KartaStatystyki(
                            wartosc = stringResource(Res.string.stat_rozmiar_kb, lacznyRozmiarKb),
                            opis = stringResource(Res.string.stat_laczny_rozmiar),
                            modifier = Modifier.weight(1f)
                        )
                    }
                        KartaZabezpieczeniaSejfu(
                            procentZablokowanych = procentZablokowanych,
                            ulamekZablokowanych = ulamekZablokowanych,
                            modifier = Modifier.fillMaxWidth()
                        )
                        KartaDokumentowWgKategorii(
                            dokumenty = dokumenty,
                            wszystkieDokumenty = wszystkieDokumenty,
                            modifier = Modifier.fillMaxWidth()
                        )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KartaStatystyki(
                            wartosc = wszystkieDokumenty.toString(),
                            opis = stringResource(Res.string.stat_wszystkie),
                            modifier = Modifier.weight(1f)
                        )
                        KartaStatystyki(
                            wartosc = przypiete.toString(),
                            opis = stringResource(Res.string.stat_przypiete),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KartaStatystyki(
                            wartosc = zablokowane.toString(),
                            opis = stringResource(Res.string.stat_zablokowane),
                            modifier = Modifier.weight(1f)
                        )
                        KartaStatystyki(
                            wartosc = stringResource(Res.string.stat_rozmiar_kb, lacznyRozmiarKb),
                            opis = stringResource(Res.string.stat_laczny_rozmiar),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    )
                    {
                        KartaZabezpieczeniaSejfu(
                            procentZablokowanych = procentZablokowanych,
                            ulamekZablokowanych = ulamekZablokowanych,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        KartaDokumentowWgKategorii(
                            dokumenty = dokumenty,
                            wszystkieDokumenty = wszystkieDokumenty,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = "Czas w aplikacji: $sekundyWAplikacji s",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KartaZabezpieczeniaSejfu(
    procentZablokowanych: Int,
    ulamekZablokowanych: Float,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(Res.string.stat_zabezpieczenie_sejfu),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(Res.string.stat_procent, procentZablokowanych),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            LinearProgressIndicator(
                progress = { ulamekZablokowanych },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun KartaDokumentowWgKategorii(
    dokumenty: List<Dokument>,
    wszystkieDokumenty: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(Res.string.stat_wg_kategorii),
                style = MaterialTheme.typography.titleMedium
            )

            Kategorie.forEach { kat ->
                val ileWKategorii = dokumenty.count { it.category == kat.id }
                val ulamekKategorii =
                    if (wszystkieDokumenty > 0) ileWKategorii.toFloat() / wszystkieDokumenty else 0f

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kat.name, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = stringResource(
                                Res.string.stat_licznik_kategorii,
                                ileWKategorii,
                                wszystkieDokumenty
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    LinearProgressIndicator(
                        progress = { ulamekKategorii },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun EkranStatystykPodglad() {
    AppTheme {
        EkranStatystyk(dokumenty = przykladoweDokumenty)
    }
}

@Preview
@Composable
fun EkranStatystykCiemnyPodglad() {
    AppTheme(darkTheme = true) {
        EkranStatystyk(dokumenty = przykladoweDokumenty)
    }
}

@Preview(widthDp = 840, heightDp = 480)
@Composable
fun EkranStatystykSzerokiPodglad() {
    AppTheme {
        EkranStatystyk(dokumenty = przykladoweDokumenty)
    }
}
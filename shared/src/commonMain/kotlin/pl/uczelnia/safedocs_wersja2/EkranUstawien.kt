package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.jednostka_b
import safedocs_wersja2.shared.generated.resources.jednostka_gb
import safedocs_wersja2.shared.generated.resources.jednostka_kb
import safedocs_wersja2.shared.generated.resources.jednostka_mb
import safedocs_wersja2.shared.generated.resources.tytul_ustawienia
import safedocs_wersja2.shared.generated.resources.ustawienia_blokada_biometryczna
import safedocs_wersja2.shared.generated.resources.ustawienia_ciemny_motyw
import safedocs_wersja2.shared.generated.resources.ustawienia_jednostka_rozmiaru
import safedocs_wersja2.shared.generated.resources.ustawienia_widok_kompaktowy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkranUstawien(
    ustawienia: AppSettings = AppSettings(),
    onZmianaUstawien: (AppSettings) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            NaglowekEkranu(tytul = stringResource(Res.string.tytul_ustawienia))
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WierszZPrzelacznikiem(
                tytul = stringResource(Res.string.ustawienia_widok_kompaktowy),
                zaznaczony = ustawienia.compactView,
                onCheckedChange = { onZmianaUstawien(ustawienia.copy(compactView = it)) }
            )

            WierszZPrzelacznikiem(
                tytul = stringResource(Res.string.ustawienia_ciemny_motyw),
                zaznaczony = ustawienia.darkMode,
                onCheckedChange = { onZmianaUstawien(ustawienia.copy(darkMode = it)) }
            )

            WierszZPrzelacznikiem(
                tytul = stringResource(Res.string.ustawienia_blokada_biometryczna),
                zaznaczony = ustawienia.biometricLock,
                onCheckedChange = { onZmianaUstawien(ustawienia.copy(biometricLock = it)) }
            )

            Text(
                text = stringResource(Res.string.ustawienia_jednostka_rozmiaru),
                style = MaterialTheme.typography.titleMedium
            )
            val jednostki = listOf(
                "B" to stringResource(Res.string.jednostka_b),
                "KB" to stringResource(Res.string.jednostka_kb),
                "MB" to stringResource(Res.string.jednostka_mb),
                "GB" to stringResource(Res.string.jednostka_gb)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                jednostki.forEach { (kod, etykieta) ->
                    FilterChip(
                        selected = ustawienia.sizeUnit == kod,
                        onClick = { onZmianaUstawien(ustawienia.copy(sizeUnit = kod)) },
                        label = { Text(etykieta) }
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = "Sortowanie dokumentów",
                style = MaterialTheme.typography.titleMedium
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TrybSortowania.entries.forEach { tryb ->
                    FilterChip(
                        selected = ustawienia.sortowanie == tryb,
                        onClick = { onZmianaUstawien(ustawienia.copy(sortowanie = tryb)) },
                        label = { Text(tryb.etykieta) }
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun EkranUstawienPodglad() {
    AppTheme {
        EkranUstawien()
    }
}

@Preview
@Composable
fun EkranUstawienCiemnyPodglad() {
    AppTheme(darkTheme = true) {
        EkranUstawien()
    }
}
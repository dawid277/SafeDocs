package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.cd_powrot
import safedocs_wersja2.shared.generated.resources.pusty_stan_podtytul
import safedocs_wersja2.shared.generated.resources.pusty_stan_tytul
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun KartaDokumentu(
    dokument: Dokument,
    nazwaKategorii: String,
    widokKompaktowy: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(if (widokKompaktowy) 10.dp else 16.dp)
        ) {
            Text(
                text = dokument.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!widokKompaktowy) {
                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZnacznikKategorii(tekst = nazwaKategorii)

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = dokument.fileName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ZnacznikKategorii(
    tekst: String,
    modifier: Modifier = Modifier
) {
    val (kolorTla, kolorTekstu) = koloryKategorii(tekst)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = kolorTla
    ) {
        Text(
            text = tekst,
            style = MaterialTheme.typography.labelMedium,
            color = kolorTekstu,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun WierszZPrzelacznikiem(
    tytul: String,
    zaznaczony: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = tytul,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = zaznaczony,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun KartaStatystyki(
    wartosc: String,
    opis: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = wartosc,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = opis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WidokPustegoStanu(
    komunikat: String,
    podtytul: String = "",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📂",
            style = MaterialTheme.typography.displaySmall
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = komunikat,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (podtytul.isNotEmpty()) {
            Text(
                text = podtytul,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NaglowekEkranu(
    tytul: String,
    onPowrot: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier,
        expandedHeight = 48.dp,
        windowInsets = WindowInsets(0.dp),
        title = {
            Text(
                text = tytul,
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            if (onPowrot != null) {
                IconButton(onClick = onPowrot) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.cd_powrot)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Composable
fun koloryKategorii(nazwaKategorii: String): Pair<Color, Color> {
    return when (nazwaKategorii.lowercase()) {
        "tożsamość" -> Color(0xFFD6E4FF) to Color(0xFF001B3E)
        "finanse"   -> Color(0xFFFFE082) to Color(0xFF3E2700)
        "zdrowie"   -> Color(0xFFC8E6C9) to Color(0xFF0A3818)
        "praca"     -> Color(0xFFE1BEE7) to Color(0xFF38004B)
        "edukacja"  -> Color(0xFFFFCCBC) to Color(0xFF431100)
        else        -> Color(0xFFE0E0E0) to Color(0xFF1C1B1F)
    }
}

@Composable
fun Ladowanie(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun Blad(
    komunikat: String,
    onPonow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(komunikat, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onPonow) { Text("Spróbuj ponownie") }
    }
}

@Composable
fun SekcjaWeryfikacjiVat(
    stanVat: StanVat,
    onSprawdzNip: (nip: String, data: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nip by rememberSaveable { mutableStateOf("") }
    var data by rememberSaveable { mutableStateOf("2026-12-29") }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Weryfikacja podatnika VAT",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = nip,
                onValueChange = { tekst ->
                    nip = tekst.filter { it.isDigit() }.take(10)
                },
                label = { Text("NIP (10 cyfr)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = data,
                onValueChange = { data = it },
                label = { Text("Data (RRRR-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { onSprawdzNip(nip, data) },
                enabled = nip.length == 10 && !stanVat.ladowanie,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sprawdź w Białej Liście")
            }

            Spacer(Modifier.height(12.dp))

            when {
                stanVat.ladowanie -> Ladowanie()
                stanVat.blad != null -> Blad(
                    komunikat = stanVat.blad,
                    onPonow = { onSprawdzNip(nip, data) }
                )
                stanVat.podmiot != null -> {
                    val podmiot = stanVat.podmiot
                    Text(
                        text = podmiot.nazwa,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text("NIP: ${podmiot.nip}")
                    Text("Status VAT: ${podmiot.statusVat}")
                    Text("REGON: ${podmiot.regon}")
                    podmiot.krs?.let { Text("KRS: $it") }
                    Text("Adres: ${podmiot.adres}")
                }
            }
        }
    }
}

@Preview
@Composable
fun KartaDokumentuPodglad() {
    AppTheme {
        KartaDokumentu(
            dokument = przykladoweDokumenty.first(),
            nazwaKategorii = "Tożsamość"
        )
    }
}

@Preview
@Composable
fun ZnacznikKategoriiPodglad() {
    AppTheme {
        ZnacznikKategorii(tekst = "Tożsamość")
    }
}

@Preview
@Composable
fun WierszZPrzelacznikiemPodglad() {
    AppTheme {
        WierszZPrzelacznikiem(
            tytul = "Wyświetlaj skróty nazw kategorii",
            zaznaczony = true,
            onCheckedChange = {}
        )
    }
}

@Preview
@Composable
fun KartaStatystykiPodglad() {
    AppTheme {
        KartaStatystyki(
            wartosc = "123",
            opis = "Liczba dokumentów"
        )
    }
}

@Preview
@Composable
fun WidokPustegoStanuPodglad() {
    AppTheme {
        WidokPustegoStanu(
            komunikat = stringResource(Res.string.pusty_stan_tytul),
            podtytul = stringResource(Res.string.pusty_stan_podtytul)
        )
    }
}

@Preview
@Composable
fun SekcjaWeryfikacjiVatLadowaniePodglad() {
    AppTheme {
        SekcjaWeryfikacjiVat(
            stanVat = StanVat(ladowanie = true),
            onSprawdzNip = { _, _ -> }
        )
    }
}

@Preview
@Composable
fun SekcjaWeryfikacjiVatBladPodglad() {
    AppTheme {
        SekcjaWeryfikacjiVat(
            stanVat = StanVat(blad = "Brak połączenia z Internetem."),
            onSprawdzNip = { _, _ -> }
        )
    }
}

@Preview
@Composable
fun SekcjaWeryfikacjiVatWyswietlDanePodglad() {
    AppTheme {
        SekcjaWeryfikacjiVat(
            stanVat = StanVat(
                podmiot = PodmiotVat(
                    nazwa = "ORLEN SPÓŁKA AKCYJNA",
                    nip = "7740001454",
                    statusVat = "Czynny",
                    regon = "610188201",
                    krs = "0000028860",
                    adres = "UL. CHEMIKÓW 7, 09-411 PŁOCK",
                    rachunkiBankowe = emptyList(),
                    requestId = "przyklad-123"
                )
            ),
            onSprawdzNip = { _, _ -> }
        )
    }
}

@Preview
@Composable
fun SekcjaWeryfikacjiVatBrakDanychPodglad() {
    AppTheme {
        SekcjaWeryfikacjiVat(
            stanVat = StanVat(),
            onSprawdzNip = { _, _ -> }
        )
    }
}
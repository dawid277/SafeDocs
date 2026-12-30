package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.btn_usun_dokument
import safedocs_wersja2.shared.generated.resources.cd_podglad_zdjecia
import safedocs_wersja2.shared.generated.resources.kategoria_brak
import safedocs_wersja2.shared.generated.resources.stat_rozmiar_kb
import safedocs_wersja2.shared.generated.resources.status_odblokowany
import safedocs_wersja2.shared.generated.resources.status_zablokowany
import safedocs_wersja2.shared.generated.resources.status_zarchiwizowany
import safedocs_wersja2.shared.generated.resources.switch_przypiety_dokument
import safedocs_wersja2.shared.generated.resources.szczegoly_data_utworzenia
import safedocs_wersja2.shared.generated.resources.szczegoly_id
import safedocs_wersja2.shared.generated.resources.szczegoly_id_format
import safedocs_wersja2.shared.generated.resources.szczegoly_nazwa_pliku
import safedocs_wersja2.shared.generated.resources.szczegoly_rozmiar
import safedocs_wersja2.shared.generated.resources.szczegoly_typ_mime
import safedocs_wersja2.shared.generated.resources.tytul_szczegoly
import androidx.compose.material3.Button

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkranSzczegolow(
    dokument: Dokument = przykladoweDokumenty.first(),
    onPowrot: () -> Unit = {},
    onNipChange: (String) -> Unit = {},
    onDataChange: (String) -> Unit = {},
    pokazPowrot: Boolean = true,
    onUsunKlikniete: () -> Unit = {},
    onZmianaPrzypiecia: (Boolean) -> Unit = {},
    stanVat: StanVat = StanVat(),
    onSprawdzNip: (String, String) -> Unit = { _, _ -> },
    onEdytujKlikniete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ObserwatorCyklu(nazwa = "EkranSzczegolow")
    val nazwaKategorii = Kategorie.firstOrNull { it.id == dokument.category }?.name
        ?: stringResource(Res.string.kategoria_brak)
    val tekstStatusu = when (dokument.status) {
        DocumentStatus.ZABLOKOWANY -> stringResource(Res.string.status_zablokowany)
        DocumentStatus.ODBLOKOWANY -> stringResource(Res.string.status_odblokowany)
        DocumentStatus.ZARCHIWIZOWANY -> stringResource(Res.string.status_zarchiwizowany)
    }
    val rozmiarTekst = stringResource(Res.string.stat_rozmiar_kb, dokument.sizeInBytes / 1024)
    var pokazDialogUsuniecia by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            NaglowekEkranu(
                tytul = stringResource(Res.string.tytul_szczegoly),
                onPowrot = if (pokazPowrot) onPowrot else null
            )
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
            Text(text = dokument.title, style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZnacznikKategorii(tekst = nazwaKategorii)
                ZnacznikKategorii(tekst = tekstStatusu)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val podgladBitmapy = remember(dokument.imagePath) {
                        dokument.imagePath?.let { wczytajPodgladZdjecia(it) }
                    }
                    if (podgladBitmapy != null) {
                        Image(
                            bitmap = podgladBitmapy,
                            contentDescription = stringResource(Res.string.cd_podglad_zdjecia),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    }
                    WierszSzczegolow(
                        etykieta = stringResource(Res.string.szczegoly_id),
                        wartosc = stringResource(Res.string.szczegoly_id_format, dokument.id)
                    )
                    WierszSzczegolow(
                        etykieta = stringResource(Res.string.szczegoly_nazwa_pliku),
                        wartosc = dokument.fileName
                    )
                    WierszSzczegolow(
                        etykieta = stringResource(Res.string.szczegoly_typ_mime),
                        wartosc = dokument.mimeType
                    )
                    WierszSzczegolow(
                        etykieta = stringResource(Res.string.szczegoly_rozmiar),
                        wartosc = rozmiarTekst
                    )
                    WierszSzczegolow(
                        etykieta = stringResource(Res.string.szczegoly_data_utworzenia),
                        wartosc = dokument.createdAt.toString()
                    )
                }
            }
            WierszZPrzelacznikiem(
                tytul = stringResource(Res.string.switch_przypiety_dokument),
                zaznaczony = dokument.isPinned,
                onCheckedChange = { nowyStan -> onZmianaPrzypiecia(nowyStan) }
            )

            SekcjaWeryfikacjiVat(
                stanVat = stanVat,
                onNipChange = onNipChange,
                onDataChange = onDataChange,
                onSprawdzNip = onSprawdzNip
            )

            Button(
                onClick = onEdytujKlikniete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edytuj dokument")
            }

            OutlinedButton(
                onClick = { pokazDialogUsuniecia = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(Res.string.btn_usun_dokument),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (pokazDialogUsuniecia) {
        AlertDialog(
            onDismissRequest = { pokazDialogUsuniecia = false },
            title = { Text("Usunąć dokument?") },
            text = {
                Text("Operacja jest nieodwracalna. Dokument „${dokument.title}” zostanie trwale usunięty z aplikacji.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pokazDialogUsuniecia = false
                        onUsunKlikniete()
                    }
                ) {
                    Text("Usuń", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pokazDialogUsuniecia = false }) {
                    Text("Anuluj")
                }
            }
        )
    }
}

@Composable
private fun WierszSzczegolow(etykieta: String, wartosc: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                append("$etykieta: ")
            }
            append(wartosc)
        },
        style = MaterialTheme.typography.bodyLarge
    )
}

@Preview
@Composable
fun EkranSzczegolowPodglad() {
    AppTheme {
        EkranSzczegolow(dokument = przykladoweDokumenty.first())
    }
}

@Preview
@Composable
fun EkranSzczegolowCiemnyPodglad() {
    AppTheme(darkTheme = true) {
        EkranSzczegolow(dokument = przykladoweDokumenty.first())
    }
}

@Preview
@Composable
fun EkranSzczegolowPodglad1() {
    AppTheme {
        EkranSzczegolow()
    }
}
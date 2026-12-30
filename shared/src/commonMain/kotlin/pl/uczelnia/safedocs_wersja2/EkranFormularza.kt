package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.blad_nazwa_pliku
import safedocs_wersja2.shared.generated.resources.blad_tytul
import safedocs_wersja2.shared.generated.resources.btn_wybierz_plik
import safedocs_wersja2.shared.generated.resources.btn_zalaczono_plik
import safedocs_wersja2.shared.generated.resources.btn_zapisz
import safedocs_wersja2.shared.generated.resources.btn_zrob_zdjecie
import safedocs_wersja2.shared.generated.resources.cd_podglad_zdjecia
import safedocs_wersja2.shared.generated.resources.label_data_utworzenia
import safedocs_wersja2.shared.generated.resources.label_kategoria
import safedocs_wersja2.shared.generated.resources.label_nazwa_pliku
import safedocs_wersja2.shared.generated.resources.label_rozmiar_kb
import safedocs_wersja2.shared.generated.resources.label_typ_mime
import safedocs_wersja2.shared.generated.resources.label_tytul
import safedocs_wersja2.shared.generated.resources.status_odblokowany
import safedocs_wersja2.shared.generated.resources.status_zablokowany
import safedocs_wersja2.shared.generated.resources.status_zarchiwizowany
import safedocs_wersja2.shared.generated.resources.switch_przypnij_dokument
import safedocs_wersja2.shared.generated.resources.tytul_nowy_dokument
import androidx.compose.runtime.saveable.rememberSaveable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkranFormularza(
    onPowrot: () -> Unit = {},
    onZapisz: (Dokument) -> Unit = {},
    onNipChange: (String) -> Unit = {},
    onDataChange: (String) -> Unit = {},
    stanVat: StanVat = StanVat(),
    onSprawdzNip: (String, String) -> Unit = { _, _ -> },
    edytowanyDokument: Dokument? = null,
    modifier: Modifier = Modifier
) {
    val klucz = edytowanyDokument?.id
    var title by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.title.orEmpty())
    }
    var fileName by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.fileName.orEmpty())
    }
    var mimeType by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.mimeType ?: "application/pdf")
    }
    var sizeInKb by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.let { (it.sizeInBytes / 1024L).toString() }.orEmpty())
    }
    var createdAt by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.createdAt?.toString()?.substringBefore('T') ?: "2026-11-13")
    }
    var wybranaKategoria by rememberSaveable(klucz, stateSaver = DokumentCategorySaver) {
        mutableStateOf(Kategorie.firstOrNull { it.id == edytowanyDokument?.category } ?: Kategorie.first())
    }
    var listaRozwinieta by remember { mutableStateOf(false) }
    var wybranyStatus by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.status ?: DocumentStatus.ODBLOKOWANY)
    }
    var isPinned by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.isPinned ?: false)
    }
    var bladTitle by rememberSaveable(klucz) { mutableStateOf(false) }
    var bladFileName by rememberSaveable(klucz) { mutableStateOf(false) }
    var wybranyPlik by rememberSaveable(klucz) { mutableStateOf<String?>(null) }
    var sciezkaZdjecia by rememberSaveable(klucz) {
        mutableStateOf(edytowanyDokument?.imagePath)
    }
    val uruchomAparat = rememberLauncherAparatu { wynik ->
        wybranyPlik = wynik.nazwaPliku
        sciezkaZdjecia = wynik.sciezkaPliku
        if (fileName.isBlank()) fileName = wynik.nazwaPliku
        bladFileName = false
        mimeType = "image/jpeg"
        sizeInKb = ((wynik.rozmiarBajty / 1024L).coerceAtLeast(1L)).toString()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            NaglowekEkranu(
                tytul = if (edytowanyDokument != null) {
                    "Edytuj dokument"
                } else {
                    stringResource(Res.string.tytul_nowy_dokument)
                },
                onPowrot = onPowrot
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) bladTitle = false
                },
                label = { Text(stringResource(Res.string.label_tytul)) },
                isError = bladTitle,
                supportingText = {
                    if (bladTitle) Text(stringResource(Res.string.blad_tytul))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fileName,
                onValueChange = {
                    fileName = it
                    if (it.isNotBlank()) bladFileName = false
                },
                label = { Text(stringResource(Res.string.label_nazwa_pliku)) },
                isError = bladFileName,
                supportingText = {
                    if (bladFileName) Text(stringResource(Res.string.blad_nazwa_pliku))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = mimeType,
                onValueChange = { mimeType = it },
                label = { Text(stringResource(Res.string.label_typ_mime)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sizeInKb,
                onValueChange = { sizeInKb = it },
                label = { Text(stringResource(Res.string.label_rozmiar_kb)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = createdAt,
                onValueChange = { createdAt = it },
                label = { Text(stringResource(Res.string.label_data_utworzenia)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = listaRozwinieta,
                onExpandedChange = { listaRozwinieta = !listaRozwinieta }
            ) {
                OutlinedTextField(
                    value = wybranaKategoria.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(Res.string.label_kategoria)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = listaRozwinieta) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = listaRozwinieta,
                    onDismissRequest = { listaRozwinieta = false }
                ) {
                    Kategorie.forEach { kat ->
                        DropdownMenuItem(
                            text = { Text(kat.name) },
                            onClick = {
                                wybranaKategoria = kat
                                listaRozwinieta = false
                            }
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    wybranyPlik = "zalacznik_dokument.pdf"
                    if (fileName.isBlank()) fileName = "zalacznik_dokument.pdf"
                    bladFileName = false
                    mimeType = "application/pdf"
                    if (sizeInKb.isBlank()) sizeInKb = "1240"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (wybranyPlik == null) {
                        stringResource(Res.string.btn_wybierz_plik)
                    } else {
                        stringResource(Res.string.btn_zalaczono_plik, wybranyPlik!!)
                    }
                )
            }
            OutlinedButton(
                onClick = uruchomAparat,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.btn_zrob_zdjecie))
            }

            val podgladBitmapy = remember(sciezkaZdjecia) {
                sciezkaZdjecia?.let { wczytajPodgladZdjecia(it) }
            }
            if (podgladBitmapy != null) {
                Image(
                    bitmap = podgladBitmapy,
                    contentDescription = stringResource(Res.string.cd_podglad_zdjecia),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DocumentStatus.entries) { st ->
                    FilterChip(
                        selected = wybranyStatus == st,
                        onClick = { wybranyStatus = st },
                        label = {
                            Text(
                                when (st) {
                                    DocumentStatus.ZABLOKOWANY -> stringResource(Res.string.status_zablokowany)
                                    DocumentStatus.ODBLOKOWANY -> stringResource(Res.string.status_odblokowany)
                                    DocumentStatus.ZARCHIWIZOWANY -> stringResource(Res.string.status_zarchiwizowany)
                                }
                            )
                        }
                    )
                }
            }
            WierszZPrzelacznikiem(
                tytul = stringResource(Res.string.switch_przypnij_dokument),
                zaznaczony = isPinned,
                onCheckedChange = { isPinned = it }
            )

            SekcjaWeryfikacjiVat(
                stanVat = stanVat,
                onNipChange = onNipChange,
                onDataChange = onDataChange,
                onSprawdzNip = onSprawdzNip
            )

            Button(
                onClick = {
                    bladTitle = title.isBlank()
                    bladFileName = fileName.isBlank()

                    if (!bladTitle && !bladFileName) {
                        val rozmiarBajty = (sizeInKb.toLongOrNull() ?: 0L) * 1024L
                        val parsowanaData = runCatching {
                            LocalDateTime.parse("${createdAt.trim()}T12:00:00")
                        }.getOrDefault(edytowanyDokument?.createdAt ?: LocalDateTime(2026, 11, 13, 12, 0))

                        val dokumentDoZapisu = edytowanyDokument?.copy(
                            title = title.trim(),
                            fileName = fileName.trim(),
                            mimeType = mimeType.trim().ifBlank { "application/octet-stream" },
                            sizeInBytes = rozmiarBajty,
                            createdAt = parsowanaData,
                            category = wybranaKategoria.id,
                            status = wybranyStatus,
                            isPinned = isPinned,
                            imagePath = sciezkaZdjecia
                        ) ?: Dokument(
                            id = 0,
                            title = title.trim(),
                            fileName = fileName.trim(),
                            mimeType = mimeType.trim().ifBlank { "application/octet-stream" },
                            sizeInBytes = rozmiarBajty,
                            createdAt = parsowanaData,
                            category = wybranaKategoria.id,
                            status = wybranyStatus,
                            isPinned = isPinned,
                            imagePath = sciezkaZdjecia
                        )
                        onZapisz(dokumentDoZapisu)
                    }
                },
                enabled = title.isNotBlank() && fileName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(Res.string.btn_zapisz))
            }
        }
    }
}

@Preview
@Composable
fun EkranFormularzaPodglad() {
    AppTheme {
        EkranFormularza()
    }
}

@Preview
@Composable
fun EkranFormularzaCiemnyPodglad() {
    AppTheme(darkTheme = true) {
        EkranFormularza()
    }
}
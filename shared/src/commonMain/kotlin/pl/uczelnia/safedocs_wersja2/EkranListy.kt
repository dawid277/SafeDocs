package pl.uczelnia.safedocs_wersja2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import safedocs_wersja2.shared.generated.resources.Res
import safedocs_wersja2.shared.generated.resources.app_name
import safedocs_wersja2.shared.generated.resources.fab_dodaj
import safedocs_wersja2.shared.generated.resources.filtr_przypiete
import safedocs_wersja2.shared.generated.resources.filtr_wszystkie
import safedocs_wersja2.shared.generated.resources.kategoria_brak
import safedocs_wersja2.shared.generated.resources.pusty_stan_podtytul
import safedocs_wersja2.shared.generated.resources.pusty_stan_tytul
import safedocs_wersja2.shared.generated.resources.szukaj_hint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.SolidColor
import safedocs_wersja2.shared.generated.resources.cd_dodaj_dokument

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkranListy(
    dokumenty: List<Dokument> = przykladoweDokumenty,
    widokKompaktowy: Boolean = false,
    onDokumentKlikniety: (Dokument) -> Unit = {},
    onDodajKlikniete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ObserwatorCyklu(nazwa = "EkranListy")
    var filtry by rememberSaveable(stateSaver = StanFiltrowSaver) {
        mutableStateOf(StanFiltrow())
    }

    val przefiltrowaneDokumenty = dokumenty.filter { dok ->
        val pasujeTekst = filtry.tekstWyszukiwania.isBlank() ||
                dok.title.contains(filtry.tekstWyszukiwania, ignoreCase = true) ||
                dok.fileName.contains(filtry.tekstWyszukiwania, ignoreCase = true)

        val pasujeKategoria = filtry.wybranaKategoriaId == null ||
                dok.category == filtry.wybranaKategoriaId

        val pasujePrzypiecie = !filtry.tylkoPrzypiete || dok.isPinned

        pasujeTekst && pasujeKategoria && pasujePrzypiecie
    }

    Scaffold(
        modifier = modifier,
        topBar = { NaglowekEkranu(tytul = stringResource(Res.string.app_name)) },
        floatingActionButton = {
            SmallFloatingActionButton(onClick = onDodajKlikniete) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(Res.string.cd_dodaj_dokument)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .defaultMinSize(minHeight = 40.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(Res.string.szukaj_hint),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = filtry.tekstWyszukiwania,
                        onValueChange = { filtry = filtry.copy(tekstWyszukiwania = it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (filtry.tekstWyszukiwania.isEmpty()) {
                                    Text(
                                        text = stringResource(Res.string.szukaj_hint),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = filtry.wybranaKategoriaId == null,
                        onClick = { filtry = filtry.copy(wybranaKategoriaId = null) },
                        label = { Text(stringResource(Res.string.filtr_wszystkie)) },
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    )
                }

                items(Kategorie) { kat ->
                    FilterChip(
                        selected = filtry.wybranaKategoriaId == kat.id,
                        onClick = {
                            filtry = filtry.copy(wybranaKategoriaId = if (filtry.wybranaKategoriaId == kat.id) null else kat.id)
                        },
                        label = { Text(kat.name) },
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    )
                }

                item {
                    FilterChip(
                        selected = filtry.tylkoPrzypiete,
                        onClick = { filtry = filtry.copy(tylkoPrzypiete = !filtry.tylkoPrzypiete) },
                        label = { Text(stringResource(Res.string.filtr_przypiete)) },
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (przefiltrowaneDokumenty.isEmpty()) {
                WidokPustegoStanu(
                    komunikat = stringResource(Res.string.pusty_stan_tytul),
                    podtytul = stringResource(Res.string.pusty_stan_podtytul)
                )
            } else {
                val brakKategorii = stringResource(Res.string.kategoria_brak)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(przefiltrowaneDokumenty, key = { it.id }) { dok ->
                        val nazwaKat = Kategorie.firstOrNull { it.id == dok.category }?.name ?: brakKategorii
                        KartaDokumentu(
                            dokument = dok,
                            nazwaKategorii = nazwaKat,
                            widokKompaktowy = widokKompaktowy,
                            onClick = { onDokumentKlikniety(dok) }
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun EkranListyPodglad() {
    AppTheme {
        EkranListy(dokumenty = przykladoweDokumenty)
    }
}

@Preview
@Composable
fun EkranListyPodgladCiemny() {
    AppTheme (darkTheme = true){
        EkranListy(dokumenty = przykladoweDokumenty)
    }
}

@Preview
@Composable
fun EkranListyJasnyPodglad() {
    AppTheme(darkTheme = false) {
        EkranListy()
    }
}

@Preview
@Composable
fun EkranListyCiemnyPodglad() {
    AppTheme(darkTheme = true) {
        EkranListy(widokKompaktowy = true)
    }
}
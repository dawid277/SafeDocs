package pl.uczelnia.safedocs_wersja2

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
@Composable
fun ObserwatorCyklu(nazwa: String) {
    DisposableEffect(Unit) {
        println("CYKL [" + nazwa + "]: kompozycja dodana")
        onDispose { println("CYKL [" + nazwa + "]: kompozycja usunięta") }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        println("CYKL [" + nazwa + "]: ON_START")
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        println("CYKL [" + nazwa + "]: ON_RESUME")
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        println("CYKL [" + nazwa + "]: ON_PAUSE")
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        println("CYKL [" + nazwa + "]: ON_STOP")
    }
}

@Composable
fun rememberCzasWAplikacji(modifier: Modifier = Modifier): Int {
    var sekundy by rememberSaveable { mutableStateOf(0) }
    var widoczna by remember { mutableStateOf(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { widoczna = true }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { widoczna = false }
    LaunchedEffect(widoczna) {
        while (widoczna) {
            delay(1000)
            sekundy++
        }
    }
    return sekundy
}

@Composable
fun AutomatycznaBlokadaSejfu(
    czyWlaczone: Boolean,
    onZablokujSejf: () -> Unit
) {
    val aktualneWlaczone by rememberUpdatedState(czyWlaczone)
    val aktualnaAkcja by rememberUpdatedState(onZablokujSejf)

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (aktualneWlaczone) {
            aktualnaAkcja()
        }
    }
}
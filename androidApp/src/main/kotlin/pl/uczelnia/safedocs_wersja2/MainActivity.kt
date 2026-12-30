package pl.uczelnia.safedocs_wersja2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        Log.d(
            "CYKL",
            "MainActivity: onCreate, stan zapisany: " + (savedInstanceState != null)
        )

        val zaleznosci = zaleznosciAndroid(applicationContext)
        setContent {
            App(baza = zaleznosci.baza)
        }
    }
    override fun onStart() {
        super.onStart()
        Log.d("CYKL", "MainActivity: onStart")
    }
    override fun onResume() {
        super.onResume()
        Log.d("CYKL", "MainActivity: onResume")
    }
    override fun onPause() {
        Log.d("CYKL", "MainActivity: onPause")
        super.onPause()
    }
    override fun onStop() {
        Log.d("CYKL", "MainActivity: onStop")
        super.onStop()
    }
    override fun onRestart() {
        super.onRestart()
        Log.d("CYKL", "MainActivity: onRestart")
    }
    override fun onDestroy() {
        Log.d(
            "CYKL",
            "MainActivity: onDestroy, zmiana konfiguracji: " +
                    isChangingConfigurations
        )
        super.onDestroy()
    }
}

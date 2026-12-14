
package cl.duocuc.cimuc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cl.duocuc.cimuc.navigation.AppNavigation
import cl.duocuc.cimuc.ui.theme.CimTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val application = application as CimApplication

        setContent {
            var isDarkTheme by rememberSaveable {
                mutableStateOf(false)
            }

            CimTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    cimRepository = application.cimRepository,
                    contactoRepository = application.contactoRepository,
                    accountRepository = application.accountRepository,
                    userSessionStore = application.userSession,
                    externalPublicationsRepository = application.externalPublicationsRepository,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        isDarkTheme = !isDarkTheme
                    }
                )
            }
        }
    }
}

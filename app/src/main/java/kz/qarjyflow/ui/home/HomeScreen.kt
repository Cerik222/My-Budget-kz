package kz.qarjyflow.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.padding
import kz.qarjyflow.R
import kz.qarjyflow.ui.components.PlaceholderScreen

/**
 * Басты экран: баланс және операциялар тізімі.
 * ИЕСІ: Бақытбек. Қазір бос, тек «+» батырмасы жұмыс істейді.
 */
@Composable
fun HomeRoute(onAddClick: () -> Unit) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_transaction))
            }
        }
    ) { padding ->
        PlaceholderScreen(
            title = "Баланс және операциялар",
            owner = "Бақытбек",
            modifier = Modifier.padding(padding)
        )
    }
}

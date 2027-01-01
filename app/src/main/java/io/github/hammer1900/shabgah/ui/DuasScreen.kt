package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Duas index (owner 2027-01-01): Home's former Witr row now opens this
 * list; each row opens its dua detail screen. Labels only here - the
 * Arabic lives on the detail screens.
 */
@Composable
fun DuasScreen(
    onHome: () -> Unit,
    onTahajjud: () -> Unit,
    onWitrQunoot: () -> Unit,
    onLaylatulQadr: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(backLabel = "Home", onBack = onHome)
            ScreenTitle("Duas")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp, bottom = 32.dp),
            ) {
                RowAction(label = "Tahajjud Dua", onClick = onTahajjud) {
                    PageIcon(tint = it)
                }
                Spacer(Modifier.height(8.dp))
                RowAction(label = "Witr Qunoot", onClick = onWitrQunoot) {
                    PageIcon(tint = it)
                }
                Spacer(Modifier.height(8.dp))
                RowAction(label = "Laylatul Qadr Dua", onClick = onLaylatulQadr) {
                    PageIcon(tint = it)
                }
            }
        }
    }
}

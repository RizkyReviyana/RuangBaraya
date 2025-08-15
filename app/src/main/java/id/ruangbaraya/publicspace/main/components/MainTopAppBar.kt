// id/ruangbaraya/publicspace/main/components/MainTopAppBar.kt

package id.ruangbaraya.publicspace.main.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar() {
    val customGreen = Color(0xFF10B981)

    // PERUBAHAN: Bungkus dengan Column untuk menambahkan Divider di bawahnya
    Column {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = buildAnnotatedString {
                            append("Ruang ")
                            withStyle(style = SpanStyle(color = customGreen, fontWeight = FontWeight.Bold)) {
                                append("Baraya")
                            }
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Temukan ruang publik terbaik di Kota Bandung",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            },
            modifier = Modifier.padding(start = 2.dp, top = 8.dp, bottom = 8.dp)
        )
        // PERUBAHAN: Menambahkan garis pemisah (Divider) di bawah TopAppBar
        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 1.dp)
    }
}
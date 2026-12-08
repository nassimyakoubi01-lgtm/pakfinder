package pakfinder

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Palette {
    val Dark = Color(0xFF1C1C1E)
    val Blue = Color(0xFF1E88E5)
    val BlueSoft = Color(0xFFDDEBFB)
    val BlueText = Color(0xFF1E5FA8)
    val GreenSoft = Color(0xFFDDF2E3)
    val GreenText = Color(0xFF1E7A3A)
    val Background = Color(0xFFF4F4F6)
    val Chip = Color(0xFFEFEFF2)
    val Muted = Color(0xFF6B6B70)
    val Red = Color(0xFFD32F2F)
}

@Composable
fun PakTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = lightColors(
            primary = Palette.Blue,
            primaryVariant = Palette.Blue,
            secondary = Palette.Dark,
            background = Palette.Background,
            surface = Color.White
        ),
        content = content
    )
}

@Composable
fun ScreenHeader(title: String, onClose: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Surface(elevation = 2.dp, color = Color.White) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            actions()
            if (onClose != null) {
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Fermer") }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 14.sp, color = Palette.Muted, fontWeight = FontWeight.Medium)
}

@Composable
fun SelectChip(
    label: String,
    selected: Boolean,
    selectedColor: Color = Palette.BlueSoft,
    selectedTextColor: Color = Palette.BlueText,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = if (selected) selectedColor else Palette.Chip,
        border = if (selected) BorderStroke(1.dp, selectedTextColor) else null,
        modifier = Modifier.clip(shape).clickable(onClick = onClick)
    ) {
        Text(
            label,
            fontSize = 14.sp,
            color = if (selected) selectedTextColor else Color.Black,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

/** Ligne de pastilles sélectionnables, générique (types, catégories, distances...). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipRow(
    options: List<T>,
    label: (T) -> String,
    isSelected: (T) -> Boolean,
    onClick: (T) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val free = option == SpotType.FREE
            SelectChip(
                label = label(option),
                selected = isSelected(option),
                selectedColor = if (free) Palette.GreenSoft else Palette.BlueSoft,
                selectedTextColor = if (free) Palette.GreenText else Palette.BlueText,
                onClick = { onClick(option) }
            )
        }
    }
}

@Composable
fun DarkButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(backgroundColor = Palette.Dark, contentColor = Color.White),
        modifier = modifier.height(52.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}
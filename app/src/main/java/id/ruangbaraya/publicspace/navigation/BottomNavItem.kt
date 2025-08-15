// id/ruangbaraya/publicspace/navigation/BottomNavItem.kt

package id.ruangbaraya.publicspace.navigation

import androidx.compose.ui.graphics.vector.ImageVector

// PERBAIKAN: Pastikan data class ini memiliki 4 parameter
data class BottomNavItem(
    val screen: Screen,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
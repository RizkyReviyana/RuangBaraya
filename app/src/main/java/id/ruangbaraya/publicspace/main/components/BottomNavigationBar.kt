package id.ruangbaraya.publicspace.main.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import id.ruangbaraya.publicspace.navigation.BottomNavItem
import id.ruangbaraya.publicspace.navigation.Screen

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem(Screen.Jelajahi, "Jelajahi", Icons.Filled.Search, Icons.Outlined.Search),
        BottomNavItem(Screen.Peta, "Peta", Icons.Filled.Map, Icons.Outlined.Map),
        BottomNavItem(Screen.Acara, "Acara", Icons.Filled.DateRange, Icons.Outlined.DateRange),
        BottomNavItem(Screen.Profil, "Profil", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
    )
    val customGreen = Color(0xFF10B981)

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            val isSelected = currentRoute == item.screen.route
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title,
                        // PERUBAHAN: Menambah ukuran ikon menjadi 28.dp
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text(item.title) },
                selected = isSelected,
                // PERUBAHAN: Diubah menjadi true agar label selalu tampil
                alwaysShowLabel = true,
                onClick = {
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = customGreen,
                    selectedTextColor = customGreen,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = customGreen.copy(alpha = 0.1f)
                )
            )
        }
    }
}
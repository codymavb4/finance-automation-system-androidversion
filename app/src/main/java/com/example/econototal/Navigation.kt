package com.example.econototal

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.econototal.ui.SharedViewModel
import com.example.econototal.ui.assistant.AssistantScreen
import com.example.econototal.ui.dashboard.DashboardScreen
import com.example.econototal.ui.history.HistoryScreen
import com.example.econototal.ui.portfolio.PortfolioScreen
import com.example.econototal.ui.settings.SettingsScreen

@Composable
fun MainNavigation(
    viewModel: SharedViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf<NavKey>(Dashboard) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0F172A), // Slate 900
                contentColor = Color.LightGray
            ) {
                NavigationBarItem(
                    selected = currentTab == Dashboard,
                    onClick = { currentTab = Dashboard },
                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Resumen") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFF312E81), // Deep Indigo
                        unselectedIconColor = Color.LightGray.copy(alpha = 0.6f),
                        unselectedTextColor = Color.LightGray.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == Assistant,
                    onClick = { currentTab = Assistant },
                    icon = { Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Asistente IA") },
                    label = { Text("Asistente") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFF312E81),
                        unselectedIconColor = Color.LightGray.copy(alpha = 0.6f),
                        unselectedTextColor = Color.LightGray.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == Portfolio,
                    onClick = { currentTab = Portfolio },
                    icon = { Icon(imageVector = Icons.Default.ShowChart, contentDescription = "Patrimonio") },
                    label = { Text("Patrimonio") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFF312E81),
                        unselectedIconColor = Color.LightGray.copy(alpha = 0.6f),
                        unselectedTextColor = Color.LightGray.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == History,
                    onClick = { currentTab = History },
                    icon = { Icon(imageVector = Icons.Default.List, contentDescription = "Historial") },
                    label = { Text("Historial") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFF312E81),
                        unselectedIconColor = Color.LightGray.copy(alpha = 0.6f),
                        unselectedTextColor = Color.LightGray.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == Settings,
                    onClick = { currentTab = Settings },
                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Ajustes") },
                    label = { Text("Ajustes") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFF312E81),
                        unselectedIconColor = Color.LightGray.copy(alpha = 0.6f),
                        unselectedTextColor = Color.LightGray.copy(alpha = 0.6f)
                    )
                )
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            Dashboard -> DashboardScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
            Assistant -> AssistantScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
            Portfolio -> PortfolioScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
            History -> HistoryScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
            Settings -> SettingsScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
        }
    }
}

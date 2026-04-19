package com.pritam.pocketflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pritam.pocketflow.data.PocketFlowDatabase
import com.pritam.pocketflow.ui.*
import com.pritam.pocketflow.ui.theme.PocketFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val db = PocketFlowDatabase.getDatabase(this)
        val transactionDao = db.transactionDao()
        
        // Factories (simplified for the port)
        val homeViewModel = HomeViewModel(transactionDao)
        val historyViewModel = HistoryViewModel(transactionDao)

        setContent {
            PocketFlowTheme {
                val navController = rememberNavController()
                val items = listOf(
                    NavigationItem("Home", "home", Icons.Filled.Home),
                    NavigationItem("History", "history", Icons.Filled.List),
                    NavigationItem("Dashboard", "dashboard", Icons.Filled.DateRange)
                )

                Scaffold(
                    bottomBar = {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentRoute = navBackStackEntry?.destination?.route
                            
                            items.forEach { item ->
                                NavigationBarItem(
                                    icon = { Icon(item.icon, contentDescription = item.title) },
                                    label = { Text(item.title) },
                                    selected = currentRoute == item.route,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") { HomeScreen(homeViewModel) }
                        composable("history") { HistoryScreen(historyViewModel) }
                        composable("dashboard") { DashboardScreen(historyViewModel) }
                    }
                }
            }
        }
    }
}

data class NavigationItem(val title: String, val route: String, val icon: ImageVector)

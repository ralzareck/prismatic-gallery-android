package fr.ralzareck.prismaticgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.ralzareck.prismaticgallery.ui.catalog.CatalogScreen
import fr.ralzareck.prismaticgallery.ui.paint.PaintsScreen
import fr.ralzareck.prismaticgallery.ui.theme.ThePrismaticGalleryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThePrismaticGalleryTheme() {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val route = backStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = route == "catalog",
                                onClick = { navController.navigate("catalog") },
                                icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                                label = { Text("Catalog") }
                            )
                            NavigationBarItem(
                                selected = route == "catalog/paints",
                                onClick = { navController.navigate("catalog/paints") },
                                icon = { Icon(Icons.Default.FormatPaint, contentDescription = null) },
                                label = { Text("My Paints") }
                            )
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "catalog",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("catalog") { CatalogScreen() }
                        composable("catalog/paints") { PaintsScreen() }
                    }
                }
            }
        }
    }
}

package com.example.campushub.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.House
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomItems = listOf(
    BottomItem(Screen.Home,"Home", Icons.Default.Home),
    BottomItem(Screen.Feed,"Feed", Icons.Default.DynamicFeed),
    BottomItem(Screen.Notifications,"Alerts", Icons.Default.Notifications),
    BottomItem(Screen.Profile,"Profile", Icons.Default.Person),
)

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onNavigate:(String)-> Unit
){
    NavigationBar() {
        bottomItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute==item.screen.route,
                onClick = {
                    onNavigate(item.screen.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                }
            )
        }
    }
}
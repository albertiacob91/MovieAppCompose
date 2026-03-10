package com.example.movieappcompose2.ui.components.bars

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.movieappcompose2.ui.navigation.Routes
import androidx.compose.ui.res.stringResource
import com.example.movieappcompose2.R

@Composable
fun MainBottomBar(
    currentRoute: String?,
    onHomeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onReleasesClick: () -> Unit
) {
    Surface(tonalElevation = 8.dp, shadowElevation = 12.dp, color = Color(0xFF1A1A1A)) {
        NavigationBar(containerColor = Color.Transparent, contentColor = Color.White) {

            NavigationBarItem(
                selected = currentRoute == Routes.HOME,
                onClick = onHomeClick,
                icon = {
                    Icon(
                        Icons.Filled.Home,
                        contentDescription = stringResource(R.string.cd_home),
                        tint = if (currentRoute == Routes.HOME) Color.Black else Color.White
                    )
                },
                label = {
                    Text(
                        stringResource(R.string.nav_home),
                        color = if (currentRoute == Routes.HOME) Color.Cyan else Color.White
                    )
                }
            )

            // 🆕 Estrenos (sustituye a Recientes)
            NavigationBarItem(
                selected = currentRoute == Routes.RELEASES,
                onClick = onReleasesClick,
                icon = {
                    Icon(
                        Icons.Filled.CalendarMonth,
                        contentDescription = stringResource(R.string.cd_releases),
                        tint = if (currentRoute == Routes.RELEASES) Color.Black else Color.White
                    )
                },
                label = {
                    Text(
                        stringResource(R.string.nav_releases),
                        color = if (currentRoute == Routes.RELEASES) Color.Cyan else Color.White)
                }
            )

            NavigationBarItem(
                selected = currentRoute == Routes.FAVORITES,
                onClick = onFavoritesClick,
                icon = {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = stringResource(R.string.cd_favorites),
                        tint = if (currentRoute == Routes.FAVORITES) Color.Black else Color.White
                    )
                },
                label = {
                    Text(
                        stringResource(R.string.nav_favorites),
                        color = if (currentRoute == Routes.FAVORITES) Color.Cyan else Color.White
                         )
                }
            )
        }
    }
}

// ui/components/bars/MainTopBar.kt
package com.example.movieappcompose2.ui.components.bars

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.movieappcompose2.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar(
    isDetails: Boolean,
    title: String,
    isFav: Boolean,
    showSearchIcon: Boolean,
    showClearHistoryAction: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSearchIconClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,

    // 🆕: mostrar botón de Recientes en la toolbar (por ejemplo en HOME)
    showRecentsIcon: Boolean = false,
    onRecentsClick: () -> Unit = {}
) {
    val barColor = Color(0xFF121212)

    Surface(
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        color = Color.Transparent
    ) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 1
                )
            }
            ,
            navigationIcon = {
                if (isDetails) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                }
            },
            actions = {
                when {
                    isDetails -> {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFav) Color(0xFFFF5A5F) else Color.White
                            )
                        }
                    }
                    // 🆕 ahora podemos mostrar AMBOS iconos: Recientes y Buscar
                    else -> {
                        if (showRecentsIcon) {
                            IconButton(onClick = onRecentsClick) {
                                Icon(Icons.Filled.History, contentDescription = stringResource(R.string.title_recents), tint = Color.White)
                            }
                        }
                        if (showSearchIcon) {
                            IconButton(onClick = onSearchIconClick) {
                                Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search), tint = Color.White)
                            }
                        }
                        if (showClearHistoryAction) {
                            IconButton(onClick = onClearHistoryClick) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.dialog_clear_history_title), tint = Color.White)
                            }
                        }
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = barColor,
                scrolledContainerColor = barColor,
                titleContentColor = Color.White,
                actionIconContentColor = Color.White,
                navigationIconContentColor = Color.White
            ),
            scrollBehavior = scrollBehavior
        )
    }
}
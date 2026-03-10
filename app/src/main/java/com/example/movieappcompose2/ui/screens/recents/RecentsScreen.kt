package com.example.movieappcompose2.ui.screens.recents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.movieappcompose2.ui.search.SearchesViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
import androidx.compose.ui.res.stringResource
import com.example.movieappcompose2.R

@Composable
fun RecentsScreen(
    searchesVm: SearchesViewModel,
    onSearchSelected: (String) -> Unit,
    onScrollableChanged: (Boolean) -> Unit = {}
) {
    val recentSearches by searchesVm.recent().collectAsStateWithLifecycle(initialValue = emptyList())
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.canScrollForward || listState.canScrollBackward }
            .distinctUntilChanged()
            .collect { canScroll -> onScrollableChanged(canScroll) }
    }

    LaunchedEffect(recentSearches.size) {
        if (recentSearches.isEmpty()) onScrollableChanged(false)
    }

    if (recentSearches.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.History, contentDescription = stringResource(R.string.recents_empty_title), modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.recents_empty_title))
                Text(
                    stringResource(R.string.recents_empty_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState
        ) {
            items(recentSearches, key = { it.text }) { item ->
                ListItem(
                    leadingContent = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_recent_search)) },
                    headlineContent = {
                        Text(item.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    supportingContent = { Text(timeAgoStr(item.lastUsedTs)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSearchSelected(item.text) }
                        .padding(horizontal = 8.dp)
                )
                HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            }
        }
    }
}

@Composable
private fun timeAgoStr(ts: Long): String {
    val now = System.currentTimeMillis()
    val diff = abs(now - ts)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour
    val week = 7 * day

    return when {
        diff < minute -> stringResource(R.string.timeago_just_now)
        diff < hour -> {
            val m = (diff / minute).toInt()
            pluralStringResourceCompat(R.plurals.timeago_minutes, m, m)
        }
        diff < day -> {
            val h = (diff / hour).toInt()
            pluralStringResourceCompat(R.plurals.timeago_hours, h, h)
        }
        diff < week -> {
            val d = (diff / day).toInt()
            if (d == 1) stringResource(R.string.timeago_yesterday)
            else pluralStringResourceCompat(R.plurals.timeago_days, d, d)
        }
        else -> {
            val w = (diff / week).toInt()
            pluralStringResourceCompat(R.plurals.timeago_weeks, w, w)
        }
    }
}


@Composable
private fun pluralStringResourceCompat(id: Int, quantity: Int, vararg formatArgs: Any): String {
    // Helper para evitar tener que pasar LocalContext a mano
    return androidx.compose.ui.platform.LocalContext.current.resources.getQuantityString(id, quantity, *formatArgs)
    }
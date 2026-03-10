// ui/search/SearchesViewModel.kt
package com.example.movieappcompose2.ui.search


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieappcompose2.domain.model.SearchQuery
import com.example.movieappcompose2.domain.usecase.UseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchesViewModel @Inject constructor(
    private val use: UseCases
) : ViewModel() {

    fun save(text: String) {
        viewModelScope.launch { use.saveSearch(text) }
    }

    fun recent(limit: Int = 20): Flow<List<SearchQuery>> = use.recentSearches(limit)

    fun clearAll() {
        viewModelScope.launch { use.clearSearchHistory() }
    }
}

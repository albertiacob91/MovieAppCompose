package com.example.movieappcompose2.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.domain.repository.Direction
import com.example.movieappcompose2.domain.usecase.UseCases
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.crashlytics.setCustomKeys
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val use: UseCases
) : ViewModel() {

    data class UiState(
        val loading: Boolean = false,
        val error: String? = null,
        val items: List<Movie> = emptyList(),
        val loadingMoreDown: Boolean = false,
        val loadingMoreUp: Boolean = false,
        val endReachedBottom: Boolean = false,
        val endReachedTop: Boolean = true
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    private var collectJob: Job? = null
    private var currentQuery: String? = null
    private var totalPages: Int? = null
    private var isAppendingDown = false
    private var isAppendingUp = false

    private var firstPageInWindow = 1
    private var lastPageInWindow = 3
    private var nextPageDown = 4
    private val windowSizePages = 3
    private val trimPerMove = 20

    private val qOrNull: String?
        get() = currentQuery?.takeIf { it.isNotBlank() }

    fun forceCrash() {
        Firebase.crashlytics.log("forceCrash triggered desde HomeViewModel")
        throw RuntimeException("🔥 Crash de prueba enviado a Crashlytics")
    }

    /** Inicia la observación según query: refresca 60 y colecta el flujo local actualizando UiState */
    fun observe(query: String) {
        if (currentQuery != null && query == currentQuery) return

        currentQuery = query
        totalPages = null
        firstPageInWindow = 1
        lastPageInWindow = 3
        nextPageDown = 4
        _state.value = UiState(loading = true)
        collectJob?.cancel()

        Firebase.crashlytics.log("HomeViewModel.observe(query='$query')")

        collectJob = viewModelScope.launch {
            try {
                val qOrNull = query.takeIf { it.isNotBlank() }
                use.refreshFeed(qOrNull, 60)
            } catch (t: Throwable) {
                Firebase.crashlytics.setCustomKeys {
                    key("vm.event", "refreshFeed")
                    key("vm.query", qOrNull ?: "popular")
                    key("vm.n", 60)
                }
                Firebase.crashlytics.recordException(t)
            }

            val flow = use.feedFlow(query.takeIf { it.isNotBlank() })
            flow.collect { list ->
                val endBottom = totalPages?.let { lastPageInWindow >= it } ?: false
                val endTop = firstPageInWindow <= 1
                _state.value = _state.value.copy(
                    loading = false,
                    items = list,
                    error = null,
                    endReachedBottom = endBottom,
                    endReachedTop = endTop,
                    loadingMoreDown = isAppendingDown,
                    loadingMoreUp = isAppendingUp
                )
            }
        }
    }

    fun load(direction: Direction) {
        val stateVal = _state.value
        if (stateVal.items.isEmpty()) return

        // No sigas si ya marcaste fin
        val reachedEnd = when (direction) {
            Direction.DOWN -> stateVal.endReachedBottom
            Direction.UP   -> stateVal.endReachedTop || firstPageInWindow - 1 < 1
        }
        if (reachedEnd) return

        val pageToFetch = when (direction) {
            Direction.DOWN -> nextPageDown
            Direction.UP   -> firstPageInWindow - 1
        }

        // Si ya conocemos totalPages, evita llamadas DOWN más allá del final
        if (direction == Direction.DOWN && totalPages != null && pageToFetch > totalPages!!) {
            _state.update { it.copy(endReachedBottom = true) }
            return
        }

        if ((direction == Direction.DOWN && isAppendingDown) ||
            (direction == Direction.UP   && isAppendingUp)
        ) return

        when (direction) {
            Direction.DOWN -> { isAppendingDown = true; _state.update { it.copy(loadingMoreDown = true) } }
            Direction.UP   -> { isAppendingUp   = true; _state.update { it.copy(loadingMoreUp   = true) } }
        }

        Firebase.crashlytics.log(
            "HomeViewModel.load(dir=$direction, page=$pageToFetch, query='${qOrNull ?: "popular"}')"
        )

        viewModelScope.launch {
            try {
                val total = use.loadPage(qOrNull, direction, pageToFetch)

                if (direction == Direction.DOWN) {
                    // Actualiza totalPages en cuanto lo conozcas
                    totalPages = total

                    // Si ya estamos en la última página (o la hemos alcanzado con esta petición),
                    // no recortes ni avances la ventana.
                    val isLastOrPast = total != null && pageToFetch >= total

                    if (!isLastOrPast) {
                        // Solo recorta cuando de verdad queda “más” por debajo
                        use.trimFeed(qOrNull, Direction.UP, trimPerMove)
                        firstPageInWindow += 1
                        lastPageInWindow  += 1
                        nextPageDown       = pageToFetch + 1
                    } else {
                        _state.update { it.copy(endReachedBottom = true) }
                    }
                } else {
                    // UP: evita recortar si te quedarías por debajo de la página 1
                    if (firstPageInWindow - 1 >= 1) {
                        use.trimFeed(qOrNull, Direction.DOWN, trimPerMove)
                        firstPageInWindow -= 1
                        lastPageInWindow  -= 1
                    } else {
                        _state.update { it.copy(endReachedTop = true) }
                    }
                }
            } catch (e: Exception) {
                Firebase.crashlytics.setCustomKeys {
                    key("vm.event", "load")
                    key("vm.query", qOrNull ?: "popular")
                    key("vm.direction", direction.name)
                    key("vm.pageToFetch", pageToFetch)
                    key("vm.firstPageInWindow", firstPageInWindow)
                    key("vm.lastPageInWindow", lastPageInWindow)
                    key("vm.nextPageDown", nextPageDown)
                    key("vm.itemsSize", _state.value.items.size)
                    key("vm.trimPerMove", trimPerMove)
                }
                Firebase.crashlytics.recordException(e)
                _state.update {
                    it.copy(error = e.localizedMessage ?: "No se pudo cargar contenido.")
                }
            } finally {
                when (direction) {
                    Direction.DOWN -> { isAppendingDown = false; _state.update { it.copy(loadingMoreDown = false) } }
                    Direction.UP   -> { isAppendingUp   = false; _state.update { it.copy(loadingMoreUp   = false) } }
                }
            }
        }
    }

    fun runtimeFlow(movieId: Long) = use.runtime(movieId)
}

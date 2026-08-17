package com.code4galaxy.kotlinflowsdemo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FlowDemoViewModel : ViewModel() {

    /*
     * COLD FLOW — THEATRE
     *
     * theatreShow() creates a new Flow for every viewer.
     * Every collector starts from Scene 1.
     */
    private fun theatreShow() = flow {
        for (scene in 1..10) {
            emit(scene)
            delay(1_000)
        }
    }

    /*
     * Original Netflix producer.
     *
     * This Flow is converted into a hot StateFlow below.
     */
    private val netflixSource = flow {
        var position = 1

        while (true) {
            emit(position)
            delay(1_000)

            position = if (position == 10) {
                1
            } else {
                position + 1
            }
        }
    }

    /*
     * HOT FLOW — NETFLIX
     *
     * stateIn converts the original cold Flow into one shared StateFlow.
     * SharingStarted.Eagerly keeps the broadcast running.
     */
    val netflixBroadcast: StateFlow<Int> = netflixSource.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = 1
    )

    private val _uiState = MutableStateFlow(FlowDemoUiState())
    val uiState: StateFlow<FlowDemoUiState> = _uiState.asStateFlow()

    private val collectionJobs = mutableMapOf<String, Job>()

    fun toggleTheatreViewer(viewer: String) {
        val jobKey = "theatre_$viewer"

        if (collectionJobs[jobKey]?.isActive == true) {
            collectionJobs.remove(jobKey)?.cancel()

            updateTheatreViewer(viewer) {
                it.copy(isWatching = false)
                    .addMessage("Viewer left the theatre")
            }

            return
        }

        updateTheatreViewer(viewer) {
            it.copy(
                isWatching = true,
                currentItem = null
            ).addMessage("New theatre show started")
        }

        collectionJobs[jobKey] = viewModelScope.launch {
            theatreShow().collect { scene ->

                updateTheatreViewer(viewer) {
                    it.copy(currentItem = scene)
                        .addMessage("Scene $scene received")
                }
            }

            updateTheatreViewer(viewer) {
                it.copy(isWatching = false)
                    .addMessage("Theatre show completed")
            }
        }
    }

    fun toggleNetflixViewer(viewer: String) {
        val jobKey = "netflix_$viewer"

        if (collectionJobs[jobKey]?.isActive == true) {
            collectionJobs.remove(jobKey)?.cancel()

            updateNetflixViewer(viewer) {
                it.copy(isWatching = false)
                    .addMessage("Viewer stopped watching")
            }

            return
        }

        updateNetflixViewer(viewer) {
            it.copy(isWatching = true)
                .addMessage("Joined the live broadcast")
        }

        collectionJobs[jobKey] = viewModelScope.launch {
            netflixBroadcast.collect { position ->

                updateNetflixViewer(viewer) {
                    it.copy(currentItem = position)
                        .addMessage("Live position $position received")
                }
            }
        }
    }

    fun resetViewers() {
        collectionJobs.values.forEach { job ->
            job.cancel()
        }

        collectionJobs.clear()
        _uiState.value = FlowDemoUiState()
    }

    private fun updateTheatreViewer(
        viewer: String,
        update: (ViewerState) -> ViewerState
    ) {
        _uiState.update { currentState ->

            if (viewer == "A") {
                currentState.copy(
                    theatreViewerA = update(currentState.theatreViewerA)
                )
            } else {
                currentState.copy(
                    theatreViewerB = update(currentState.theatreViewerB)
                )
            }
        }
    }

    private fun updateNetflixViewer(
        viewer: String,
        update: (ViewerState) -> ViewerState
    ) {
        _uiState.update { currentState ->

            if (viewer == "A") {
                currentState.copy(
                    netflixViewerA = update(currentState.netflixViewerA)
                )
            } else {
                currentState.copy(
                    netflixViewerB = update(currentState.netflixViewerB)
                )
            }
        }
    }

    private fun ViewerState.addMessage(message: String): ViewerState {
        return copy(
            messages = (listOf(message) + messages).take(3)
        )
    }
}
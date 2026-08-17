package com.code4galaxy.kotlinflowsdemo


data class ViewerState(
    val isWatching: Boolean = false,
    val currentItem: Int? = null,
    val messages: List<String> = emptyList()
)

data class FlowDemoUiState(
    val theatreViewerA: ViewerState = ViewerState(),
    val theatreViewerB: ViewerState = ViewerState(),
    val netflixViewerA: ViewerState = ViewerState(),
    val netflixViewerB: ViewerState = ViewerState()
)
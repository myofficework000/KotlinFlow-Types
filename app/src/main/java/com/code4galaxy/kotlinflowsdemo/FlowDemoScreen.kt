package com.code4galaxy.kotlinflowsdemo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val ScreenBackground = Color(0xFF09090B)
private val CardBackground = Color(0xFF18181B)
private val ViewerBackground = Color(0xFF27272A)

private val NetflixRed = Color(0xFFE50914)
private val TheatreGold = Color(0xFFF5B942)

@Composable
fun FlowDemoScreen(
    viewModel: FlowDemoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FlowDemoContent(
        uiState = uiState,
        onTheatreClick = viewModel::toggleTheatreViewer,
        onNetflixClick = viewModel::toggleNetflixViewer,
        onResetClick = viewModel::resetViewers
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlowDemoContent(
    uiState: FlowDemoUiState,
    onTheatreClick: (String) -> Unit,
    onNetflixClick: (String) -> Unit,
    onResetClick: () -> Unit
) {
    Scaffold(
        containerColor = ScreenBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kotlin Flow Lab",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Cold Flow vs Hot Flow",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onResetClick) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBackground
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Start Viewer A, wait 3 seconds, and then start Viewer B.",
                    color = Color.LightGray,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            item {
                FlowConceptCard(
                    title = "THEATRE — COLD FLOW",
                    description = "Every viewer receives a completely new show.",
                    valueLabel = "SCENE",
                    accentColor = TheatreGold,
                    viewerA = uiState.theatreViewerA,
                    viewerB = uiState.theatreViewerB,
                    onViewerClick = onTheatreClick
                )
            }

            item {
                FlowConceptCard(
                    title = "NETFLIX LIVE — HOT STATEFLOW",
                    description = "Both viewers share the same running broadcast.",
                    valueLabel = "POSITION",
                    accentColor = NetflixRed,
                    viewerA = uiState.netflixViewerA,
                    viewerB = uiState.netflixViewerB,
                    onViewerClick = onNetflixClick
                )
            }

            item {
                ExplanationCard()
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FlowConceptCard(
    title: String,
    description: String,
    valueLabel: String,
    accentColor: Color,
    viewerA: ViewerState,
    viewerB: ViewerState,
    onViewerClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                color = accentColor,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Text(
                text = description,
                color = Color.Gray,
                fontSize = 13.sp
            )

            ViewerCard(
                viewerName = "Viewer A",
                viewerState = viewerA,
                valueLabel = valueLabel,
                accentColor = accentColor,
                onClick = { onViewerClick("A") }
            )

            ViewerCard(
                viewerName = "Viewer B",
                viewerState = viewerB,
                valueLabel = valueLabel,
                accentColor = accentColor,
                onClick = { onViewerClick("B") }
            )
        }
    }
}

@Composable
private fun ViewerCard(
    viewerName: String,
    viewerState: ViewerState,
    valueLabel: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ViewerBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = if (viewerState.isWatching) {
                                Color(0xFF22C55E)
                            } else {
                                Color.Gray
                            },
                            shape = CircleShape
                        )
                )

                Text(
                    text = viewerName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewerState.isWatching) {
                            Color.DarkGray
                        } else {
                            accentColor
                        }
                    )
                ) {
                    Text(
                        text = if (viewerState.isWatching) {
                            "LEAVE"
                        } else {
                            "JOIN"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = valueLabel,
                color = Color.Gray,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )

            Text(
                text = viewerState.currentItem?.toString() ?: "—",
                color = accentColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black
            )

            viewerState.messages.forEach { message ->
                Text(
                    text = "› $message",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun ExplanationCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ViewerBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "What should you observe?",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "• Theatre Viewer B always begins from Scene 1.",
                color = Color.LightGray
            )

            Text(
                text = "• Netflix Viewer B immediately receives the current position.",
                color = Color.LightGray
            )

            Text(
                text = "• Leaving Netflix stops the collector, but the broadcast continues.",
                color = Color.LightGray
            )
        }
    }
}
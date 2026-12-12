package com.example.chronomate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.chronomate.model.ChronoData
import com.example.chronomate.model.Screen
import com.example.chronomate.ui.components.ConnectButton
import com.example.chronomate.ui.components.MenuButton

/** Main page: connect to the chrono and open the other pages. */
@Composable
fun HomeScreen(
    data: ChronoData,
    screens: List<Screen>,
    onConnect: () -> Unit,
    onOpen: (Screen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ConnectButton(state = data.connectionState, error = data.connectionError, onClick = onConnect)
        screens.forEach { screen ->
            MenuButton(
                icon = screen.icon,
                label = stringResource(screen.titleResId),
                iconColor = MaterialTheme.colorScheme.primary,
                textColor = MaterialTheme.colorScheme.onSurface,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                onClick = { onOpen(screen) }
            )
        }
    }
}

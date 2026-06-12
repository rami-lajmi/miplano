package com.miplano.ui.screens.addtask

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.miplano.data.model.Priority
import com.miplano.ui.theme.*
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    initialDate: String?,
    onBack: () -> Unit,
    viewModel: AddTaskViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(initialDate) {
        viewModel.initWithDate(initialDate)
    }

    LaunchedEffect(uiState.savedSuccessfully) {
        if (uiState.savedSuccessfully) onBack()
    }

    Scaffold(
        containerColor = LavenderBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Nouvelle tâche",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LavenderBg,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            // ─── Title ───────────────────────────────────────────
            Text(
                text = "Titre",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                placeholder = { Text("Ex : Réunion d'équipe") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = DividerColor,
                    focusedBorderColor = Indigo,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedContainerColor = SurfaceWhite,
                ),
            )

            Spacer(Modifier.height(16.dp))

            // ─── Description ─────────────────────────────────────
            Text(
                text = "Description (optionnel)",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDescription(it) },
                placeholder = { Text("Ajouter des détails...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp),
                shape = RoundedCornerShape(14.dp),
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = DividerColor,
                    focusedBorderColor = Indigo,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedContainerColor = SurfaceWhite,
                ),
            )

            Spacer(Modifier.height(16.dp))

            // ─── Date Chip ───────────────────────────────────────
            Text(
                text = "Date",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = Indigo,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = uiState.date.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ─── Time Toggle ─────────────────────────────────────
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = Violet,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Ajouter un horaire",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                        )
                    }
                    Switch(
                        checked = uiState.hasTime,
                        onCheckedChange = { viewModel.toggleHasTime() },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Indigo,
                        ),
                    )
                }
            }

            if (uiState.hasTime) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Début", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${uiState.startHour.toString().padStart(2, '0')}:${uiState.startMinute.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Indigo,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text("→", style = MaterialTheme.typography.titleLarge, color = TextTertiary)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Fin", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${uiState.endHour.toString().padStart(2, '0')}:${uiState.endMinute.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Violet,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ─── Priority ────────────────────────────────────────
            Text(
                text = "Priorité",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Priority.entries.forEach { priority ->
                    val isSelected = uiState.priority == priority
                    val color = when (priority) {
                        Priority.LOW -> Green
                        Priority.MEDIUM -> Amber
                        Priority.HIGH -> Rose
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.updatePriority(priority) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) color.copy(alpha = 0.15f) else SurfaceWhite,
                        border = if (isSelected) null else null,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = priority.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) color else TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // ─── Save Button ─────────────────────────────────────
            Button(
                onClick = { viewModel.save() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState.title.isNotBlank() && !uiState.isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Indigo,
                    contentColor = SurfaceWhite,
                ),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SurfaceWhite,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Enregistrer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

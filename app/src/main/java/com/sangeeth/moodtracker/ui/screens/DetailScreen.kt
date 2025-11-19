package com.sangeeth.moodtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sangeeth.moodtracker.data.MoodConstants
import com.sangeeth.moodtracker.viewmodel.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    moodId: Long,
    viewModel: MoodViewModel,
    onBackClick: () -> Unit
) {
    val selectedMood by viewModel.selectedMoodEntry.collectAsState()
    var note by remember { mutableStateOf("") }
    var selectedMoodType by remember { mutableStateOf("") }
    var showMoodSelector by remember { mutableStateOf(false) }

    LaunchedEffect(moodId) {
        viewModel.loadMoodEntry(moodId)
    }

    LaunchedEffect(selectedMood) {
        selectedMood?.let {
            note = it.note
            selectedMoodType = it.mood
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mood Details",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        selectedMood?.let { mood ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mood Display
                val emoji = MoodConstants.getMoodEmoji(selectedMoodType)
                val color = MoodConstants.getMoodColor(selectedMoodType)

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.displayLarge
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = selectedMoodType,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = mood.timestamp,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Edit Mood Button
                OutlinedButton(
                    onClick = { showMoodSelector = !showMoodSelector },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Change Mood")
                }

                if (showMoodSelector) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MoodConstants.availableMoods.forEach { moodOption ->
                            val optionEmoji = MoodConstants.getMoodEmoji(moodOption)
                            val optionColor = MoodConstants.getMoodColor(moodOption)

                            Card(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clickable {
                                        selectedMoodType = moodOption
                                        showMoodSelector = false
                                    },
                                shape = CircleShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedMoodType == moodOption) {
                                        optionColor.copy(alpha = 0.4f)
                                    } else {
                                        optionColor.copy(alpha = 0.2f)
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = if (selectedMoodType == moodOption) 8.dp else 2.dp
                                )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = optionEmoji,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Journal Note Section
                Text(
                    text = "Journal Note",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    placeholder = {
                        Text("What's on your mind? Write your thoughts here...")
                    },
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Save Button
                Button(
                    onClick = {
                        viewModel.updateMoodEntry(moodId, selectedMoodType, note)
                        onBackClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Save Changes",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
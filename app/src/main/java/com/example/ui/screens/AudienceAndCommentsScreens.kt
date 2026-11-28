package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArrivalSpeed
import com.example.data.model.AudienceTone
import com.example.data.model.CommentFrequency
import com.example.ui.components.AudienceCurveGraph
import com.example.ui.theme.*
import com.example.ui.viewmodel.LiveStreamViewModel
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudienceControlsScreen(
    liveViewModel: LiveStreamViewModel,
    onNavigateBack: () -> Unit
) {
    val config by liveViewModel.config.collectAsState()
    var targetViewers by remember { mutableStateOf(config.targetViewerCount) }
    var arrivalSpeed by remember { mutableStateOf(config.arrivalSpeed) }
    var tone by remember { mutableStateOf(config.audienceTone) }
    var commentFreq by remember { mutableStateOf(config.commentFrequency) }

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Audience Architecture", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Button(
                    onClick = {
                        liveViewModel.updateConfig(
                            config.copy(
                                targetViewerCount = targetViewers,
                                arrivalSpeed = arrivalSpeed,
                                audienceTone = tone,
                                commentFrequency = commentFreq
                            )
                        )
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuraPrimary)
                ) {
                    Text("Save Audience Profile", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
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
                    text = "Live Growth Projection",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                AudienceCurveGraph(currentCount = (targetViewers * 0.4f).toInt(), targetCount = targetViewers)
            }

            item {
                Text("Target Viewer Base", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Simulated capacity: $targetViewers viewers", color = AuraTextMuted, fontSize = 12.sp)
                Slider(
                    value = targetViewers.toFloat(),
                    onValueChange = { targetViewers = it.toInt() },
                    valueRange = 50f..100000f,
                    colors = SliderDefaults.colors(thumbColor = AuraSecondary, activeTrackColor = AuraPrimary)
                )
            }

            item {
                Text("Arrival Velocity", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArrivalSpeed.values().forEach { s ->
                        Box(modifier = Modifier.weight(1f)) {
                            PillOption(
                                text = s.displayName,
                                selected = arrivalSpeed == s,
                                onClick = { arrivalSpeed = s },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Text("Dominant Persona Mood", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(AudienceTone.values()) { t ->
                        PillOption(
                            text = t.displayName,
                            selected = tone == t,
                            onClick = { tone = t }
                        )
                    }
                }
            }

            item {
                Text("Chat Activity Rate", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CommentFrequency.values().forEach { f ->
                        Box(modifier = Modifier.weight(1f)) {
                            PillOption(
                                text = f.displayName,
                                selected = commentFreq == f,
                                onClick = { commentFreq = f },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomCommentsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val categories by viewModel.customCategories.collectAsState()
    val allComments by viewModel.allCustomComments.collectAsState()

    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(categories) {
        if (selectedCategoryId == null && categories.isNotEmpty()) {
            selectedCategoryId = categories.first().id
        }
    }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    var showAddCommentDialog by remember { mutableStateOf(false) }
    var newCommentText by remember { mutableStateOf("") }
    var newCommentAuthor by remember { mutableStateOf("") }

    Scaffold(
        containerColor = AuraDarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraDarkBackground),
                title = { Text("Custom Comments", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { showAddCategoryDialog = true }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Category", tint = AuraSecondary)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedCategoryId != null) {
                FloatingActionButton(
                    onClick = { showAddCommentDialog = true },
                    containerColor = AuraPrimary,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Comment")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Comment Categories",
                color = AuraTextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            // Category Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSel = cat.id == selectedCategoryId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) AuraPrimary else AuraCardBackground)
                            .border(1.dp, if (isSel) AuraPrimary else AuraCardBorder, RoundedCornerShape(12.dp))
                            .clickable { selectedCategoryId = cat.id }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat.name,
                            color = if (isSel) Color.White else AuraTextSecondary,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val currentCategoryComments = allComments.filter { it.categoryId == selectedCategoryId }

            Text(
                text = "Preset Comments (${currentCategoryComments.size})",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Trigger these comments anytime during your simulated live broadcast",
                color = AuraTextMuted,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (currentCategoryComments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AuraCardBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comments in this category yet.\nTap + below to add custom comments!",
                        color = AuraTextMuted,
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentCategoryComments) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AuraCardBackground)
                                .border(1.dp, AuraCardBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.text, color = Color.White, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Sent by: @${item.authorName}", color = AuraTextMuted, fontSize = 11.sp)
                            }
                            IconButton(onClick = { viewModel.deleteCustomComment(item) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("New Comment Category") },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Category Name") },
                    placeholder = { Text("e.g. Inside Jokes, QA, Hype") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            viewModel.createCategory(newCategoryName.trim(), "Chat", "#7C4DFF")
                            newCategoryName = ""
                        }
                        showAddCategoryDialog = false
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddCommentDialog && selectedCategoryId != null) {
        AlertDialog(
            onDismissRequest = { showAddCommentDialog = false },
            title = { Text("Add Custom Comment") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        label = { Text("Comment Text") },
                        placeholder = { Text("e.g. Are you studying or working?") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newCommentAuthor,
                        onValueChange = { newCommentAuthor = it },
                        label = { Text("Author Username") },
                        placeholder = { Text("e.g. sammy_fan99") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            viewModel.addCustomComment(
                                categoryId = selectedCategoryId!!,
                                text = newCommentText.trim(),
                                author = newCommentAuthor.ifBlank { "viewer_fan" }.removePrefix("@")
                            )
                            newCommentText = ""
                            newCommentAuthor = ""
                        }
                        showAddCommentDialog = false
                    }
                ) { Text("Add Comment") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCommentDialog = false }) { Text("Cancel") }
            }
        )
    }
}

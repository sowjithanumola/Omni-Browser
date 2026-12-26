package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiResponseState
import com.example.data.ResearchNoteEntity
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.TabItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantPanel(
    focusedTab: TabItem?,
    aiState: AiResponseState,
    researchNotes: List<ResearchNoteEntity>,
    onRunTask: (taskLabel: String, instruction: String, useSelectionOnly: Boolean) -> Unit,
    onSaveNote: (category: String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onClearOutput: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val edge = LocalEdgeColors.current
    var question by remember { mutableStateOf("") }
    var targetLanguage by remember { mutableStateOf("Spanish") }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(320.dp)
            .testTag("ai_assistant_panel"),
        color = edge.toolbar
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = edge.accent, modifier = Modifier.size(18.dp))
                    Text("Assistant", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_ai_panel_button")) {
                    Icon(Icons.Outlined.Close, "Close assistant", tint = edge.textSecondary, modifier = Modifier.size(18.dp))
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "context") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Current page", style = MaterialTheme.typography.labelSmall, color = edge.textTertiary)
                        Text(
                            text = focusedTab?.title?.ifBlank { "New tab" } ?: "New tab",
                            style = MaterialTheme.typography.titleSmall,
                            color = edge.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                item(key = "actions") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onRunTask("Page summary", "Summarize the main points of this webpage concisely.", false) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, edge.divider),
                            modifier = Modifier.testTag("ai_summarize_button")
                        ) { Text("Summarize", style = MaterialTheme.typography.bodySmall) }

                        OutlinedButton(
                            onClick = { onRunTask("Explanation", "Explain the selected text or main topic in clear terms.", true) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, edge.divider),
                            modifier = Modifier.testTag("ai_explain_button")
                        ) { Text("Explain", style = MaterialTheme.typography.bodySmall) }

                        OutlinedButton(
                            onClick = { onRunTask("Research notes", "Organize key facts and questions from this page into a structured outline.", false) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, edge.divider),
                            modifier = Modifier.testTag("ai_research_button")
                        ) { Text("Organize", style = MaterialTheme.typography.bodySmall) }

                        OutlinedButton(
                            onClick = { onRunTask("Translation ($targetLanguage)", "Translate the selected text or main summary into $targetLanguage.", true) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, edge.divider),
                            modifier = Modifier.testTag("ai_translate_button")
                        ) { Text("Translate", style = MaterialTheme.typography.bodySmall) }
                    }
                }

                item(key = "lang") {
                    OutlinedTextField(
                        value = targetLanguage,
                        onValueChange = { targetLanguage = it },
                        singleLine = true,
                        label = { Text("Translate to") },
                        shape = RoundedCornerShape(8.dp),
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item(key = "response") {
                    when (aiState) {
                        AiResponseState.Idle -> {
                            Text(
                                text = "Select a quick action or ask a question about the active page. Core browsing works independently without using the assistant.",
                                style = MaterialTheme.typography.bodySmall,
                                color = edge.textTertiary
                            )
                        }
                        AiResponseState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = edge.accent)
                                Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
                            }
                        }
                        is AiResponseState.Streaming -> {
                            AiResultBlock(
                                label = aiState.taskLabel,
                                body = aiState.text,
                                isStreaming = true,
                                onSaveNote = { onSaveNote(aiState.taskLabel) },
                                onClear = onClearOutput
                            )
                        }
                        is AiResponseState.Success -> {
                            AiResultBlock(
                                label = aiState.taskLabel,
                                body = aiState.text,
                                isStreaming = false,
                                onSaveNote = { onSaveNote(aiState.taskLabel) },
                                onClear = onClearOutput
                            )
                        }
                        is AiResponseState.Error -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Outlined.ErrorOutline, null, tint = edge.dangerRed, modifier = Modifier.size(16.dp))
                                    Text("Unable to complete request", style = MaterialTheme.typography.titleSmall, color = edge.dangerRed)
                                }
                                Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
                                OutlinedButton(onClick = onClearOutput, shape = RoundedCornerShape(8.dp)) { Text("Dismiss") }
                            }
                        }
                    }
                }

                if (researchNotes.isNotEmpty()) {
                    item(key = "notes_hdr") {
                        HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Saved notes", style = MaterialTheme.typography.labelLarge, color = edge.textSecondary)
                    }
                    items(researchNotes, key = { "n_${it.id}" }) { note ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = edge.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, "Delete note", tint = edge.textTertiary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(note.content, style = MaterialTheme.typography.bodySmall, color = edge.textSecondary, maxLines = 4, overflow = TextOverflow.Ellipsis)
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider.copy(alpha = 0.5f), modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = { Text("Ask about this page", style = MaterialTheme.typography.bodySmall) },
                    maxLines = 3,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("ai_question_input")
                )
                Button(
                    onClick = {
                        val trimmed = question.trim()
                        if (trimmed.isNotEmpty()) {
                            onRunTask("Page Q&A", trimmed, false)
                            question = ""
                        }
                    },
                    enabled = question.isNotBlank(),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, "Send", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AiResultBlock(
    label: String,
    body: String,
    isStreaming: Boolean,
    onSaveNote: () -> Unit,
    onClear: () -> Unit
) {
    val edge = LocalEdgeColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isStreaming) "$label (generating...)" else label,
                style = MaterialTheme.typography.labelLarge,
                color = edge.accent
            )
            IconButton(onClick = onClear) {
                Icon(Icons.Outlined.Close, "Clear", tint = edge.textTertiary, modifier = Modifier.size(15.dp))
            }
        }
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = edge.textPrimary)
        if (!isStreaming) {
            OutlinedButton(
                onClick = onSaveNote,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, edge.divider),
                modifier = Modifier.testTag("ai_save_note_button")
            ) {
                Icon(Icons.Outlined.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save note")
            }
        }
    }
}

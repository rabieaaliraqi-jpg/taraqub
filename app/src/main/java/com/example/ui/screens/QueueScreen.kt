package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.QueueItem
import com.example.data.model.QueueItemStatus
import com.example.domain.BulkQueueParser
import com.example.ui.components.TaraqqubTactileButton
import com.example.ui.components.formatQueueCounter
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.CamelGold
import com.example.ui.theme.CamelGoldDeep
import com.example.ui.theme.CamelGoldSoft
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.OchreWarning
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmEmeraldSoft
import com.example.ui.theme.ReadexProFont
import com.example.ui.theme.SandBorder
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SurfaceIvory
import com.example.ui.theme.SurfaceSand
import com.example.ui.theme.UmberSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(
    queueItems: List<QueueItem>,
    activeIndex: Int,
    privacyMaskEnabled: Boolean,
    onTogglePrivacyMask: (Boolean) -> Unit,
    onAddAnswer: (promptLabel: String, rawAnswers: String) -> Unit,
    onAddBulkAnswers: (rawText: String, replaceExisting: Boolean) -> Unit,
    onUpdateAnswer: (item: QueueItem, promptLabel: String, rawAnswers: String) -> Unit,
    onMoveItem: (item: QueueItem, moveUp: Boolean) -> Unit,
    onDeleteItem: (item: QueueItem) -> Unit,
    onActivateItem: (index: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditor by remember { mutableStateOf(false) }
    var showBulkSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<QueueItem?>(null) }
    val locallyRevealedIds = remember { mutableStateListOf<String>() }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = AlabasterCanvas,
        floatingActionButton = {
            if (queueItems.size < 40) {
                FloatingActionButton(
                    onClick = { editingItem = null; showEditor = true },
                    containerColor = PalmEmerald,
                    contentColor = OnEmerald,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(bottom = 78.dp)
                        .testTag("add_queue_item_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "إضافة إجابة للطابور")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "طابور الإجابات",
                            style = MaterialTheme.typography.displaySmall,
                            color = EspressoInk
                        )
                        Surface(shape = CircleShape, color = CamelGoldSoft) {
                            Text(
                                text = formatQueueCounter(queueItems.size, 40),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.titleMedium,
                                color = CamelGoldDeep,
                                fontFamily = ReadexProFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val animatedProgress by animateFloatAsState(
                        targetValue = (queueItems.size / 40f).coerceIn(0f, 1f),
                        animationSpec = tween(320),
                        label = "queue_progress"
                    )
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = PalmEmerald,
                        trackColor = SurfaceSand
                    )

                    TaraqqubTactileButton(
                        text = "إدخال 40 كلمة دفعة واحدة",
                        onClick = { showBulkSheet = true },
                        leadingIcon = Icons.Filled.PlaylistAdd,
                        containerColor = PalmEmerald,
                        contentColor = OnEmerald,
                        height = 50.dp,
                        modifier = Modifier.testTag("open_bulk_import_button")
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceIvory,
                    border = BorderStroke(1.dp, if (privacyMaskEnabled) CamelGold.copy(alpha = 0.6f) else OchreWarning.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(if (privacyMaskEnabled) CamelGoldSoft else PalmEmeraldSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (privacyMaskEnabled) Icons.Filled.Lock else Icons.Filled.Visibility,
                                    contentDescription = null,
                                    tint = if (privacyMaskEnabled) CamelGoldDeep else OchreWarning,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text("درع خصوصية البث", style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                                Text(
                                    text = if (privacyMaskEnabled) "الإجابات مخفية داخل الطابور أيضاً" else "تنبيه: الإجابات ظاهرة الآن",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (privacyMaskEnabled) UmberSecondary else OchreWarning
                                )
                            }
                        }
                        Switch(
                            checked = privacyMaskEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) locallyRevealedIds.clear()
                                onTogglePrivacyMask(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnEmerald,
                                checkedTrackColor = PalmEmerald
                            ),
                            modifier = Modifier.testTag("queue_privacy_switch")
                        )
                    }
                }
            }

            if (queueItems.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceIvory,
                        border = BorderStroke(1.dp, SandBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(CamelGoldSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = CamelGoldDeep, modifier = Modifier.size(28.dp))
                            }
                            Text("الطابور فارغ", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TaraqqubTactileButton(
                                    text = "إدخال جماعي",
                                    onClick = { showBulkSheet = true },
                                    leadingIcon = Icons.Filled.PlaylistAdd,
                                    containerColor = PalmEmerald,
                                    contentColor = OnEmerald,
                                    height = 48.dp,
                                    fillMaxWidth = false,
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    modifier = Modifier.testTag("empty_bulk_add_button")
                                )
                                TaraqqubTactileButton(
                                    text = "سؤال واحد",
                                    onClick = { editingItem = null; showEditor = true },
                                    leadingIcon = Icons.Filled.Add,
                                    containerColor = CamelGoldSoft,
                                    contentColor = CamelGoldDeep,
                                    borderColor = CamelGold.copy(alpha = 0.6f),
                                    height = 48.dp,
                                    fillMaxWidth = false,
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    modifier = Modifier.testTag("empty_add_answer_button")
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(queueItems, key = { _, item -> item.id }) { idx, item ->
                    val isCurrent = idx == activeIndex
                    val isRevealedHere = !privacyMaskEnabled || locallyRevealedIds.contains(item.id)
                    val badgeColor = when (item.parsedStatus) {
                        QueueItemStatus.ACTIVE -> PalmEmerald
                        QueueItemStatus.REVEALED -> CamelGoldDeep
                        QueueItemStatus.COMPLETED -> PalmEmerald
                        QueueItemStatus.WAITING -> SandstoneMuted
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .clickable { onActivateItem(idx) }
                            .testTag("queue_item_card_$idx"),
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceIvory,
                        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) CamelGold else SandBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(if (isCurrent) CamelGoldSoft else SurfaceSand, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrent) CamelGoldDeep else badgeColor,
                                        fontFamily = ReadexProFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.promptLabel.ifBlank { "السؤال ${idx + 1}" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EspressoInk
                                    )
                                    Text(
                                        text = if (isRevealedHere) item.answers.joinToString("  •  ")
                                        else "● ● ● ● (${item.answers.size} صيغ مخفية)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isRevealedHere) PalmEmerald else SandstoneMuted
                                    )
                                }

                                if (isCurrent) {
                                    Surface(shape = CircleShape, color = PalmEmeraldSoft) {
                                        Text(
                                            text = "النشطة",
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PalmEmerald
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row {
                                    IconButton(onClick = {
                                        if (locallyRevealedIds.contains(item.id)) locallyRevealedIds.remove(item.id)
                                        else locallyRevealedIds.add(item.id)
                                    }) {
                                        Icon(
                                            imageVector = if (isRevealedHere) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "إظهار أو إخفاء الإجابة",
                                            tint = if (isRevealedHere) OchreWarning else UmberSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { editingItem = item; showEditor = true }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = UmberSecondary, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onMoveItem(item, true) }, enabled = idx > 0) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "تحريك للأعلى", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onMoveItem(item, false) }, enabled = idx < queueItems.lastIndex) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = "تحريك للأسفل", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onDeleteItem(item) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = LiveCrimson, modifier = Modifier.size(20.dp))
                                    }
                                }

                                TextButton(onClick = { onActivateItem(idx) }) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PalmEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("تشغيل", style = MaterialTheme.typography.labelLarge, color = PalmEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        QueueItemEditorDialog(
            initialItem = editingItem,
            defaultLabel = "السؤال ${queueItems.size + 1}",
            maskByDefault = privacyMaskEnabled,
            onDismiss = { showEditor = false },
            onSave = { label, answersText ->
                val target = editingItem
                if (target == null) onAddAnswer(label, answersText)
                else onUpdateAnswer(target, label, answersText)
                showEditor = false
            }
        )
    }

    if (showBulkSheet) {
        BulkQueueImportSheet(
            existingCount = queueItems.size,
            onDismiss = { showBulkSheet = false },
            onImport = { rawText, replaceExisting ->
                onAddBulkAnswers(rawText, replaceExisting)
                showBulkSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkQueueImportSheet(
    existingCount: Int,
    onDismiss: () -> Unit,
    onImport: (rawText: String, replaceExisting: Boolean) -> Unit
) {
    var bulkInput by remember { mutableStateOf("") }
    var replaceExisting by remember { mutableStateOf(existingCount >= 40) }
    val parsed = remember(bulkInput) { BulkQueueParser.parseBulkEntries(bulkInput, maxItems = 40) }
    val availableSlots = if (replaceExisting) 40 else (40 - existingCount).coerceAtLeast(0)
    val effectiveCount = parsed.size.coerceAtMost(availableSlots)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceIvory,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "إدخال جماعي (40 كلمة)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = EspressoInk
                )
                Surface(shape = CircleShape, color = CamelGoldSoft) {
                    Text(
                        text = formatQueueCounter(effectiveCount, availableSlots),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = CamelGoldDeep,
                        fontFamily = ReadexProFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = bulkInput,
                onValueChange = { bulkInput = it },
                label = { Text("الصق الكلمات (سطر جديد أو فاصلة ، بين كل سؤال)") },
                placeholder = { Text("بغداد\nالبصرة\nأربيل\nالموصل\nالنجف") },
                minLines = 5,
                maxLines = 9,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bulk_answers_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PalmEmerald,
                    unfocusedBorderColor = SandBorder,
                    focusedLabelColor = PalmEmerald
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "استبدال الطابور الحالي",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoInk
                )
                Switch(
                    checked = replaceExisting,
                    onCheckedChange = { replaceExisting = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = OnEmerald, checkedTrackColor = PalmEmerald),
                    modifier = Modifier.testTag("bulk_replace_switch")
                )
            }

            TaraqqubTactileButton(
                text = if (effectiveCount > 0) "توزيع على $effectiveCount سؤال" else "أضف كلمة واحدة على الأقل",
                onClick = { onImport(bulkInput, replaceExisting) },
                enabled = effectiveCount > 0,
                containerColor = PalmEmerald,
                contentColor = OnEmerald,
                height = 52.dp,
                modifier = Modifier.testTag("confirm_bulk_import_button")
            )
        }
    }
}

@Composable
private fun QueueItemEditorDialog(
    initialItem: QueueItem?,
    defaultLabel: String,
    maskByDefault: Boolean,
    onDismiss: () -> Unit,
    onSave: (promptLabel: String, rawAnswers: String) -> Unit
) {
    var promptLabel by remember { mutableStateOf(initialItem?.promptLabel ?: defaultLabel) }
    var answersInput by remember { mutableStateOf(initialItem?.answers?.joinToString("، ") ?: "") }
    var maskInput by remember { mutableStateOf(maskByDefault) }
    val parsedVariants = remember(answersInput) { BulkQueueParser.parseSingleItemVariants(answersInput) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceIvory,
        title = {
            Text(
                text = if (initialItem == null) "إضافة إجابة للطابور" else "تعديل إجابة",
                style = MaterialTheme.typography.headlineSmall,
                color = EspressoInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = promptLabel,
                    onValueChange = {
                        promptLabel = com.example.domain.ArabicNormalizer.takeCodePoints(
                            it,
                            com.example.domain.ArabicNormalizer.MAX_PROMPT_LABEL_CODE_POINTS
                        )
                    },
                    label = { Text("عنوان السؤال (آمن للعرض)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PalmEmerald,
                        unfocusedBorderColor = SandBorder
                    )
                )

                OutlinedTextField(
                    value = answersInput,
                    onValueChange = { answersInput = it },
                    label = { Text("الإجابات المقبولة (افصل بفاصلة ، أو |)") },
                    placeholder = { Text("مثال: بغداد، مدينة بغداد") },
                    visualTransformation = if (maskInput) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = {
                        IconButton(onClick = { maskInput = !maskInput }) {
                            Icon(
                                imageVector = if (maskInput) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = "إظهار أو إخفاء أثناء الكتابة",
                                tint = PalmEmerald
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("queue_editor_answers_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PalmEmerald,
                        unfocusedBorderColor = SandBorder
                    )
                )

                Text(
                    text = if (maskInput) "الكتابة مخفية لحمايتك أثناء البث." else "حتى 10 صيغ مقبولة لنفس السؤال.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (maskInput) CamelGoldDeep else UmberSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(promptLabel, answersInput) },
                enabled = parsedVariants.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = PalmEmerald, contentColor = OnEmerald),
                modifier = Modifier.testTag("queue_editor_save_button")
            ) {
                Text("حفظ آمن", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = UmberSecondary)
            }
        }
    )
}

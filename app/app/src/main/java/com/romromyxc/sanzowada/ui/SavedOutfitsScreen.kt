package com.romromyxc.sanzowada.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.romromyxc.sanzowada.data.FaceProfile
import com.romromyxc.sanzowada.data.SavedOutfit
import com.romromyxc.sanzowada.data.WadaCombination
import java.util.UUID

fun parseHexColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color.Gray
    }
}

@Composable
fun SaveOutfitDialog(
    combination: WadaCombination,
    activeFace: FaceProfile?,
    onDismiss: () -> Unit,
    onConfirmSave: (SavedOutfit) -> Unit
) {
    var title by remember {
        mutableStateOf(combination.colors.joinToString(" + ") { it.name })
    }
    var occasion by remember { mutableStateOf("Daily") }
    var notes by remember { mutableStateOf("") }
    val defaultRoles = listOf("Top / Shirt", "Bottom / Saree", "Dupatta / Accent", "Footwear / Bag")
    val roles = remember {
        mutableStateListOf<String>().apply {
            combination.colors.forEachIndexed { index, _ ->
                add(defaultRoles.getOrElse(index) { "Accent" })
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
        title = {
            Text("Save Matching Outfit (#${combination.id})", color = Color.White, fontSize = 18.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Outfit Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Color & Garment Role Assignment
                combination.colors.forEachIndexed { idx, color ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(color.hex))
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        )
                        Text(
                            text = color.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            val nextIdx = (defaultRoles.indexOf(roles[idx]) + 1) % defaultRoles.size
                            roles[idx] = defaultRoles[nextIdx]
                        }) {
                            Text(roles[idx], fontSize = 12.sp, color = Color(0xFF90CAF9))
                        }
                    }
                }

                // Occasion Selector
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Daily", "Office", "Festive", "Party").forEach { tag ->
                        FilterChip(
                            selected = occasion == tag,
                            onClick = { occasion = tag },
                            label = { Text(tag, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Fabric / Wardrobe Note (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirmSave(
                    SavedOutfit(
                        id = UUID.randomUUID().toString(),
                        title = title.ifBlank { "Wada #${combination.id}" },
                        combinationId = combination.id,
                        colorHexes = combination.colors.map { it.hex },
                        colorNames = combination.colors.map { it.name },
                        roleLabels = roles.toList(),
                        faceProfileId = activeFace?.id,
                        faceProfileName = activeFace?.name,
                        faceHex = activeFace?.hex,
                        harmonyLabel = combination.harmonyLabel,
                        occasion = occasion,
                        notes = notes
                    )
                )
            }) {
                Text("Save Outfit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SavedOutfitsScreen(
    outfits: List<SavedOutfit>,
    onDeleteOutfit: (String) -> Unit
) {
    var selectedOccasion by remember { mutableStateOf("All") }
    val filtered = remember(outfits, selectedOccasion) {
        if (selectedOccasion == "All") outfits else outfits.filter { it.occasion == selectedOccasion }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(12.dp)
    ) {
        Text(
            "Saved Matching Outfits (${filtered.size})",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("All", "Daily", "Office", "Festive", "Party").forEach { filter ->
                FilterChip(
                    selected = selectedOccasion == filter,
                    onClick = { selectedOccasion = filter },
                    label = { Text(filter, fontSize = 12.sp) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No saved outfits yet. Scan a garment and tap Save on any palette.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered, key = { it.id }) { outfit ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF242424), RoundedCornerShape(14.dp))
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (outfit.faceHex != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColor(outfit.faceHex))
                                                .border(1.5.dp, Color.White, CircleShape)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Column {
                                        Text(
                                            outfit.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            "${outfit.occasion} • #${outfit.combinationId}" +
                                                (outfit.faceProfileName?.let { " • For $it" } ?: ""),
                                            color = Color(0xFFB0BEC5),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteOutfit(outfit.id) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF5350)
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            // Wada Palette Strip with Role Labels
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                outfit.colorHexes.forEachIndexed { index, hex ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(parseHexColor(hex))
                                            .padding(6.dp),
                                        contentAlignment = Alignment.BottomStart
                                    ) {
                                        Text(
                                            text = outfit.roleLabels.getOrElse(index) { "" },
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(
                                                    Color.Black.copy(alpha = 0.55f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            if (outfit.notes.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(outfit.notes, color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

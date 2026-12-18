package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MatchEntity
import com.example.ui.ArenaUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoltLime

@Composable
fun ProfileHostScreen(
    state: ArenaUiState,
    onUpdateProfile: (String, String) -> Unit,
    onClaimReferral: (String) -> Unit,
    onHostMatch: (
        gameId: String,
        title: String,
        mode: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        perKillReward: Int,
        maxSlots: Int,
        startTimeLabel: String
    ) -> Unit,
    onDeclareWinner: (String, String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.user
    var showEditDialog by remember { mutableStateOf(false) }
    var showHostDialog by remember { mutableStateOf(false) }
    var matchToDeclare by remember { mutableStateOf<MatchEntity?>(null) }
    var referralInput by remember { mutableStateOf("APEX2026") }

    val activeMatches = remember(state.matches) {
        state.matches.filter { it.status != "COMPLETED" }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Player Profile", style = MaterialTheme.typography.headlineMedium)
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = VoltLime.copy(alpha = 0.2f),
                                    border = BorderStroke(1.5.dp, VoltLime),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = (user?.username?.take(2) ?: "PL").uppercase(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = VoltLime
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = user?.username ?: "Player",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        if (user?.kycVerified == true) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Outlined.Verified,
                                                contentDescription = "Verified Player",
                                                tint = CyberCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Tag: ${user?.inGameTag ?: "—"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberCyan
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit profile",
                                    tint = VoltLime
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProfileStatBox("MATCHES", "${user?.matchesPlayed ?: 0}", CyberCyan, Modifier.weight(1f))
                            ProfileStatBox("WINS", "${user?.winsCount ?: 0}", EmeraldWin, Modifier.weight(1f))
                            ProfileStatBox("EARNED", "${user?.totalEarned ?: 0} C", TrophyGold, Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = VoltLime)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Referral Bonus", style = MaterialTheme.typography.titleMedium)
                        }
                        if (user?.referralClaimed == true) {
                            Text(
                                text = "Referral bonus (+250 Bonus Coins) has been claimed on this account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldWin
                            )
                        } else {
                            Text(
                                text = "Claim +250 Bonus Coins once using a creator or tournament code.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = referralInput,
                                    onValueChange = { referralInput = it },
                                    label = { Text("Code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onClaimReferral(referralInput) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("claim_referral_button")
                                ) {
                                    Text(stringResource(id = R.string.claim_referral))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Host Match Studio", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Create custom tournaments or declare winners locally.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { showHostDialog = true },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("host_match_button")
                            ) {
                                Icon(Icons.Outlined.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(id = R.string.create_match))
                            }
                        }

                        if (activeMatches.isNotEmpty()) {
                            Text(
                                text = "Declare Result for Open Lobby",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            activeMatches.take(3).forEach { match ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(match.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${match.gameName} • ${match.prizePool} C Pool",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { matchToDeclare = match },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Finish")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && user != null) {
        EditProfileDialog(
            currentName = user.username,
            currentTag = user.inGameTag,
            onDismiss = { showEditDialog = false },
            onSave = { name, tag ->
                showEditDialog = false
                onUpdateProfile(name, tag)
            }
        )
    }

    if (showHostDialog) {
        HostMatchDialog(
            onDismiss = { showHostDialog = false },
            onCreate = { gameId, title, mode, map, fee, pool, kill, slots, time ->
                showHostDialog = false
                onHostMatch(gameId, title, mode, map, fee, pool, kill, slots, time)
            }
        )
    }

    val declaring = matchToDeclare
    if (declaring != null) {
        DeclareWinnerDialog(
            match = declaring,
            defaultWinner = user?.username ?: "StrikerX",
            onDismiss = { matchToDeclare = null },
            onConfirm = { winner, kills ->
                matchToDeclare = null
                onDeclareWinner(declaring.id, winner, kills)
            }
        )
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EditProfileDialog(
    currentName: String,
    currentTag: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var tag by remember { mutableStateOf(currentTag) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Player Identity") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("In-Game Tag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, tag) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HostMatchDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Int, Int, Int, Int, String) -> Unit
) {
    var selectedGameId by remember { mutableStateOf("game_br") }
    var title by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Squad") }
    var mapName by remember { mutableStateOf("Erangel Prime") }
    var entryFee by remember { mutableStateOf("50") }
    var prizePool by remember { mutableStateOf("2000") }
    var perKill by remember { mutableStateOf("25") }
    var maxSlots by remember { mutableStateOf("64") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Host New Tournament") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("game_br" to "Royale", "game_fps" to "FPS", "game_clash" to "Clash").forEach { (id, label) ->
                        FilterChip(
                            selected = selectedGameId == id,
                            onClick = { selectedGameId = id },
                            label = { Text(label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tournament Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mode,
                        onValueChange = { mode = it },
                        label = { Text("Mode") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mapName,
                        onValueChange = { mapName = it },
                        label = { Text("Map") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Entry (C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it.filter { c -> c.isDigit() } },
                        label = { Text("Prize (C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perKill,
                        onValueChange = { perKill = it.filter { c -> c.isDigit() } },
                        label = { Text("Per Kill") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSlots,
                        onValueChange = { maxSlots = it.filter { c -> c.isDigit() } },
                        label = { Text("Max Slots") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        selectedGameId,
                        title,
                        mode,
                        mapName,
                        entryFee.toIntOrNull() ?: 50,
                        prizePool.toIntOrNull() ?: 2000,
                        perKill.toIntOrNull() ?: 25,
                        maxSlots.toIntOrNull() ?: 64,
                        "Today, 9:30 PM"
                    )
                },
                enabled = title.isNotBlank() && mapName.isNotBlank()
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DeclareWinnerDialog(
    match: MatchEntity,
    defaultWinner: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var winner by remember { mutableStateOf(defaultWinner) }
    var kills by remember { mutableStateOf("12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Declare Winner") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "If you enter your username ($defaultWinner), the 1st-place payout + kill bonus credits straight to your Winnings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = winner,
                    onValueChange = { winner = it },
                    label = { Text("Winner Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kills,
                    onValueChange = { kills = it.filter { c -> c.isDigit() } },
                    label = { Text("Eliminations / Kills") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(winner, kills.toIntOrNull() ?: 0) },
                enabled = winner.isNotBlank()
            ) {
                Text("Declare & Payout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

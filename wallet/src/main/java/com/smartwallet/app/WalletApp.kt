package com.smartwallet.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.max

@Composable
fun WalletApp(vm: WalletViewModel) {
    val items by vm.items.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                floatingActionButton = {
                    FloatingActionButton(onClick = { showAdd = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add reward")
                    }
                }
            ) { padding ->
                WalletHome(
                    items = items,
                    onFavorite = vm::toggleFavorite,
                    onDelete = vm::delete,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }

    if (showAdd) {
        AddRewardDialog(
            onDismiss = { showAdd = false },
            onSave = {
                vm.add(it)
                showAdd = false
            }
        )
    }
}

@Composable
private fun WalletHome(
    items: List<WalletItem>,
    onFavorite: (WalletItem) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val value = items.sumOf { max(0.0, it.value) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Smart Wallet", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "All your unused value in one place",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(18.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Wallet value", color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(4.dp))
                Text(
                    "₹" + "%.2f".format(value),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    items.size.toString() + " reward" + if (items.size == 1) " stored" else "s stored",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Your wallet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                items.count { it.favorite }.toString() + " starred",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Tap + to add your first gift card, coupon,\nloyalty card, voucher or store credit.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    WalletCard(item, onFavorite, onDelete)
                }
            }
        }
    }
}

@Composable
private fun WalletCard(
    item: WalletItem,
    onFavorite: (WalletItem) -> Unit,
    onDelete: (Long) -> Unit
) {
    var reveal by remember(item.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.merchant, fontWeight = FontWeight.Bold)
                    Text(item.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onFavorite(item) }) {
                    Icon(
                        if (item.favorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favorite"
                    )
                }
                IconButton(onClick = { onDelete(item.id) }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.type.label, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(12.dp))
                if (item.value > 0) {
                    Text(
                        "₹" + "%.2f".format(item.value),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.weight(1f))
                if (item.code.isNotBlank()) {
                    Text(
                        if (reveal) item.code else "••••••••",
                        modifier = Modifier.clickable { reveal = !reveal },
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (item.pin.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    if (reveal) "PIN: " + item.pin else "PIN: ••••",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (item.expiresAt != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Expires " + formatDate(item.expiresAt),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRewardDialog(
    onDismiss: () -> Unit,
    onSave: (WalletItem) -> Unit
) {
    var merchant by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(RewardType.GIFT_CARD) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to wallet") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        merchant, { merchant = it }, label = { Text("Merchant") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        title, { title = it }, label = { Text("Name") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = type.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            RewardType.entries.forEach {
                                DropdownMenuItem(
                                    text = { Text(it.label) },
                                    onClick = {
                                        type = it
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        code, { code = it }, label = { Text("Code / card number") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        pin, { pin = it }, label = { Text("PIN (optional)") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value, { value = it }, label = { Text("Value (₹)") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        expiry, { expiry = it }, label = { Text("Expiry (dd/MM/yyyy, optional)") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        notes, { notes = it }, label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedValue = value.toDoubleOrNull() ?: 0.0
                    onSave(
                        WalletItem(
                            merchant = merchant.trim(),
                            title = title.trim().ifBlank { type.label },
                            type = type,
                            code = code.trim(),
                            pin = pin.trim(),
                            value = parsedValue,
                            expiresAt = parseDate(expiry),
                            notes = notes.trim()
                        )
                    )
                },
                enabled = merchant.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun parseDate(value: String): Long? =
    runCatching {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
        java.time.LocalDate.parse(value.trim(), formatter)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }.getOrNull()

private fun formatDate(value: Long): String =
    java.time.Instant.ofEpochMilli(value)
        .atZone(java.time.ZoneId.systemDefault())
        .toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"))

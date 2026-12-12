package com.fortnitecloudsync.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fortnitecloudsync.data.ShopActions
import com.fortnitecloudsync.data.ShopLine
import com.fortnitecloudsync.data.ShopPart
import com.fortnitecloudsync.data.ShopPurchaseLine
import com.fortnitecloudsync.data.ShopUiState
import com.fortnitecloudsync.data.ShopWording

/**
 * The Item shop tab: Daily, Featured and Purchases.
 *
 * Browsing is one tap. Buying is two: the entry says the item and the price,
 * and the question's Buy button is the only thing that sends it. Nothing here
 * equips an item, because equipping voids the refund.
 */
@Composable
fun ShopTab(state: ShopUiState, actions: ShopActions) {
    val view = LocalView.current

    LaunchedEffect(Unit) { actions.load() }
    LaunchedEffect(state.noticeId) {
        if (state.notice.isNotBlank()) view.announceForAccessibility(state.notice)
    }

    if (state.askingBuy) BuyConfirmDialog(state, actions)

    state.refunding?.let { id ->
        val purchase = state.purchases.firstOrNull { it.purchaseId == id }
        if (purchase != null) RefundDialog(purchase, actions)
    }

    if (state.openOfferId == null) {
        ShopRoot(state, actions)
    } else {
        EntryScreen(state, actions)
    }
}

@Composable
private fun ShopRoot(state: ShopUiState, actions: ShopActions) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (state.busy) "Reading the item shop." else "Item shop",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                OutlinedButton(
                    onClick = actions.refresh,
                    enabled = !state.busy,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Refresh the item shop" }
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Refresh")
                }
            }
        }

        item { Notice(state.notice) }

        // The balance is the profile's own sum, so the line is never a guess.
        if (state.balanceText.isNotBlank()) {
            item {
                Text(
                    state.balanceText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics {
                        contentDescription = state.balanceText
                        liveRegion = LiveRegionMode.Polite
                    }
                )
            }
        }
        item {
            Text(
                "New items stay unequipped until you choose them in Locker.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics {
                    contentDescription = "New items stay unequipped until you choose them in Locker."
                }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShopPart.entries.forEach { part ->
                    ChoiceButton(
                        text = part.label,
                        selected = state.part == part,
                        spoken = part.label + if (state.part == part) ", selected" else "",
                        onClick = { actions.part(part) }
                    )
                }
            }
        }

        if (state.part == ShopPart.PURCHASES) {
            purchasesSection(state, actions)
        } else {
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = actions.query,
                    label = { Text("Search the shop") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Search the shop" }
                )
            }
            if (state.busy) {
                item { Text("Reading the catalog.", style = MaterialTheme.typography.bodyMedium) }
            }
            if (!state.busy && state.loaded && state.lines.isEmpty()) {
                item {
                    Text(
                        if (state.query.isBlank()) "This part of the shop is empty." else
                            "Nothing in this part of the shop matches \"${state.query}\".",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(state.lines, key = { it.offerId }) { line ->
                ShopLineRow(line, actions)
            }
        }
    }
}

@Composable
private fun ShopLineRow(line: ShopLine, actions: ShopActions) {
    val spoken = line.name + ", " + line.priceText + if (line.owned) ", owned" else ""
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { actions.open(line.offerId) }
            .semantics { contentDescription = "$spoken. Open this item." },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(line.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                line.priceText + if (line.owned) ", owned" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EntryScreen(state: ShopUiState, actions: ShopActions) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            TextButton(
                onClick = actions.close,
                modifier = Modifier.semantics { contentDescription = "Back to the shop list" }
            ) { Text("Back") }
        }
        item {
            Text(
                state.openName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                }
            )
        }
        item {
            Text(
                state.openPriceText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { contentDescription = state.openPriceText }
            )
        }
        if (state.openOwned) {
            item {
                Text(
                    "You already own this, so it is not for sale to you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Button(
                onClick = actions.buy,
                enabled = !state.openOwned && state.openPrice != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .semantics {
                        contentDescription = "Buy ${state.openName} for ${state.openPriceText}. Asks once more."
                    }
            ) { Text("Buy", fontSize = 18.sp) }
        }
        item { Notice(state.notice) }
        item {
            Text(
                "New items stay unequipped until you choose them in Locker.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun LazyListScope.purchasesSection(state: ShopUiState, actions: ShopActions) {
    // A running count of the cancel and refund calls, not the Return Tickets.
    item {
        Text(
            ShopWording.cancelled(state.refundsUsed),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.semantics {
                contentDescription = ShopWording.cancelled(state.refundsUsed)
            }
        )
    }
    if (state.returnTickets != null) {
        item {
            Text(
                ShopWording.returnTickets(state.returnTickets),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics {
                    contentDescription = ShopWording.returnTickets(state.returnTickets)
                }
            )
        }
    }
    if (state.purchasesBusy) {
        item { Text("Reading your purchases.", style = MaterialTheme.typography.bodyMedium) }
    }
    if (!state.purchasesBusy && state.purchases.isEmpty()) {
        item { Text("No purchases to show.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    items(state.purchases, key = { it.purchaseId }) { purchase ->
        PurchaseRow(purchase, actions)
    }
}

@Composable
private fun PurchaseRow(purchase: ShopPurchaseLine, actions: ShopActions) {
    val spoken = "${purchase.name}, ${purchase.day}, ${purchase.totalText}"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = spoken },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(purchase.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${purchase.day}, ${purchase.totalText}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.size(8.dp))
            OutlinedButton(
                onClick = { actions.askRefund(purchase.purchaseId) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Refund ${purchase.name}. Asks first." }
            ) { Text("Refund") }
        }
    }
}

/** The second press for a buy. Nothing is sent before its Buy button. */
@Composable
private fun BuyConfirmDialog(state: ShopUiState, actions: ShopActions) {
    val question = "Buy ${state.openName} for ${state.openPriceText}?"
    AlertDialog(
        onDismissRequest = actions.cancelBuy,
        title = {
            Text(
                question,
                modifier = Modifier.semantics {
                    contentDescription = question
                    liveRegion = LiveRegionMode.Assertive
                }
            )
        },
        text = {
            Text(
                "This is the last question. The item is bought when you press the button below.",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            Button(
                onClick = actions.confirmBuy,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Buy for ${state.openPriceText}. $question" }
            ) { Text("Buy for ${state.openPriceText}") }
        },
        dismissButton = {
            TextButton(
                onClick = actions.cancelBuy,
                modifier = Modifier.semantics { contentDescription = "Not now. $question" }
            ) { Text("Not now") }
        }
    )
}

/** The one question a refund asks. */
@Composable
private fun RefundDialog(purchase: ShopPurchaseLine, actions: ShopActions) {
    val question = "Refund ${purchase.name} for ${purchase.totalText}?"
    AlertDialog(
        onDismissRequest = actions.cancelRefund,
        title = {
            Text(
                question,
                modifier = Modifier.semantics {
                    contentDescription = question
                    liveRegion = LiveRegionMode.Assertive
                }
            )
        },
        text = {
            Text(
                "The V-Bucks come back when you press Refund.",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            Button(
                onClick = actions.confirmRefund,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Refund. $question" }
            ) { Text("Refund") }
        },
        dismissButton = {
            TextButton(
                onClick = actions.cancelRefund,
                modifier = Modifier.semantics { contentDescription = "Keep it. $question" }
            ) { Text("Keep it") }
        }
    )
}

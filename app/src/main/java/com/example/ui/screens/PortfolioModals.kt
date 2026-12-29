package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MarketCoinEntity
import com.example.ui.components.CoinAvatar
import com.example.ui.theme.LocalCoinPathColors
import com.example.ui.viewmodel.EnrichedHolding
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditHoldingSheet(
    marketCoins: List<MarketCoinEntity>,
    editingHolding: EnrichedHolding?,
    preselectedCoin: MarketCoinEntity?,
    onDismiss: () -> Unit,
    onSave: (MarketCoinEntity, Double, Double) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialCoin = remember(editingHolding, preselectedCoin, marketCoins) {
        when {
            editingHolding != null -> marketCoins.find { it.id == editingHolding.holding.coinId }
                ?: MarketCoinEntity(
                    id = editingHolding.holding.coinId,
                    symbol = editingHolding.holding.symbol,
                    name = editingHolding.holding.name,
                    imageUrl = editingHolding.holding.imageUrl,
                    currentPriceInr = editingHolding.livePriceInr,
                    marketCapRank = 0,
                    marketCapInr = 0.0,
                    priceChangePercentage24h = editingHolding.change24h,
                    high24hInr = editingHolding.livePriceInr,
                    low24hInr = editingHolding.livePriceInr,
                    sparklineCsv = "",
                    updatedAtMillis = System.currentTimeMillis()
                )
            preselectedCoin != null -> preselectedCoin
            else -> marketCoins.firstOrNull()
        }
    }

    var selectedCoin by remember { mutableStateOf(initialCoin) }
    var showCoinPicker by remember { mutableStateOf(false) }
    var quantityText by remember {
        mutableStateOf(editingHolding?.let { Formatters.formatQuantity(it.holding.quantity) } ?: "")
    }
    var buyPriceText by remember {
        mutableStateOf(
            when {
                editingHolding != null -> "%.2f".format(java.util.Locale.US, editingHolding.holding.avgBuyPriceInr)
                initialCoin != null -> "%.2f".format(java.util.Locale.US, initialCoin.currentPriceInr)
                else -> ""
            }
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedQty = quantityText.toDoubleOrNull()
    val parsedPrice = buyPriceText.toDoubleOrNull()
    val estimatedValue = if (parsedQty != null && parsedQty > 0 && selectedCoin != null) {
        parsedQty * (selectedCoin?.currentPriceInr ?: 0.0)
    } else null

    val ext = LocalCoinPathColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingHolding != null) "Edit Simulated Holding" else "Add Simulated Holding",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Paper entry only · No real money or transactions involved.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Coin picker
            if (selectedCoin != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = editingHolding == null && marketCoins.isNotEmpty()) {
                            showCoinPicker = !showCoinPicker
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CoinAvatar(
                            imageUrl = selectedCoin!!.imageUrl,
                            symbol = selectedCoin!!.symbol,
                            size = 38.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedCoin!!.name} (${selectedCoin!!.symbol})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Live: ${Formatters.formatInr(selectedCoin!!.currentPriceInr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (editingHolding == null && marketCoins.isNotEmpty()) {
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Choose coin")
                        }
                    }
                }
            }

            if (showCoinPicker && marketCoins.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                ) {
                    LazyColumn {
                        items(marketCoins, key = { it.id }) { coin ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedCoin = coin
                                        buyPriceText = "%.2f".format(java.util.Locale.US, coin.currentPriceInr)
                                        showCoinPicker = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CoinAvatar(imageUrl = coin.imageUrl, symbol = coin.symbol, size = 30.dp)
                                Text(
                                    text = "${coin.name} (${coin.symbol})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = Formatters.formatInr(coin.currentPriceInr),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (coin.id == selectedCoin?.id) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = {
                    quantityText = it
                    errorText = null
                },
                label = { Text("Simulated Quantity") },
                placeholder = { Text("e.g. 0.25") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("holding_quantity_input")
            )

            OutlinedTextField(
                value = buyPriceText,
                onValueChange = {
                    buyPriceText = it
                    errorText = null
                },
                label = { Text("Simulated Buy Price (INR ₹)") },
                placeholder = { Text("Enter ₹ per coin") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("holding_price_input")
            )

            if (estimatedValue != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Current Simulated Value", style = MaterialTheme.typography.bodySmall)
                        Text(
                            Formatters.formatInr(estimatedValue),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.loss
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ext.loss, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_delete), color = ext.loss)
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }

                Button(
                    onClick = {
                        val coin = selectedCoin
                        when {
                            coin == null -> errorText = "Please wait for market prices to load first."
                            parsedQty == null || parsedQty <= 0.0 -> errorText = "Enter a valid quantity greater than 0."
                            parsedPrice == null || parsedPrice <= 0.0 -> errorText = "Enter a valid INR price greater than 0."
                            else -> onSave(coin, parsedQty, parsedPrice)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_holding_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

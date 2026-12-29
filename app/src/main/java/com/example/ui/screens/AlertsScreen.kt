package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AlertCondition
import com.example.data.local.MarketCoinEntity
import com.example.ui.components.CoinAvatar
import com.example.ui.components.EducationalBanner
import com.example.ui.theme.LocalCoinPathColors
import com.example.ui.viewmodel.AlertsUiState
import com.example.ui.viewmodel.EnrichedAlert
import com.example.util.Formatters
import com.example.util.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    uiState: AlertsUiState,
    onCreateAlert: (MarketCoinEntity, AlertCondition, Double) -> Unit,
    onToggleAlert: (Long, Boolean) -> Unit,
    onResetAlert: (Long) -> Unit,
    onDeleteAlert: (Long) -> Unit,
    onCheckPrices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCreateSheet by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // In-app banners always work even if user declines system notifications.
    }

    val openCreator: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        showCreateSheet = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = openCreator,
                icon = { Icon(Icons.Rounded.AddAlert, contentDescription = null) },
                text = { Text(stringResource(R.string.alerts_add)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_alert_fab")
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onCheckPrices,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "alerts_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.alerts_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Local INR price watchers · Checked on refresh",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onCheckPrices,
                            modifier = Modifier.testTag("check_alerts_button")
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Check prices now",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item(key = "alerts_metrics") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricPillCard(
                            label = "Active Rules",
                            value = "${uiState.activeCount}",
                            highlighted = false,
                            modifier = Modifier.weight(1f)
                        )
                        MetricPillCard(
                            label = "Triggered",
                            value = "${uiState.triggeredCount}",
                            highlighted = uiState.triggeredCount > 0,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (uiState.statusMessage != null) {
                    item(key = "alerts_status") {
                        EducationalBanner(text = uiState.statusMessage)
                    }
                }

                if (uiState.alerts.isEmpty()) {
                    item(key = "alerts_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsNone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.alerts_empty_title),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = stringResource(R.string.alerts_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = openCreator,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Rounded.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create First Alert")
                                }
                            }
                        }
                    }
                } else {
                    items(uiState.alerts, key = { "alert_${it.alert.id}" }) { enriched ->
                        AlertCard(
                            item = enriched,
                            onToggle = { enabled -> onToggleAlert(enriched.alert.id, enabled) },
                            onReset = { onResetAlert(enriched.alert.id) },
                            onDelete = { onDeleteAlert(enriched.alert.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateAlertSheet(
            marketCoins = uiState.marketCoins,
            onDismiss = { showCreateSheet = false },
            onSave = { coin, condition, target ->
                onCreateAlert(coin, condition, target)
                showCreateSheet = false
            }
        )
    }
}

@Composable
private fun MetricPillCard(
    label: String,
    value: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinPathColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (highlighted) ext.warningContainer else MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlighted) ext.warning else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = if (highlighted) ext.warning else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AlertCard(
    item: EnrichedAlert,
    onToggle: (Boolean) -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalCoinPathColors.current
    val alert = item.alert
    val isAbove = alert.alertCondition == AlertCondition.ABOVE
    val statusColor = when {
        alert.isTriggered -> ext.warning
        !alert.isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant
        isAbove -> ext.gain
        else -> ext.loss
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CoinAvatar(imageUrl = alert.imageUrl, symbol = alert.symbol, size = 38.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${alert.symbol} ${if (isAbove) "≥" else "≤"} ${Formatters.formatInr(alert.targetPriceInr)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (alert.isTriggered) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Triggered",
                                tint = ext.warning,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = buildString {
                            append(if (isAbove) "Goes above" else "Drops below")
                            item.livePriceInr?.let { append(" · Now ${Formatters.formatInr(it)}") }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!alert.isTriggered) {
                    Switch(
                        checked = alert.isEnabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.testTag("toggle_alert_${alert.id}")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ext.warningContainer
                    ) {
                        Text(
                            text = "Triggered",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.warning,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { item.progressToTarget },
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        alert.isTriggered -> alert.triggeredAtMillis?.let {
                            "Triggered ${Formatters.formatRelativeTime(it)}"
                        } ?: "Target reached"
                        item.distancePercent != null -> "${Formatters.formatPercent(item.distancePercent)} from live price"
                        else -> "Waiting for live price sync"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (alert.isTriggered) {
                        TextButton(onClick = onReset) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Re-arm")
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete alert",
                            tint = ext.loss
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateAlertSheet(
    marketCoins: List<MarketCoinEntity>,
    onDismiss: () -> Unit,
    onSave: (MarketCoinEntity, AlertCondition, Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCoin by remember { mutableStateOf(marketCoins.firstOrNull()) }
    var showCoinPicker by remember { mutableStateOf(false) }
    var condition by remember { mutableStateOf(AlertCondition.ABOVE) }
    var targetText by remember {
        mutableStateOf(
            marketCoins.firstOrNull()?.let {
                "%.2f".format(java.util.Locale.US, it.currentPriceInr * 1.05)
            }.orEmpty()
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val applyOffset: (Double) -> Unit = { multiplier ->
        selectedCoin?.let { coin ->
            condition = if (multiplier >= 1.0) AlertCondition.ABOVE else AlertCondition.BELOW
            targetText = "%.2f".format(java.util.Locale.US, coin.currentPriceInr * multiplier)
            errorText = null
        }
    }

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
                text = "Create Price Alert",
                style = MaterialTheme.typography.headlineSmall
            )

            if (selectedCoin != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCoinPicker = !showCoinPicker }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CoinAvatar(imageUrl = selectedCoin!!.imageUrl, symbol = selectedCoin!!.symbol, size = 36.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${selectedCoin!!.name} (${selectedCoin!!.symbol})", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Live: ${Formatters.formatInr(selectedCoin!!.currentPriceInr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Choose coin")
                    }
                }
            } else {
                EducationalBanner(text = "Market prices haven't loaded yet. Refresh the Portfolio tab first.")
            }

            if (showCoinPicker && marketCoins.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                ) {
                    LazyColumn {
                        items(marketCoins, key = { it.id }) { coin ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedCoin = coin
                                        val mult = if (condition == AlertCondition.ABOVE) 1.05 else 0.95
                                        targetText = "%.2f".format(java.util.Locale.US, coin.currentPriceInr * mult)
                                        showCoinPicker = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CoinAvatar(imageUrl = coin.imageUrl, symbol = coin.symbol, size = 28.dp)
                                Text("${coin.name} (${coin.symbol})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Text(Formatters.formatInr(coin.currentPriceInr), style = MaterialTheme.typography.labelMedium)
                                if (coin.id == selectedCoin?.id) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = condition == AlertCondition.ABOVE,
                    onClick = { condition = AlertCondition.ABOVE },
                    label = { Text("Goes Above") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = condition == AlertCondition.BELOW,
                    onClick = { condition = AlertCondition.BELOW },
                    label = { Text("Drops Below") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.TrendingDown, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = targetText,
                onValueChange = {
                    targetText = it
                    errorText = null
                },
                label = { Text("Target Price (INR ₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alert_target_input")
            )

            if (selectedCoin != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("-10%" to 0.90, "-5%" to 0.95, "+5%" to 1.05, "+10%" to 1.10).forEach { (label, mult) ->
                        OutlinedButton(
                            onClick = { applyOffset(mult) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = LocalCoinPathColors.current.loss)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val coin = selectedCoin
                        val target = targetText.toDoubleOrNull()
                        when {
                            coin == null -> errorText = "Please wait for live prices to load."
                            target == null || target <= 0.0 -> errorText = "Enter a valid INR target price."
                            else -> onSave(coin, condition, target)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_alert_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

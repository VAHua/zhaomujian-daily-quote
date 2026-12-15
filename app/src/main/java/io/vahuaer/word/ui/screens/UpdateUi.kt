package io.vahuaer.word.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.vahuaer.word.data.AppUpdate
import io.vahuaer.word.data.UpdateRepository
import io.vahuaer.word.ui.AppViewModel
import io.vahuaer.word.ui.components.SpineButton
import io.vahuaer.word.ui.components.SpineButtonStyle
import io.vahuaer.word.ui.components.SpineDivider
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun rememberUpdateOpener(onMessage: (String) -> Unit): (AppUpdate) -> Unit {
    val uriHandler = LocalUriHandler.current
    val messageState = rememberUpdatedState(onMessage)
    return remember(uriHandler) {
        { update ->
            runCatching { uriHandler.openUri(update.downloadUrl) }
                .onFailure { messageState.value("没有找到可用的浏览器") }
        }
    }
}

@Composable
fun UpdateSectionBody(
    viewModel: AppViewModel,
    currentVersion: String,
    onOpenDownload: (AppUpdate) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val checking = viewModel.updateChecking
    val latest = viewModel.latestRelease
    val error = viewModel.updateError
    val available = latest != null && UpdateRepository.isNewer(latest.version, currentVersion)
    val lastChecked = viewModel.lastUpdateCheckAt

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "当前版本",
                    style = type.labelSmall,
                    color = colors.graphite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "v$currentVersion",
                    style = type.dataLarge,
                    color = colors.ink
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "最新发布",
                    style = type.labelSmall,
                    color = colors.graphite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = latest?.tagName ?: "—",
                    style = type.dataLarge,
                    color = if (available) colors.ink else colors.graphite
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        SpineDivider()
        Spacer(Modifier.height(10.dp))

        when {
            checking -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = colors.ink,
                        strokeWidth = 1.5.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "正在检查 GitHub Release…",
                        style = type.bodySmall,
                        color = colors.graphite
                    )
                }
            }

            error != null -> {
                Text(
                    text = error,
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }

            latest != null && available -> {
                Text(
                    text = "发现新版本 ${latest.tagName}",
                    style = type.rowTitle,
                    color = colors.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = latest.name.ifBlank { "GitHub Release 已发布新的 APK，可前往下载。" },
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }

            latest != null -> {
                Text(
                    text = "当前版本已是最新发布，无需更新。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }

            else -> {
                Text(
                    text = "启动应用时自动检查 GitHub Release 更新，也可以手动检查。",
                    style = type.bodySmall,
                    color = colors.graphite
                )
            }
        }

        if (lastChecked > 0L && !checking) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "上次检查 ${formatUpdateCheckTime(lastChecked)}",
                style = type.data,
                color = colors.pewter
            )
        }

        Spacer(Modifier.height(12.dp))

        val availableUpdate = if (available) latest else null
        if (availableUpdate != null && !checking) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpineButton(
                    text = "下载新版本",
                    onClick = { onOpenDownload(availableUpdate) },
                    style = SpineButtonStyle.Secondary,
                    modifier = Modifier.weight(1f)
                )
                SpineButton(
                    text = "检查更新",
                    onClick = { viewModel.checkForUpdates() },
                    style = SpineButtonStyle.Secondary,
                    icon = Icons.Outlined.Refresh,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            SpineButton(
                text = if (checking) "正在检查更新…" else "检查更新",
                onClick = { viewModel.checkForUpdates() },
                enabled = !checking,
                loading = checking,
                style = SpineButtonStyle.Secondary,
                icon = Icons.Outlined.Refresh,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun UpdateDialog(
    currentVersion: String,
    checking: Boolean,
    latest: AppUpdate?,
    error: String?,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onDownload: (AppUpdate) -> Unit
) {
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val available = latest != null && UpdateRepository.isNewer(latest.version, currentVersion)
    val title = when {
        checking -> "检查更新"
        error != null -> "检查更新失败"
        available -> "发现新版本"
        else -> "已是最新版本"
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .border(SpineStillDimens.boxStroke, colors.ink)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = title,
                    style = type.rowTitle,
                    color = colors.ink,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "v$currentVersion",
                    style = type.data,
                    color = colors.pewter
                )
            }
            Spacer(Modifier.height(10.dp))
            SpineDivider()
            Spacer(Modifier.height(12.dp))

            when {
                checking -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = colors.ink,
                            strokeWidth = 1.5.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "正在检查 GitHub Release…",
                            style = type.bodySmall,
                            color = colors.graphite
                        )
                    }
                }

                error != null -> {
                    Text(
                        text = error,
                        style = type.bodySmall,
                        color = colors.graphite
                    )
                }

                available && latest != null -> {
                    Column {
                        Text(
                            text = "当前版本 v$currentVersion，最新版本 ${latest.tagName}",
                            style = type.bodySmall,
                            color = colors.graphite
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .border(SpineStillDimens.boxStroke, colors.silver)
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp)
                        ) {
                            Text(
                                text = latest.notes,
                                style = type.bodySmall,
                                color = colors.ink
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "将打开 GitHub Release 下载 APK 安装包。",
                            style = type.data,
                            color = colors.pewter
                        )
                    }
                }

                latest != null -> {
                    Column {
                        Text(
                            text = "当前版本 v$currentVersion 已是最新发布，无需更新。",
                            style = type.bodySmall,
                            color = colors.graphite
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "最新 Release：${latest.tagName}",
                            style = type.data,
                            color = colors.pewter
                        )
                    }
                }

                else -> {
                    Text(
                        text = "暂时没有可用的发布信息。",
                        style = type.bodySmall,
                        color = colors.graphite
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    checking -> {
                        SpineButton(
                            text = "取消",
                            onClick = onDismiss,
                            style = SpineButtonStyle.Secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    error != null -> {
                        SpineButton(
                            text = "关闭",
                            onClick = onDismiss,
                            style = SpineButtonStyle.Secondary,
                            modifier = Modifier.weight(1f)
                        )
                        SpineButton(
                            text = "重试",
                            onClick = onRetry,
                            style = SpineButtonStyle.Primary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    available && latest != null -> {
                        SpineButton(
                            text = "稍后",
                            onClick = onDismiss,
                            style = SpineButtonStyle.Secondary,
                            modifier = Modifier.weight(1f)
                        )
                        SpineButton(
                            text = "下载新版本",
                            onClick = { onDownload(latest) },
                            style = SpineButtonStyle.Primary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    else -> {
                        SpineButton(
                            text = "知道了",
                            onClick = onDismiss,
                            style = SpineButtonStyle.Primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun formatUpdateCheckTime(timestamp: Long): String {
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}

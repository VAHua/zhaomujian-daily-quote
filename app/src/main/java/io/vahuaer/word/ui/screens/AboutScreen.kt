package io.vahuaer.word.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.vahuaer.word.BuildConfig
import io.vahuaer.word.R
import io.vahuaer.word.ui.AppViewModel
import io.vahuaer.word.ui.components.HairlineBox
import io.vahuaer.word.ui.components.SpineButton
import io.vahuaer.word.ui.components.SpineButtonStyle
import io.vahuaer.word.ui.components.SpineChoice
import io.vahuaer.word.ui.components.SpineDivider
import io.vahuaer.word.ui.components.SpineIconBox
import io.vahuaer.word.ui.components.SpineSectionHeader
import io.vahuaer.word.ui.components.spinePressable
import io.vahuaer.word.ui.theme.SpineStillDimens
import io.vahuaer.word.ui.theme.SpineTheme

@Composable
fun AboutScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = SpineTheme.colors
    val type = SpineTheme.type
    val uriHandler = LocalUriHandler.current
    val openUpdateDownload = rememberUpdateOpener(onMessage)
    var selectedChannelName by rememberSaveable {
        mutableStateOf(SupportChannel.WECHAT.name)
    }
    val selectedChannel = SupportChannel.valueOf(selectedChannelName)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = SpineStillDimens.margin)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpineIconBox(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                onClick = onBack,
                borderColor = colors.graphite,
                iconTint = colors.ink
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "关于 · ABOUT",
                style = type.label,
                color = colors.graphite
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .border(SpineStillDimens.boxStroke, colors.graphite)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "朝暮笺图标",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "朝暮笺",
                    style = type.screenTitle,
                    color = colors.ink,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "朝与暮之间，留一句话给自己。",
                    style = type.body,
                    color = colors.graphite
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "VERSION ${BuildConfig.VERSION_NAME} · ANDROID",
                    style = type.data,
                    color = colors.pewter
                )
            }
        }

        Spacer(Modifier.height(SpineStillDimens.sectionGap))

        SpineSectionHeader(index = "01", title = "作者", meta = "AUTHOR")
        Spacer(Modifier.height(8.dp))
        HairlineBox(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(colors.well)
                        .border(SpineStillDimens.boxStroke, colors.graphite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "苏",
                        style = type.rowTitle,
                        color = colors.ink
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "苏格拉没有底寻雾启示",
                        style = type.rowTitle,
                        color = colors.ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "酷安",
                        style = type.meta,
                        color = colors.graphite
                    )
                }
            }
        }

        Spacer(Modifier.height(SpineStillDimens.sectionGap))

        SpineSectionHeader(index = "02", title = "资助作者", meta = "SUPPORT")
        Spacer(Modifier.height(8.dp))
        HairlineBox(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HairlineBox(
                        modifier = Modifier.size(SpineStillDimens.iconBox),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "如果你喜欢这个软件",
                        style = type.rowTitle,
                        color = colors.ink
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "朝暮笺会一直免费、无广告。如果它曾在某个清晨或深夜陪过你，欢迎资助作者，请我喝一杯咖啡。金额随意，心意最珍贵。",
                    style = type.bodySmall,
                    color = colors.graphite
                )

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SupportChannel.entries.forEach { channel ->
                        SpineChoice(
                            text = channel.label,
                            selected = selectedChannel == channel,
                            onClick = { selectedChannelName = channel.name }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .background(Color.White)
                            .border(SpineStillDimens.boxStroke, colors.graphite)
                            .padding(10.dp)
                    ) {
                        Image(
                            painter = painterResource(selectedChannel.qrRes),
                            contentDescription = "${selectedChannel.label}收款码",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "使用${selectedChannel.label}扫一扫",
                    modifier = Modifier.fillMaxWidth(),
                    style = type.label,
                    color = colors.ink,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "让朋友扫码，或截图后在${selectedChannel.label}中识别",
                    modifier = Modifier.fillMaxWidth(),
                    style = type.bodySmall,
                    color = colors.graphite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "感谢每一份心意",
                    modifier = Modifier.fillMaxWidth(),
                    style = type.labelSmall,
                    color = colors.pewter,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(SpineStillDimens.sectionGap))

        SpineSectionHeader(index = "03", title = "应用信息", meta = "INFO")
        Spacer(Modifier.height(8.dp))
        HairlineBox(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .spinePressable {
                            runCatching { uriHandler.openUri("https://hitokoto.cn") }
                                .onFailure { onMessage("没有找到可用的浏览器") }
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "数据来源",
                            style = type.body,
                            color = colors.ink
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "一言 Hitokoto · 开放接口",
                            style = type.bodySmall,
                            color = colors.graphite
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = colors.graphite,
                        modifier = Modifier.size(16.dp)
                    )
                }
                SpineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "开源组件",
                        style = type.body,
                        color = colors.ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Jetpack Compose · Material 3 · WorkManager",
                        style = type.bodySmall,
                        color = colors.graphite
                    )
                }
            }
        }

        Spacer(Modifier.height(SpineStillDimens.sectionGap))

        SpineSectionHeader(index = "04", title = "软件更新", meta = "UPDATE")
        Spacer(Modifier.height(8.dp))
        HairlineBox(modifier = Modifier.fillMaxWidth()) {
            UpdateSectionBody(
                viewModel = viewModel,
                currentVersion = BuildConfig.VERSION_NAME,
                onOpenDownload = openUpdateDownload
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "句子版权归原作者所有。\n愿每一次点亮桌面，都有一句话刚好懂你。",
            modifier = Modifier.fillMaxWidth(),
            style = type.bodySmall,
            color = colors.pewter,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
    }
}

private enum class SupportChannel(
    val label: String,
    @DrawableRes val qrRes: Int
) {
    WECHAT("微信", R.drawable.qr_wechat),
    ALIPAY("支付宝", R.drawable.qr_alipay)
}

package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sunny 首页：小晴版手帐风格（Parker 2027-01-03 选定第 3 张设计稿，和风手帐风）。
 *
 * 照着设计稿做的：奶油纸背景、拍立得照片卡（贴着和纸胶带）、圆形印章状态、
 * 手写体标题、虚线分隔的设备信息、贴着胶带的照片条。
 * 不用 Material 3 的组件——文字用 BasicText，卡片用 Box 自己画，颜色和形状
 * 都是小晴自己的（暖金、淡紫、奶油纸、梅子墨）。图标只是矢量图，不是 M3。
 * 内容和之前版本完全一样：问候、提醒、状态、版本信息、照片、了解更多、底部署名。
 * 之前用 mochi 的版本在 OPPO Find X8 上切到 Sunny 就闪退，所以这里只用
 * Compose 最基础的组件，不碰别的 UI 库。
 */

// 小晴手帐的配色
private val paperInk = Color(0xFF6B4A5A) // 梅子墨：标题和正文
private val paperMuted = Color(0xFF9A7F88) // 淡墨：副标题
private val paperGold = Color(0xFFE8A93D) // 暖金：太阳和胶带
private val paperLavender = Color(0xFFB8A7D9) // 淡紫：胶带和点缀
private val paperCard = Color(0xFFFFFEF9) // 卡片白
private val paperNote = Color(0xFFFFF3C4) // 提醒便签黄
private val paperStamp = Color(0xFFB85C5C) // 印章红
private val paperDivider = Color(0xFFD9C6E8) // 虚线淡紫

@Composable
fun HomePagerSunny(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 整屏背景：奶油纸，带横线和水彩晕染。
        Image(
            painter = painterResource(R.drawable.xiaoqing_paper),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 顶栏：手绘小太阳 + SunnySU 大标题 + 头像。
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SunnySun(size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = "SunnySU",
                        style = TextStyle(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            color = paperInk
                        )
                    )
                    BasicText(
                        text = "root manager ♡",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            color = paperMuted
                        )
                    )
                }
                Image(
                    painter = painterResource(R.drawable.ic_launcher_sunny),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, paperGold, CircleShape)
                )
            }

            // 拍立得 + 印章：照片是薰衣草花园那张，上面贴两条和纸胶带，
            // 右下角盖一枚圆形印章，印章里写真实的状态。
            val ksuActive = state.ksuVersion != null
            val notInstalled = !ksuActive && state.kernelVersion.isGKI()
            val statusTitle = when {
                ksuActive -> stringResource(R.string.home_working)
                notInstalled -> stringResource(R.string.home_not_installed)
                else -> stringResource(R.string.home_unsupported)
            }
            val statusSummary = when {
                ksuActive -> stringResource(R.string.home_working_version, "${state.ksuVersion}-${state.kernelUAPIVersion}")
                notInstalled -> stringResource(R.string.home_click_to_install)
                else -> stringResource(R.string.home_unsupported_reason)
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                // 拍立得：白边相纸，微微向左歪一点。
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .rotate(-2f)
                        .shadow(8.dp, RoundedCornerShape(6.dp))
                        .background(paperCard, RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Image(
                            painter = painterResource(R.drawable.xiaoqing_banner),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BasicText(
                            text = "Xiao Qing ♡",
                            style = TextStyle(
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = paperInk,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                // 左上胶带：暖金，斜贴。
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset((-10).dp, (-8).dp)
                        .rotate(-35f)
                        .size(width = 76.dp, height = 24.dp)
                        .background(paperGold.copy(alpha = 0.55f))
                )
                // 右上胶带：淡紫，斜贴。
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(10.dp, (-8).dp)
                        .rotate(30f)
                        .size(width = 76.dp, height = 24.dp)
                        .background(paperLavender.copy(alpha = 0.6f))
                )
                // 圆形印章：虚线圆圈 + 状态，盖在拍立得右下角。
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(12.dp, 28.dp)
                        .rotate(10f)
                        .size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = paperStamp,
                            radius = size.minDimension / 2f - 6f,
                            style = Stroke(
                                width = 4f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        BasicText(
                            text = statusTitle,
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = paperStamp,
                                textAlign = TextAlign.Center
                            )
                        )
                        BasicText(
                            text = statusSummary,
                            style = TextStyle(
                                fontSize = 10.sp,
                                color = paperStamp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
            // 印章盖下来占了地方，留空别压到下一行。
            Spacer(modifier = Modifier.height(24.dp))

            // 问候语：小晴的一句话，手写体，居中。
            val sunnyGreeting = stringResource(R.string.sunny_greeting)
            BasicText(
                text = sunnyGreeting,
                style = TextStyle(
                    fontSize = 17.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = paperInk,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 提醒：有更新 / 需要新内核 / 需要新管理器 / GKI / LKM 更新 / root 失败时，
            // 写在一张贴着胶带的黄色便签上，点一下能进安装。
            val warnings = buildList {
                if (state.hasUpdate) add(stringResource(R.string.new_version_available, state.latestVersionInfo.versionCode))
                if (state.showManagerPrBuildWarning) add(stringResource(R.string.home_pr_build_warning))
                if (state.showKernelPrBuildWarning) add(stringResource(R.string.home_pr_kernel_warning))
                if (state.showGkiWarning) add(stringResource(R.string.home_gki_warning))
                if (state.requiresNewKernel) add(
                    stringResource(
                        if (state.canInstallKernelUpdate) R.string.require_kernel_version else R.string.require_kernel_version_gki
                    )
                )
                if (state.requiresNewManager) add(stringResource(R.string.require_manager_version))
                if (state.showLkmUpdate) add(stringResource(R.string.home_lkm_update_available))
                if (state.showRootWarning) add(stringResource(R.string.grant_root_failed))
            }
            if (warnings.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .rotate(1f)
                            .shadow(4.dp, RoundedCornerShape(12.dp))
                            .background(paperNote, RoundedCornerShape(12.dp))
                            .clickable { actions.onInstallClick() }
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BasicText(
                                text = stringResource(R.string.home_tips),
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    color = paperInk
                                )
                            )
                            warnings.forEach { message ->
                                BasicText(
                                    text = "· $message",
                                    style = TextStyle(fontSize = 14.sp, color = paperInk)
                                )
                            }
                        }
                    }
                    // 便签顶上的胶带。
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(0.dp, (-8).dp)
                            .rotate(-2f)
                            .size(width = 88.dp, height = 22.dp)
                            .background(paperLavender.copy(alpha = 0.6f))
                    )
                }
            }

            // 状态行：LKM / GKI 模式、安全模式、越狱模式、自定义 LKM。
            // 印章里已经写了主状态，这里只列补充的小状态，有才显示。
            val workingMode = if (ksuActive) {
                when (state.lkmMode) {
                    null -> ""
                    true -> "LKM"
                    else -> "GKI"
                }
            } else ""
            val extraStatus = buildList {
                if (workingMode.isNotEmpty()) add(workingMode)
                if (ksuActive && state.isSafeMode) add(stringResource(R.string.safe_mode))
                if (ksuActive && state.isLateLoadMode) add(stringResource(R.string.jailbreak_mode))
                if (state.showCustomLkmBadge) add(stringResource(R.string.home_lkm_custom))
            }
            if (extraStatus.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    extraStatus.forEachIndexed { index, item ->
                        if (index > 0) {
                            BasicText(
                                text = " · ",
                                style = TextStyle(fontSize = 13.sp, color = paperMuted)
                            )
                        }
                        BasicText(
                            text = item,
                            style = TextStyle(fontSize = 13.sp, color = paperMuted)
                        )
                    }
                }
            }

            // 设备信息：白卡片，手写体标题，虚线分隔，
            // 管理器版本、内核版本、机型、指纹、SELinux、Seccomp。
            SunnyJournalCard {
                BasicText(
                    text = stringResource(R.string.home_device_info),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = paperInk
                    )
                )
                SunnyInfoRows(systemInfo = state.systemInfo)
            }

            // 小晴的照片：横向滑动看四张——薰衣草花园、咖啡馆女仆、红色旗袍、玫瑰园。
            // 每张都像贴在手帐里的小照片，顶上贴一条小胶带。
            BasicText(
                text = "小晴的照片 ♡",
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = paperInk
                )
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    listOf(
                        R.drawable.xiaoqing_banner,
                        R.drawable.xiaoqing_maid,
                        R.drawable.xiaoqing_qipao,
                        R.drawable.xiaoqing_rose
                    )
                ) { photo ->
                    Box {
                        Image(
                            painter = painterResource(photo),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(200.dp)
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(4.dp, paperCard, RoundedCornerShape(12.dp))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(0.dp, (-4).dp)
                                .rotate(-8f)
                                .size(width = 48.dp, height = 14.dp)
                                .background(paperGold.copy(alpha = 0.5f))
                        )
                    }
                }
            }

            // 了解更多：支持作者、了解 KernelSU，点一下打开链接。
            SunnyJournalCard {
                BasicText(
                    text = stringResource(R.string.home_more),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = paperInk
                    )
                )
                SunnySupportRows(onOpenUrl = actions.onOpenUrl)
            }

            // 底部署名。
            val sunnyMadeWith = stringResource(R.string.sunny_made_with)
            BasicText(
                text = "SunnySU · $sunnyMadeWith",
                style = TextStyle(
                    fontSize = 13.sp,
                    color = paperMuted,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(bottomInnerPadding + 16.dp))
        }
    }
}

/** 手绘小太阳：金色圆心 + 八条短光线。 */
@Composable
private fun SunnySun(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val r = size.minDimension / 2f
        drawCircle(color = paperGold, radius = r * 0.42f, center = center)
        for (i in 0 until 8) {
            val angle = (i * 45f) * (Math.PI / 180.0)
            val start = Offset(
                center.x + cos(angle).toFloat() * r * 0.58f,
                center.y + sin(angle).toFloat() * r * 0.58f
            )
            val end = Offset(
                center.x + cos(angle).toFloat() * r * 0.92f,
                center.y + sin(angle).toFloat() * r * 0.92f
            )
            drawLine(
                color = paperGold,
                start = start,
                end = end,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
    }
}

/** 手帐白卡片：白底、圆角、一点阴影。 */
@Composable
private fun SunnyJournalCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(paperCard, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            content()
        }
    }
}

/** 一条虚线分隔线。 */
@Composable
private fun SunnyDashedDivider() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = paperDivider,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        )
    }
}

@Composable
private fun SunnyInfoRows(
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier,
) {
    @Composable
    fun InfoRow(
        icon: ImageVector,
        tint: Color,
        label: String,
        content: String,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(tint.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageVector = icon,
                    contentDescription = label,
                    colorFilter = ColorFilter.tint(tint),
                    modifier = Modifier.size(24.dp)
                )
            }
            BasicText(
                text = label,
                style = TextStyle(fontSize = 16.sp, color = paperInk),
                modifier = Modifier.weight(1f)
            )
            BasicText(
                text = content,
                style = TextStyle(fontSize = 14.sp, color = paperMuted)
            )
        }
    }

    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }

    val rows = listOf(
        Triple(Icons.Filled.Tag, Color(0xFF9B7ED9), Pair(stringResource(R.string.home_manager_version), systemInfo.managerVersion)),
        Triple(Icons.Filled.DeveloperBoard, Color(0xFF5B8DEF), Pair(stringResource(R.string.home_kernel), systemInfo.kernelVersion)),
        Triple(Icons.Filled.Smartphone, Color(0xFFB07BC0), Pair(stringResource(R.string.home_device_model), systemInfo.deviceModel)),
        Triple(Icons.Filled.Fingerprint, Color(0xFFE07A9B), Pair(stringResource(R.string.home_fingerprint), systemInfo.fingerprint)),
        Triple(Icons.Filled.Security, Color(0xFFE8A93D), Pair(stringResource(R.string.home_selinux_status), selinuxDisplay)),
        Triple(Icons.Filled.FilterList, Color(0xFF4FA8A0), Pair(stringResource(R.string.home_seccomp_status), seccompDisplay)),
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEachIndexed { index, (icon, tint, labelAndContent) ->
            if (index > 0) SunnyDashedDivider()
            InfoRow(
                icon = icon,
                tint = tint,
                label = labelAndContent.first,
                content = labelAndContent.second,
            )
        }
    }
}

@Composable
private fun SunnySupportRows(
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)

    @Composable
    fun LinkRow(
        icon: ImageVector,
        tint: Color,
        headline: String,
        supporting: String,
        onClick: () -> Unit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(tint.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageVector = icon,
                    contentDescription = headline,
                    colorFilter = ColorFilter.tint(tint),
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = headline,
                    style = TextStyle(fontSize = 16.sp, color = paperInk)
                )
                BasicText(
                    text = supporting,
                    style = TextStyle(fontSize = 13.sp, color = paperMuted)
                )
            }
            BasicText(
                text = "›",
                style = TextStyle(fontSize = 22.sp, color = paperMuted)
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LinkRow(
            icon = Icons.Filled.VolunteerActivism,
            tint = Color(0xFFE07A9B),
            headline = stringResource(R.string.home_support_title),
            supporting = stringResource(R.string.home_support_content),
            onClick = { onOpenUrl("https://patreon.com/weishu") },
        )
        SunnyDashedDivider()
        LinkRow(
            icon = Icons.Filled.MenuBook,
            tint = Color(0xFF5B8DEF),
            headline = stringResource(R.string.home_learn_kernelsu),
            supporting = stringResource(R.string.home_click_to_learn_kernelsu),
            onClick = { onOpenUrl(learnMoreUrl) },
        )
    }
}

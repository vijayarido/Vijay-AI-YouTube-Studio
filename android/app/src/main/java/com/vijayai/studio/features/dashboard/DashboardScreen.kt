package com.vijayai.studio.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vijayai.studio.R
import com.vijayai.studio.core.ai.ProviderCatalog
import com.vijayai.studio.core.ai.ProviderId
import com.vijayai.studio.core.designsystem.Bg
import com.vijayai.studio.core.designsystem.ErrorRed
import com.vijayai.studio.core.designsystem.Gold
import com.vijayai.studio.core.designsystem.GoldContainer
import com.vijayai.studio.core.designsystem.SurfaceDark
import com.vijayai.studio.core.designsystem.SurfaceRaised
import com.vijayai.studio.core.designsystem.TextMuted
import com.vijayai.studio.core.designsystem.TextPrimary
import com.vijayai.studio.core.settings.SettingsSnapshot

private data class TabItem(
    val index: Int,
    val labelRes: Int,
    val icon: ImageVector
)

private val tabs = listOf(
    TabItem(0, R.string.tab_home, Icons.Filled.Home),
    TabItem(1, R.string.tab_discover, Icons.Filled.Search),
    TabItem(2, R.string.tab_create, Icons.Filled.Add),
    TabItem(3, R.string.tab_library, Icons.Filled.List),
    TabItem(4, R.string.tab_analytics, Icons.Filled.Star)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    snapshot: SettingsSnapshot,
    onOpenAi: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Bg,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.dashboard_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Bg,
                    titleContentColor = Gold,
                    actionIconContentColor = Gold
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.index,
                        onClick = { selectedTab = tab.index },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(tab.labelRes),
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            selectedTextColor = Gold,
                            indicatorColor = GoldContainer,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> HomeTab(snapshot = snapshot, onOpenAi = onOpenAi)
                1 -> LockedTab(
                    titleRes = R.string.tab_discover,
                    phase = 3,
                    descriptionRes = R.string.discover_desc
                )
                2 -> LockedTab(
                    titleRes = R.string.tab_create,
                    phase = 4,
                    descriptionRes = R.string.create_desc
                )
                3 -> LockedTab(
                    titleRes = R.string.tab_library,
                    phase = 6,
                    descriptionRes = R.string.library_desc
                )
                else -> LockedTab(
                    titleRes = R.string.tab_analytics,
                    phase = 6,
                    descriptionRes = R.string.analytics_desc
                )
            }
        }
    }
}

@Composable
private fun HomeTab(
    snapshot: SettingsSnapshot,
    onOpenAi: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Channel card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.channel_title),
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(
                        Modifier
                            .size(8.dp)
                            .background(TextMuted, CircleShape)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.channel_not_connected),
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.channel_phase_note),
                    color = TextMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatColumn(R.string.stat_subscribers, Modifier.weight(1f))
                    StatColumn(R.string.stat_views, Modifier.weight(1f))
                    StatColumn(R.string.stat_videos, Modifier.weight(1f))
                }
            }
        }

        // AI provider card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.dash_ai_title),
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    if (snapshot.hasUsableAi) {
                        val preset = ProviderCatalog.presetFor(ProviderId.fromKey(snapshot.providerId))
                        Text(
                            text = stringResource(R.string.dash_ai_ready, preset.displayName, snapshot.model),
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.dash_ai_not_ready),
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
                OutlinedButton(onClick = onOpenAi) {
                    Text(
                        text = stringResource(R.string.dash_ai_setup),
                        color = Gold
                    )
                }
            }
        }

        // Today's plan
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.today_plan),
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.today_plan_empty),
                    color = TextMuted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Bg,
                        disabledContainerColor = SurfaceRaised,
                        disabledContentColor = TextMuted
                    )
                ) {
                    Text(
                        text = stringResource(R.string.start_automation),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.start_blocked_channel),
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }
        }

        // Recent videos
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.recent_title),
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.recent_empty),
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatColumn(labelRes: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "—",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(labelRes),
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun LockedTab(titleRes: Int, phase: Int, descriptionRes: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(titleRes),
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.locked_phase, phase),
            color = Gold,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(descriptionRes),
            color = TextMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

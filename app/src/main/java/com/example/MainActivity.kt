package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.PortalTab
import com.example.ui.components.PortalHeader
import com.example.ui.screens.AiMentorScreen
import com.example.ui.screens.InorganicLabScreen
import com.example.ui.screens.OrganicLabScreen
import com.example.ui.screens.PhysicalLabScreen
import com.example.ui.theme.ChemistryPortalTheme
import com.example.ui.theme.RoyalBlue
import com.example.viewmodel.ChemistryViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge and render Compose UI
        enableEdgeToEdge()
        setContent {
            val viewModel: ChemistryViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            ChemistryPortalTheme(darkTheme = isDarkMode) {
                ChemistryPortalApp(viewModel = viewModel, isDarkMode = isDarkMode)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChemistryPortalApp(
    viewModel: ChemistryViewModel,
    isDarkMode: Boolean
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val languageMode by viewModel.languageMode.collectAsStateWithLifecycle()
    val mentorState by viewModel.mentorState.collectAsStateWithLifecycle()
    val organicState by viewModel.organicState.collectAsStateWithLifecycle()
    val inorganicState by viewModel.inorganicState.collectAsStateWithLifecycle()
    val physicalState by viewModel.physicalState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showToast: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = selectedTab != PortalTab.AI_MENTOR) {
        viewModel.selectTab(PortalTab.AI_MENTOR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactMobile = maxWidth < 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PortalHeader(
                        isDarkMode = isDarkMode,
                        languageMode = languageMode,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onToggleLanguage = viewModel::toggleLanguageMode
                    )
                    if (!isCompactMobile) {
                        PrimaryTabRow(
                            selectedTabIndex = selectedTab.ordinal,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = RoyalBlue
                        ) {
                            PortalTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                Tab(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = tab.title,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("top_tab_${tab.name}")
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (isCompactMobile) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 4.dp
                    ) {
                        PortalTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.name}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp)
                ) {
                    when (selectedTab) {
                        PortalTab.AI_MENTOR -> AiMentorScreen(
                            state = mentorState,
                            languageMode = languageMode,
                            isDarkMode = isDarkMode,
                            onSelectClass = viewModel::selectClassLevel,
                            onSelectChapter = viewModel::selectChapter,
                            onSendMessage = viewModel::sendMentorMessage,
                            onClearChat = viewModel::clearChat,
                            onDismissError = viewModel::clearMentorError,
                            onShowToast = showToast
                        )
                        PortalTab.ORGANIC_LAB -> OrganicLabScreen(
                            uiState = organicState,
                            languageMode = languageMode,
                            isDarkMode = isDarkMode,
                            onSelectPreset = viewModel::selectOrganicPreset,
                            onPredictCustom = viewModel::predictCustomOrganicReaction,
                            onShowToast = showToast
                        )
                        PortalTab.INORGANIC_LAB -> InorganicLabScreen(
                            uiState = inorganicState,
                            languageMode = languageMode,
                            isDarkMode = isDarkMode,
                            onSelectPreset = viewModel::selectInorganicPreset,
                            onAnalyzeCustom = viewModel::analyzeCustomInorganicSpecies,
                            onShowToast = showToast
                        )
                        PortalTab.PHYSICAL_LAB -> PhysicalLabScreen(
                            uiState = physicalState,
                            languageMode = languageMode,
                            isDarkMode = isDarkMode,
                            onSelectPreset = viewModel::selectPhysicalPreset,
                            onSolveCustomNumerical = viewModel::solveCustomPhysicalNumerical,
                            onComputeKinetics = viewModel::solveKineticsLocally,
                            onComputeMolarity = viewModel::solveMolarityLocally,
                            onComputePh = viewModel::solvePhLocally,
                            onShowToast = showToast
                        )
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: PortalTab, selected: Boolean): ImageVector = when (tab) {
    PortalTab.AI_MENTOR -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    PortalTab.ORGANIC_LAB -> if (selected) Icons.Filled.Biotech else Icons.Outlined.Biotech
    PortalTab.INORGANIC_LAB -> if (selected) Icons.Filled.Hub else Icons.Outlined.Hub
    PortalTab.PHYSICAL_LAB -> if (selected) Icons.Filled.Calculate else Icons.Outlined.Calculate
}

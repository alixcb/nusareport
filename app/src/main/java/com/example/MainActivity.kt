package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.NewsCategory
import com.example.notifications.NewsNotificationHelper
import com.example.ui.components.NusaReportTopBar
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VideoScreen
import com.example.ui.theme.NusaReportTheme
import com.example.ui.viewmodel.NewsViewModel

enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    VIDEO("video", "Video", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    CATEGORIES("categories", "Kategori", Icons.Filled.GridView, Icons.Outlined.GridView),
    SAVED("saved", "Tersimpan", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    MENU("menu", "Menu", Icons.Filled.Menu, Icons.Outlined.Menu)
}

class MainActivity : ComponentActivity() {
    private var pendingArticleIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingArticleIdState.value = intent?.getStringExtra(NewsNotificationHelper.EXTRA_ARTICLE_ID)

        setContent {
            val viewModel: NewsViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val pendingArticleId by pendingArticleIdState

            NusaReportTheme(
                darkTheme = settings.darkMode,
                preset = settings.brandPreset
            ) {
                NusaReportApp(
                    viewModel = viewModel,
                    deepLinkArticleId = pendingArticleId,
                    onConsumeDeepLink = { pendingArticleIdState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NewsNotificationHelper.EXTRA_ARTICLE_ID)?.let { articleId ->
            pendingArticleIdState.value = articleId
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NusaReportApp(
    viewModel: NewsViewModel,
    deepLinkArticleId: String? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val savedArticles by viewModel.savedArticles.collectAsStateWithLifecycle()
    val savedArticleIds by viewModel.savedArticleIds.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeArticleId by remember { mutableStateOf<String?>(null) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var showAlertsSheet by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember {
        mutableStateOf(NewsNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            viewModel.setBreakingAlerts(true)
            viewModel.showStatusMessage("Notifikasi berita terbaru aktif")
        } else {
            viewModel.showStatusMessage("Izin notifikasi ditolak")
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = true
        }
    }

    LaunchedEffect(deepLinkArticleId) {
        if (!deepLinkArticleId.isNullOrBlank()) {
            activeArticleId = deepLinkArticleId
            onConsumeDeepLink()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearStatusMessage()
    }

    val activeArticle = activeArticleId?.let { viewModel.findArticleById(it) }

    when {
        activeArticle != null -> {
            val related = uiState.articles.filter { it.id != activeArticle.id }.take(3)
            ArticleDetailScreen(
                article = activeArticle,
                relatedArticles = related,
                isBookmarked = activeArticle.id in savedArticleIds,
                isLiked = activeArticle.id in uiState.likedArticleIds,
                fontScale = settings.fontScale,
                savedArticleIds = savedArticleIds,
                onBack = { activeArticleId = null },
                onToggleBookmark = viewModel::toggleBookmark,
                onToggleLike = viewModel::toggleLike,
                onAdjustFontScale = viewModel::setFontScale,
                onRelatedClick = { activeArticleId = it.id }
            )
        }

        isSearchOpen -> {
            SearchScreen(
                query = uiState.searchQuery,
                results = uiState.searchResults,
                isSearching = uiState.isSearching,
                savedArticleIds = savedArticleIds,
                onQueryChange = viewModel::updateSearchQuery,
                onBack = { isSearchOpen = false },
                onArticleClick = {
                    isSearchOpen = false
                    activeArticleId = it.id
                },
                onToggleBookmark = viewModel::toggleBookmark
            )
        }

        else -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        NusaReportTopBar(
                            alertCount = uiState.breakingAlerts.size,
                            onSearchClick = { isSearchOpen = true },
                            onNotificationsClick = { showAlertsSheet = true },
                            onLogoClick = {
                                currentTab = MainTab.HOME
                                viewModel.selectCategory(NewsCategory.TERKINI)
                            }
                        )
                    },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = tab == currentTab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = tab == currentTab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("rail_nav_${tab.route}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        articles = viewModel.getFilteredArticles(uiState),
                                        allArticles = uiState.articles,
                                        selectedCategory = uiState.selectedCategory,
                                        selectedRegionFilter = uiState.selectedRegionFilter,
                                        sourceStatus = uiState.sourceStatus,
                                        isRefreshing = uiState.isRefreshing,
                                        savedArticleIds = savedArticleIds,
                                        onSelectCategory = viewModel::selectCategory,
                                        onClearRegionFilter = { viewModel.selectRegionFilter(null) },
                                        onRefresh = { viewModel.refreshNews(showFeedback = true) },
                                        onArticleClick = { activeArticleId = it.id },
                                        onToggleBookmark = viewModel::toggleBookmark
                                    )
                                }

                                MainTab.VIDEO -> {
                                    VideoScreen(
                                        videos = uiState.videos,
                                        selectedChannel = uiState.selectedVideoChannel,
                                        onSelectChannel = viewModel::selectVideoChannel
                                    )
                                }

                                MainTab.CATEGORIES -> {
                                    CategoryScreen(
                                        regionalChannels = uiState.regionalChannels,
                                        onSelectCategory = { cat ->
                                            viewModel.selectCategory(cat)
                                            currentTab = MainTab.HOME
                                        },
                                        onSelectRegion = { region ->
                                            viewModel.selectRegionFilter(region)
                                            currentTab = MainTab.HOME
                                        }
                                    )
                                }

                                MainTab.SAVED -> {
                                    SavedScreen(
                                        savedArticles = savedArticles,
                                        onArticleClick = { activeArticleId = it.id },
                                        onRemoveBookmark = viewModel::removeBookmark,
                                        onExploreClick = { currentTab = MainTab.HOME }
                                    )
                                }

                                MainTab.MENU -> {
                                    MenuScreen(
                                        settings = settings,
                                        hasNotificationPermission = hasNotificationPermission,
                                        onRequestNotificationPermission = requestNotificationPermission,
                                        onToggleDarkMode = viewModel::setDarkMode,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onSelectBrandPreset = viewModel::setBrandPreset,
                                        onToggleBreakingAlerts = viewModel::setBreakingAlerts,
                                        onCheckNewArticlesNow = viewModel::checkForNewArticlesNow,
                                        onSendTestNotification = viewModel::sendTestNotification
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAlertsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAlertsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Breaking News & Notifikasi",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Kabar terbaru dari redaksi nusareport.com",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                uiState.breakingAlerts.forEachIndexed { idx, alert ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAlertsSheet = false
                                activeArticleId = alert.articleId
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = alert.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "• ${alert.timeAgo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = alert.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (idx < uiState.breakingAlerts.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

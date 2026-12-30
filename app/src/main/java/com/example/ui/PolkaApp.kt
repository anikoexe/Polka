package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiLibraryService
import com.example.data.CoverSearchService
import com.example.data.CustomizationPrefs
import com.example.data.LibraryItem
import com.example.data.NavBarStyle
import com.example.data.PolkaRepository
import com.example.data.PreferencesRepository
import com.example.data.ShelfTheme
import com.example.data.UiState
import com.example.ui.components.Book3DPreviewDialog
import com.example.ui.components.BookOpenTransitionOverlay
import com.example.ui.screens.HomeOverviewScreen
import com.example.ui.screens.ItemEditorScreen
import com.example.ui.screens.LibraryShelfScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.PolkaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class MainTab(
    val labelRu: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Главная", Icons.Filled.Home, Icons.Outlined.Home),
    LIBRARY("Библиотека", Icons.AutoMirrored.Filled.LibraryBooks, Icons.AutoMirrored.Outlined.LibraryBooks),
    STATS("Статистика", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    PROFILE("Профиль", Icons.Filled.Person, Icons.Outlined.Person)
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class Editor(val item: LibraryItem) : OverlayRoute
    data object Scanner : OverlayRoute
    data class OpeningBook(val item: LibraryItem) : OverlayRoute
    data class Reader(val item: LibraryItem) : OverlayRoute
}

@Composable
fun PolkaAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        PolkaTheme(shelfTheme = ShelfTheme.CELESTIAL) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val user = currentUser!!
        val uid = user.uid
        key(uid) {
            AuthenticatedPolkaApp(
                uid = uid,
                userEmail = user.email,
                displayName = user.displayName ?: "Читатель"
            )
        }
    }
}

@Composable
private fun AuthenticatedPolkaApp(
    uid: String,
    userEmail: String?,
    displayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val vm: PolkaViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                PolkaViewModel(
                    repository = PolkaRepository(context.applicationContext),
                    prefsRepository = PreferencesRepository(context.applicationContext),
                    aiService = AiLibraryService(),
                    coverSearchService = CoverSearchService(),
                    initialDisplayName = displayName
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val itemsState by vm.itemsState.collectAsStateWithLifecycle()
    val bookmarksState by vm.bookmarksState.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val viewMode by vm.shelfViewMode.collectAsStateWithLifecycle()
    val readerPrefs by vm.readerPrefs.collectAsStateWithLifecycle()
    val customizationPrefs by vm.customizationPrefs.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val activeTheme = profile?.themeEnum ?: ShelfTheme.CELESTIAL
    val allBookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(MainTab.LIBRARY) }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var previewItem by remember { mutableStateOf<LibraryItem?>(null) }

    // Keep preview item in sync with live Firestore updates
    val livePreviewItem = previewItem?.let { p ->
        val all = (itemsState as? UiState.Success)?.data.orEmpty()
        all.firstOrNull { it.id == p.id } ?: p
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    PolkaTheme(shelfTheme = activeTheme, customizationPrefs = customizationPrefs) {
        val palette = LocalPolkaPalette.current

        Box(modifier = Modifier.fillMaxSize()) {
            when (val route = overlay) {
                is OverlayRoute.None -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 680.dp

                        Scaffold(
                            containerColor = palette.background,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                if (!useRail) {
                                    PolkaBottomBar(
                                        currentTab = currentTab,
                                        customization = customizationPrefs,
                                        onSelectTab = { currentTab = it }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(modifier = Modifier.fillMaxSize()) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = palette.navBarBg,
                                        contentColor = palette.navBarContent
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.labelRu
                                                    )
                                                },
                                                label = if (customizationPrefs.showNavLabels) {
                                                    { Text(tab.labelRu, fontSize = 11.sp) }
                                                } else null,
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = palette.navBarActive,
                                                    selectedTextColor = palette.navBarActive,
                                                    indicatorColor = palette.navBarActivePill,
                                                    unselectedIconColor = palette.navBarContent,
                                                    unselectedTextColor = palette.navBarContent
                                                )
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    val bottomPad = PaddingValues(bottom = innerPadding.calculateBottomPadding())
                                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                                        when (tab) {
                                            MainTab.HOME -> HomeOverviewScreen(
                                                itemsState = itemsState,
                                                bookmarksState = bookmarksState,
                                                profile = profile,
                                                onOpenCategory = { cat ->
                                                    vm.selectCategory(cat)
                                                    currentTab = MainTab.LIBRARY
                                                },
                                                onItemClick = { item -> previewItem = item },
                                                onScanClick = { overlay = OverlayRoute.Scanner },
                                                onLoadStarters = { vm.loadStarterCollection() },
                                                contentBottomPadding = bottomPad
                                            )
                                            MainTab.LIBRARY -> LibraryShelfScreen(
                                                itemsState = itemsState,
                                                selectedCategory = selectedCategory,
                                                searchQuery = searchQuery,
                                                viewMode = viewMode,
                                                onSelectCategory = vm::selectCategory,
                                                onSearchQueryChange = vm::updateSearchQuery,
                                                onToggleViewMode = vm::toggleShelfViewMode,
                                                onItemClick = { item -> previewItem = item },
                                                onAddClick = {
                                                    overlay = OverlayRoute.Editor(
                                                        LibraryItem(category = selectedCategory.name)
                                                    )
                                                },
                                                onScanClick = { overlay = OverlayRoute.Scanner },
                                                onLoadStarters = { vm.loadStarterCollection() },
                                                onReorderItems = { orderedIds -> vm.reorderItems(orderedIds) },
                                                contentBottomPadding = bottomPad
                                            )
                                            MainTab.STATS -> StatsScreen(
                                                itemsState = itemsState,
                                                bookmarksState = bookmarksState,
                                                onItemClick = { item -> previewItem = item },
                                                contentBottomPadding = bottomPad
                                            )
                                            MainTab.PROFILE -> ProfileScreen(
                                                userEmail = userEmail,
                                                profile = profile,
                                                currentTheme = activeTheme,
                                                customizationPrefs = customizationPrefs,
                                                bookmarksState = bookmarksState,
                                                onSelectTheme = vm::updateShelfTheme,
                                                onUpdateCustomization = vm::updateCustomizationPrefs,
                                                onChangeGoal = vm::updateReadingGoal,
                                                onDeleteBookmark = vm::deleteBookmark,
                                                onLoadStarters = { vm.loadStarterCollection() },
                                                onSignOut = {
                                                    signOutUser(credentialManager, scope)
                                                },
                                                contentBottomPadding = bottomPad
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3D interactive preview modal (video 00:02!)
                    livePreviewItem?.let { item ->
                        Book3DPreviewDialog(
                            item = item,
                            onDismiss = { previewItem = null },
                            onStatusChange = { st -> vm.quickUpdateStatus(item.id, st) },
                            onToggleFeatured = {
                                vm.quickToggleFeatured(item.id, !item.featuredOnShelf)
                            },
                            onOpenReader = {
                                previewItem = null
                                overlay = OverlayRoute.OpeningBook(item)
                            },
                            onEdit = {
                                previewItem = null
                                overlay = OverlayRoute.Editor(item)
                            }
                        )
                    }
                }

                is OverlayRoute.Editor -> {
                    ItemEditorScreen(
                        initialItem = route.item,
                        bookmarks = allBookmarks,
                        aiState = aiState,
                        onBack = {
                            vm.clearAiState()
                            overlay = OverlayRoute.None
                        },
                        onSave = { updated ->
                            vm.saveItem(updated) {
                                overlay = OverlayRoute.None
                            }
                        },
                        onDelete = { id ->
                            vm.deleteItem(id) {
                                overlay = OverlayRoute.None
                            }
                        },
                        onOpenReader = { item ->
                            overlay = OverlayRoute.OpeningBook(item)
                        },
                        onEnrichMetadata = vm::enrichMetadata,
                        onIdentifyCoverBitmap = vm::identifyCover,
                        onAddBookmark = vm::addBookmark,
                        onDeleteBookmark = vm::deleteBookmark
                    )
                }

                is OverlayRoute.Scanner -> {
                    ScannerScreen(
                        initialCategory = selectedCategory,
                        aiState = aiState,
                        onBack = {
                            vm.clearAiState()
                            overlay = OverlayRoute.None
                        },
                        onIdentifyCover = vm::identifyCover,
                        onScannedItemReady = { draft ->
                            overlay = OverlayRoute.Editor(draft)
                        }
                    )
                }

                is OverlayRoute.OpeningBook -> {
                    BookOpenTransitionOverlay(
                        item = route.item,
                        onAnimationFinished = {
                            overlay = OverlayRoute.Reader(route.item)
                        }
                    )
                }

                is OverlayRoute.Reader -> {
                    ReaderScreen(
                        item = route.item,
                        readerPrefs = readerPrefs,
                        aiState = aiState,
                        onBack = {
                            vm.clearAiState()
                            overlay = OverlayRoute.None
                        },
                        onUpdatePrefs = vm::updateReaderPrefs,
                        onAddBookmark = vm::addBookmark,
                        onGenerateCompanion = vm::generateReaderCompanion
                    )
                }
            }

            // Always render snackbar cleanly at TOP below status bar so sticky Save / bottom dock NEVER hides it!
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun PolkaBottomBar(
    currentTab: MainTab,
    customization: CustomizationPrefs,
    onSelectTab: (MainTab) -> Unit
) {
    val palette = LocalPolkaPalette.current
    val showLabels = customization.showNavLabels

    if (customization.navBarStyle == NavBarStyle.FLOATING_PILL) {
        // Ultra-sleek floating glassmorphic pill dock matching Polka aesthetics!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = palette.surface.copy(alpha = 0.90f),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = palette.accent.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(30.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(if (showLabels) 52.dp else 48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    if (selected) palette.accent.copy(alpha = 0.22f)
                                    else Color.Transparent
                                )
                                .clickable { onSelectTab(tab) }
                                .testTag("nav_tab_${tab.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.labelRu,
                                tint = if (selected) palette.accent else palette.onSurfaceMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            if (showLabels) {
                                Text(
                                    text = tab.labelRu,
                                    fontSize = 10.sp,
                                    color = if (selected) palette.accent else palette.onSurfaceMuted,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        val containerColor = when (customization.navBarStyle) {
            NavBarStyle.CREAM_CLASSIC -> Color(0xFFF5EDE0)
            NavBarStyle.DARK_OBSIDIAN -> Color(0xFF141112)
            NavBarStyle.THEME_GLASS -> palette.navBarBg
            NavBarStyle.FLOATING_PILL -> palette.surface
        }
        val activeColor = when (customization.navBarStyle) {
            NavBarStyle.CREAM_CLASSIC -> Color(0xFF7B232D)
            NavBarStyle.DARK_OBSIDIAN -> Color(0xFFE5BE6C)
            NavBarStyle.THEME_GLASS -> palette.navBarActive
            NavBarStyle.FLOATING_PILL -> palette.accent
        }
        val activePill = when (customization.navBarStyle) {
            NavBarStyle.CREAM_CLASSIC -> Color(0xFFEADBC7)
            NavBarStyle.DARK_OBSIDIAN -> Color(0xFF2B221B)
            NavBarStyle.THEME_GLASS -> palette.navBarActivePill
            NavBarStyle.FLOATING_PILL -> palette.accent.copy(alpha = 0.2f)
        }
        val inactiveColor = when (customization.navBarStyle) {
            NavBarStyle.CREAM_CLASSIC -> Color(0xFF5D4D42)
            NavBarStyle.DARK_OBSIDIAN -> Color(0xFFABA096)
            NavBarStyle.THEME_GLASS -> palette.navBarContent
            NavBarStyle.FLOATING_PILL -> palette.onSurfaceMuted
        }

        NavigationBar(
            containerColor = containerColor,
            contentColor = inactiveColor,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 8.dp
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.labelRu,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = if (showLabels) {
                        {
                            Text(
                                text = tab.labelRu,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    } else null,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = activeColor,
                        selectedTextColor = activeColor,
                        indicatorColor = activePill,
                        unselectedIconColor = inactiveColor,
                        unselectedTextColor = inactiveColor
                    ),
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                )
            }
        }
    }
}

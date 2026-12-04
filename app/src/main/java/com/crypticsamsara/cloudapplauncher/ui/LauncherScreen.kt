package com.crypticsamsara.cloudapplauncher.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crypticsamsara.cloudapplauncher.R
import com.crypticsamsara.cloudapplauncher.data.AppItem
import com.crypticsamsara.cloudapplauncher.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class LauncherTab {
    Home, AllApps, Settings
}

@Composable
fun LauncherScreen(viewModel: LauncherViewModel) {
    var selectedTab by remember { mutableStateOf(LauncherTab.Home) }
    val apps by viewModel.filteredApps.collectAsState()
    val allAppsRaw by viewModel.apps.collectAsState()
    val favoritePackages by viewModel.favoritePackages.collectAsState()
    val autoStartPackage by viewModel.autoStartPackage.collectAsState()
    val autoBootDelaySeconds by viewModel.autoBootDelaySeconds.collectAsState()
    val slotAssignments by viewModel.slotAssignments.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isWifiConnected by viewModel.isWifiConnected.collectAsState()
    val isBluetoothEnabled by viewModel.isBluetoothEnabled.collectAsState()
    val context = LocalContext.current

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var selectedAppForDialog by remember { mutableStateOf<AppItem?>(null) }
    var slotToEdit by remember { mutableStateOf<String?>(null) }
    var isChooserFlow by remember { mutableStateOf(false) }

    fun openSlotPicker(slotKey: String) {
        if (slotKey == "CHOOSER") {
            isChooserFlow = true
            slotToEdit = "CHOOSER"
        } else {
            isChooserFlow = false
            slotToEdit = slotKey
        }
    }

    fun finishSlotEdit() {
        if (isChooserFlow) {
            slotToEdit = "CHOOSER"
        } else {
            slotToEdit = null
            isChooserFlow = false
        }
    }

    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            currentTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now)
            currentDate = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
            kotlinx.coroutines.delay(1000)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xF21B1917),
                modifier = Modifier.width(280.dp)
            ) {
                CloudDrawerContent(
                    selectedTab = selectedTab,
                    onTabSelected = {
                        selectedTab = it
                        coroutineScope.launch { drawerState.close() }
                    },
                    currentTime = currentTime,
                    currentDate = currentDate
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Wallpaper
            Image(
                painter = painterResource(id = R.drawable.cloud_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Scrim Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x33001838),
                                Color(0x99000D22)
                            )
                        )
                    )
            )

            // Main Content Pane
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 72.dp, vertical = 48.dp)
            ) {
                Crossfade(targetState = selectedTab, label = "tabCrossfade") { tab ->
                    when (tab) {
                        LauncherTab.Home -> HomeView(
                            apps = allAppsRaw,
                            slotAssignments = slotAssignments,
                            autoStartPackage = autoStartPackage,
                            currentTime = currentTime,
                            currentDate = currentDate,
                            isWifiConnected = isWifiConnected,
                            isBluetoothEnabled = isBluetoothEnabled,
                            onLaunchTarget = { target ->
                                viewModel.launchPackageOrAction(target, context, onOpenAllApps = { selectedTab = LauncherTab.AllApps })
                            },
                            onOpenSlotPicker = { slotKey ->
                                openSlotPicker(slotKey)
                            },
                            onNavigateToAllApps = { selectedTab = LauncherTab.AllApps },
                            onNavigateToSettings = { selectedTab = LauncherTab.Settings },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onOpenWifiSettings = { viewModel.openWifiSettings(context) },
                            onOpenBluetoothSettings = { viewModel.openBluetoothSettings(context) }
                        )
                        LauncherTab.AllApps -> AllAppsView(
                            apps = apps,
                            autoStartPackage = autoStartPackage,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { query: String -> viewModel.updateSearchQuery(query) },
                            onAppClick = { app: AppItem -> viewModel.launchApp(app, context) },
                            onAppLongClick = { app: AppItem -> selectedAppForDialog = app },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                        LauncherTab.Settings -> FullLauncherSettingsView(
                            viewModel = viewModel,
                            apps = allAppsRaw,
                            favoritePackages = favoritePackages,
                            spotlightPackage = viewModel.spotlightPackage.collectAsState().value,
                            autoStartPackage = autoStartPackage,
                            autoBootDelaySeconds = autoBootDelaySeconds,
                            slotAssignments = slotAssignments,
                            onToggleFavorite = { pkg: String -> viewModel.toggleFavorite(pkg) },
                            onSetSpotlightApp = { pkg: String? -> viewModel.setSpotlightApp(pkg) },
                            onSelectAutoStartApp = { pkg: String? -> viewModel.setAutoStartApp(pkg) },
                            onSelectAutoBootDelay = { delay: Int -> viewModel.setAutoBootDelay(delay) },
                            onOpenSlotPicker = { slotKey: String -> slotToEdit = slotKey },
                            onResetSlots = { viewModel.resetAllSlotsToDefault() },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                }

                // Enhanced Slot Customization Picker Dialog (With Favorites Management)
                if (slotToEdit != null) {
                    if (slotToEdit == "CHOOSER") {
                        AlertDialog(
                            onDismissRequest = { slotToEdit = null },
                            containerColor = Color(0xFA1E293B),
                            titleContentColor = Color.White,
                            textContentColor = Color(0xFFCBD5E1),
                            title = { Text("Select Slot to Edit") },
                            text = {
                                val chooserListState = rememberLazyListState()
                                LazyColumn(
                                    state = chooserListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(360.dp)
                                        .pointerInput(Unit) {
                                            detectVerticalDragGestures { _, dragAmount ->
                                                coroutineScope.launch {
                                                    chooserListState.scrollBy(-dragAmount)
                                                }
                                            }
                                        },
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val slotsList = listOf(
                                        SlotKeys.SPOTLIGHT to "Spotlight Hero Card",
                                        SlotKeys.GRID_1 to "Grid Tile 1 (Files)",
                                        SlotKeys.GRID_2 to "Grid Tile 2 (CloudApp Launcher)",
                                        SlotKeys.GRID_3 to "Grid Tile 3 (Chrome)",
                                        SlotKeys.GRID_4 to "Grid Tile 4 (Drive)",
                                        SlotKeys.DOCK_1 to "Dock Slot 1 (Aptoide)",
                                        SlotKeys.DOCK_2 to "Dock Slot 2 (YouTube)",
                                        SlotKeys.DOCK_3 to "Dock Slot 3 (AnyDesk)",
                                        SlotKeys.DOCK_4 to "Dock Slot 4 (AutoStart)",
                                        SlotKeys.DOCK_5 to "Dock Slot 5 (Clock)",
                                        SlotKeys.DOCK_6 to "Dock Slot 6 (Skype)"
                                    )

                                    items(slotsList) { (key, label) ->
                                        val currentTarget = slotAssignments[key] ?: ""
                                        val targetApp = allAppsRaw.find { it.packageName == currentTarget }
                                        val currentDisplay = targetApp?.appName ?: currentTarget.ifEmpty { "Empty / Unassigned" }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0x22FFFFFF))
                                                .clickable { slotToEdit = key }
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text("Current: $currentDisplay", color = Color(0xFF38BDF8), fontSize = 12.sp)
                                            }
                                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFF38BDF8))
                                        }
                                    }
                                }
                            },
                            confirmButton = {},
                            dismissButton = {
                                TextButton(onClick = { slotToEdit = null }) {
                                    Text("Close", color = Color.LightGray)
                                }
                            }
                        )
                    } else {
                        val currentSlotKey = slotToEdit!!
                        val slotDef = viewModel.defaultSlots.find { it.key == currentSlotKey }
                        val currentTarget = slotAssignments[currentSlotKey] ?: slotDef?.defaultTarget ?: ""

                        val starredApps = allAppsRaw.filter { favoritePackages.contains(it.packageName) }
                        val otherApps = allAppsRaw.filter { !favoritePackages.contains(it.packageName) }

                        AlertDialog(
                            onDismissRequest = { slotToEdit = null },
                            containerColor = Color(0xFA1E293B),
                            titleContentColor = Color.White,
                            textContentColor = Color(0xFFCBD5E1),
                            title = { Text("Customize Slot: ${slotDef?.title ?: currentSlotKey}") },
                            text = {
                                val customizerListState = rememberLazyListState()
                                LazyColumn(
                                    state = customizerListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(380.dp)
                                        .pointerInput(Unit) {
                                            detectVerticalDragGestures { _, dragAmount ->
                                                coroutineScope.launch {
                                                    customizerListState.scrollBy(-dragAmount)
                                                }
                                            }
                                        },
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        Text("Quick Actions:", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0x33EF4444))
                                                .clickable {
                                                    viewModel.setSlotTarget(currentSlotKey, "")
                                                    slotToEdit = null
                                                }
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Clear / Unassign Slot", color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                                            Icon(Icons.Default.Clear, contentDescription = null, tint = Color(0xFFF87171))
                                        }
                                    }

                                    if (starredApps.isNotEmpty()) {
                                        item {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFEAB308), modifier = Modifier.size(18.dp))
                                                Text("Starred Favorites:", color = Color(0xFFEAB308), fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        items(starredApps, key = { "fav_${it.packageName}" }) { app ->
                                            val isSelected = currentTarget == app.packageName
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (isSelected) Color(0x5538BDF8) else Color(0x22FFFFFF))
                                                    .clickable {
                                                        viewModel.setSlotTarget(currentSlotKey, app.packageName)
                                                        slotToEdit = null
                                                    }
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    AsyncImage(model = app.icon, contentDescription = null, modifier = Modifier.size(32.dp))
                                                    Text(app.appName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                                }

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(onClick = { viewModel.toggleFavorite(app.packageName) }) {
                                                        Icon(Icons.Default.Star, contentDescription = "Unstar", tint = Color(0xFFEAB308))
                                                    }
                                                    if (isSelected) {
                                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF38BDF8))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item { Spacer(modifier = Modifier.height(4.dp)) }

                                    item {
                                        Text("System Actions:", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                                    }

                                    val systemActions = listOf(
                                        SlotKeys.ACTION_SEARCH to "System Search",
                                        SlotKeys.ACTION_SETTINGS to "System Settings",
                                        SlotKeys.ACTION_FILES to "Files / File Manager"
                                    )

                                    items(systemActions) { (actionKey, label) ->
                                        val isSelected = currentTarget == actionKey
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected) Color(0x5538BDF8) else Color(0x22FFFFFF))
                                                .clickable {
                                                    viewModel.setSlotTarget(currentSlotKey, actionKey)
                                                    slotToEdit = null
                                                }
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(label, color = Color.White, fontWeight = FontWeight.Medium)
                                            if (isSelected) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF38BDF8))
                                            }
                                        }
                                    }

                                    item {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("All Installed Applications:", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                                    }

                                    items(otherApps, key = { it.packageName }) { app ->
                                        val isSelected = currentTarget == app.packageName
                                        val isFav = favoritePackages.contains(app.packageName)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected) Color(0x5538BDF8) else Color(0x22FFFFFF))
                                                .clickable {
                                                    viewModel.setSlotTarget(currentSlotKey, app.packageName)
                                                    slotToEdit = null
                                                }
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                AsyncImage(model = app.icon, contentDescription = null, modifier = Modifier.size(32.dp))
                                                Text(app.appName, color = Color.White, fontSize = 14.sp)
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { viewModel.toggleFavorite(app.packageName) }) {
                                                    Icon(
                                                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                                        contentDescription = "Favorite",
                                                        tint = if (isFav) Color(0xFFEAB308) else Color.LightGray
                                                    )
                                                }
                                                if (isSelected) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF38BDF8))
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    slotDef?.let { viewModel.setSlotTarget(currentSlotKey, it.defaultTarget) }
                                    slotToEdit = null
                                }) {
                                    Text("Reset Default", color = Color(0xFFF97316))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { slotToEdit = null }) {
                                    Text("Cancel", color = Color.LightGray)
                                }
                            }
                        )
                    }
                }

                // Auto-Boot Configuration Dialog
                if (selectedAppForDialog != null) {
                    val app = selectedAppForDialog!!
                    val isCurrentAuto = app.packageName == autoStartPackage
                    val isFav = favoritePackages.contains(app.packageName)
                    AlertDialog(
                        onDismissRequest = { selectedAppForDialog = null },
                        containerColor = Color(0xFA2B2824),
                        titleContentColor = CloudCream,
                        textContentColor = CloudTextWhite,
                        title = { Text("Configure ${app.appName}") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Package: ${app.packageName}")
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.toggleFavorite(app.packageName)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isFav) CloudTerracotta else Color(0xFF3B3733)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isFav) "Favorite" else "Mark Favorite")
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.setSpotlightApp(app.packageName)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B3733))
                                    ) {
                                        Text("Spotlight")
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.setAutoStartApp(if (isCurrentAuto) null else app.packageName)
                                    selectedAppForDialog = null
                                }
                            ) {
                                Text(if (isCurrentAuto) "Clear Auto-Boot" else "Set as Auto-Boot", color = CloudTerracotta)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { selectedAppForDialog = null }) {
                                Text("Close", color = CloudTextMuted)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CloudDrawerContent(
    selectedTab: LauncherTab,
    onTabSelected: (LauncherTab) -> Unit,
    currentTime: String,
    currentDate: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "Cloud",
                    tint = CloudCream,
                    modifier = Modifier.size(32.dp)
                )
                Text("Cloud Menu", color = CloudCream, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            Divider(color = Color(0x33FFFFFF))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NavigationDrawerItem(
                    label = { Text("Home", fontSize = 16.sp) },
                    selected = selectedTab == LauncherTab.Home,
                    onClick = { onTabSelected(LauncherTab.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = CloudTerracotta,
                        selectedTextColor = Color.White
                    )
                )
                NavigationDrawerItem(
                    label = { Text("All Apps", fontSize = 16.sp) },
                    selected = selectedTab == LauncherTab.AllApps,
                    onClick = { onTabSelected(LauncherTab.AllApps) },
                    icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = CloudTerracotta,
                        selectedTextColor = Color.White
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Launcher Settings", fontSize = 16.sp) },
                    selected = selectedTab == LauncherTab.Settings,
                    onClick = { onTabSelected(LauncherTab.Settings) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = CloudTerracotta,
                        selectedTextColor = Color.White
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x33FFFFFF))
                .padding(16.dp)
        ) {
            Text(currentTime, color = CloudCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(currentDate, color = CloudTextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun HomeView(
    apps: List<AppItem>,
    slotAssignments: Map<String, String>,
    autoStartPackage: String?,
    currentTime: String,
    currentDate: String,
    isWifiConnected: Boolean,
    isBluetoothEnabled: Boolean,
    onLaunchTarget: (String) -> Unit,
    onOpenSlotPicker: (String) -> Unit,
    onNavigateToAllApps: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit
) {
    val context = LocalContext.current
    val applicationName = remember(context) {
        try {
            context.applicationInfo.loadLabel(context.packageManager).toString()
        } catch (e: Exception) {
            "CloudApp Launcher"
        }
    }

    val focusSpotlight = remember { FocusRequester() }
    val focusGrid1 = remember { FocusRequester() }
    val focusGrid2 = remember { FocusRequester() }
    val focusGrid3 = remember { FocusRequester() }
    val focusGrid4 = remember { FocusRequester() }
    val focusDockSearch = remember { FocusRequester() }
    val focusDock1 = remember { FocusRequester() }
    val focusDock2 = remember { FocusRequester() }
    val focusDock3 = remember { FocusRequester() }
    val focusDock4 = remember { FocusRequester() }
    val focusDock5 = remember { FocusRequester() }
    val focusDock6 = remember { FocusRequester() }
    val focusDockEdit = remember { FocusRequester() }
    val focusDockSettings = remember { FocusRequester() }

    fun resolveSlot(slotKey: String, fallbackTitle: String, fallbackIcon: ImageVector): Triple<String, ImageVector, AppItem?> {
        val target = slotAssignments[slotKey] ?: ""
        return when (target) {
            SlotKeys.ACTION_SEARCH -> Triple("Search", Icons.Default.Search, null)
            SlotKeys.ACTION_SETTINGS -> Triple("Settings", Icons.Default.Settings, null)
            SlotKeys.ACTION_FILES -> Triple("Files", Icons.Default.Folder, null)
            "" -> Triple(fallbackTitle, fallbackIcon, null)
            else -> {
                val foundApp = apps.find { it.packageName == target }
                if (foundApp != null) {
                    Triple(foundApp.appName, fallbackIcon, foundApp)
                } else {
                    Triple(fallbackTitle, fallbackIcon, null)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickIconButton(icon = Icons.Default.Menu, onClick = onOpenDrawer)
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0x2EFFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "Cloud Logo",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Column {
                    Text(
                        text = "cloudappOS",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 28.sp
                    )
                    Text(
                        text = applicationName,
                        color = Color(0xB3FFFFFF),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (isBluetoothEnabled) Color(0x6638BDF8) else Color(0x22FFFFFF))
                            .clickable { onOpenBluetoothSettings() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = "Bluetooth",
                            tint = if (isBluetoothEnabled) Color.White else Color(0x77FFFFFF),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (isWifiConnected) Color(0x6638BDF8) else Color(0x22FFFFFF))
                            .clickable { onOpenWifiSettings() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Wi-Fi",
                            tint = if (isWifiConnected) Color.White else Color(0x77FFFFFF),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentTime.ifEmpty { "2:29 PM" },
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 30.sp
                    )
                    Text(
                        text = currentDate.ifEmpty { "Thursday, 3 December" },
                        color = Color(0xB3FFFFFF),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Adaptive Middle Content Layout (Spotlight Hero + 2x2 Grid)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .fillMaxHeight(0.70f)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Spotlight Hero Card (Left ~55%)
                    val spotTarget = slotAssignments[SlotKeys.SPOTLIGHT] ?: "com.crypticsamsara.cloudapplauncher"
                    val spotApp = apps.find { it.packageName == spotTarget }

                    SpotlightHeroCard(
                        title = spotApp?.appName ?: "Sync2app",
                        subtitle = "Sync your files across devices",
                        appItem = spotApp,
                        isUnassigned = spotTarget.isEmpty(),
                        onClick = {
                            if (spotTarget.isNotEmpty()) {
                                onLaunchTarget(spotTarget)
                            } else {
                                onOpenSlotPicker(SlotKeys.SPOTLIGHT)
                            }
                        },
                        onConfigureSlot = { onOpenSlotPicker(SlotKeys.SPOTLIGHT) },
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight()
                            .focusRequester(focusSpotlight)
                            .focusProperties {
                                right = focusGrid1
                                down = focusDockSearch
                            }
                    )

                    // 2x2 Grid Section (Right ~45%)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val (titleG1, iconG1, appG1) = resolveSlot(SlotKeys.GRID_1, "Files", Icons.Default.Folder)
                            GridTileCard(
                                title = titleG1,
                                vectorIcon = iconG1,
                                appItem = appG1,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_1] ?: "").isEmpty() && appG1 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_1] ?: SlotKeys.ACTION_FILES
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_1)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .focusRequester(focusGrid1)
                                    .focusProperties {
                                        left = focusSpotlight
                                        right = focusGrid2
                                        down = focusGrid3
                                    }
                            )

                            val (titleG2, iconG2, appG2) = resolveSlot(SlotKeys.GRID_2, "CloudApp Launcher", Icons.Default.Cloud)
                            GridTileCard(
                                title = titleG2,
                                vectorIcon = iconG2,
                                appItem = appG2,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_2] ?: "").isEmpty() && appG2 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_2] ?: "com.crypticsamsara.cloudapplauncher"
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_2)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .focusRequester(focusGrid2)
                                    .focusProperties {
                                        left = focusGrid1
                                        down = focusGrid4
                                    }
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val (titleG3, iconG3, appG3) = resolveSlot(SlotKeys.GRID_3, "Chrome", Icons.Default.Apps)
                            GridTileCard(
                                title = titleG3,
                                vectorIcon = iconG3,
                                appItem = appG3,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_3] ?: "").isEmpty() && appG3 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_3] ?: "com.android.chrome"
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_3)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .focusRequester(focusGrid3)
                                    .focusProperties {
                                        left = focusSpotlight
                                        right = focusGrid4
                                        up = focusGrid1
                                        down = focusDockEdit
                                    }
                            )

                            val (titleG4, iconG4, appG4) = resolveSlot(SlotKeys.GRID_4, "Drive", Icons.Default.Storage)
                            GridTileCard(
                                title = titleG4,
                                vectorIcon = iconG4,
                                appItem = appG4,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_4] ?: "").isEmpty() && appG4 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_4] ?: "com.google.android.apps.docs"
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_4)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .focusRequester(focusGrid4)
                                    .focusProperties {
                                        left = focusGrid3
                                        up = focusGrid2
                                        down = focusDockSettings
                                    }
                            )
                        }
                    }
                }
            } else {
                // Portrait Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val spotTarget = slotAssignments[SlotKeys.SPOTLIGHT] ?: "com.crypticsamsara.cloudapplauncher"
                    val spotApp = apps.find { it.packageName == spotTarget }

                    SpotlightHeroCard(
                        title = spotApp?.appName ?: "Sync2app",
                        subtitle = "Sync your files across devices",
                        appItem = spotApp,
                        isUnassigned = spotTarget.isEmpty(),
                        onClick = {
                            if (spotTarget.isNotEmpty()) onLaunchTarget(spotTarget) else onOpenSlotPicker(SlotKeys.SPOTLIGHT)
                        },
                        onConfigureSlot = { onOpenSlotPicker(SlotKeys.SPOTLIGHT) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val (titleG1, iconG1, appG1) = resolveSlot(SlotKeys.GRID_1, "Files", Icons.Default.Folder)
                            GridTileCard(
                                title = titleG1,
                                vectorIcon = iconG1,
                                appItem = appG1,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_1] ?: "").isEmpty() && appG1 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_1] ?: SlotKeys.ACTION_FILES
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_1)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(145.dp)
                            )

                            val (titleG2, iconG2, appG2) = resolveSlot(SlotKeys.GRID_2, "CloudApp Launcher", Icons.Default.Cloud)
                            GridTileCard(
                                title = titleG2,
                                vectorIcon = iconG2,
                                appItem = appG2,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_2] ?: "").isEmpty() && appG2 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_2] ?: "com.crypticsamsara.cloudapplauncher"
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_2)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(145.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val (titleG3, iconG3, appG3) = resolveSlot(SlotKeys.GRID_3, "Chrome", Icons.Default.Apps)
                            GridTileCard(
                                title = titleG3,
                                vectorIcon = iconG3,
                                appItem = appG3,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_3] ?: "").isEmpty() && appG3 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_3] ?: "com.android.chrome"
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_3)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(145.dp)
                            )

                            val (titleG4, iconG4, appG4) = resolveSlot(SlotKeys.GRID_4, "Drive", Icons.Default.Storage)
                            GridTileCard(
                                title = titleG4,
                                vectorIcon = iconG4,
                                appItem = appG4,
                                isUnassigned = (slotAssignments[SlotKeys.GRID_4] ?: "").isEmpty() && appG4 == null,
                                onClick = {
                                    val target = slotAssignments[SlotKeys.GRID_4] ?: "com.google.android.apps.docs"
                                    if (target.isNotEmpty()) onLaunchTarget(target) else onOpenSlotPicker(SlotKeys.GRID_4)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(145.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Nav Dock Bar (Aligned with middle content width)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .align(Alignment.CenterHorizontally)
        ) {
            BottomDockBar(
                apps = apps,
                slotAssignments = slotAssignments,
                onLaunchTarget = onLaunchTarget,
                onOpenSlotPicker = onOpenSlotPicker,
                onNavigateToAllApps = onNavigateToAllApps,
                onNavigateToSettings = onNavigateToSettings,
                focusSearch = focusDockSearch,
                focusDock1 = focusDock1,
                focusDock2 = focusDock2,
                focusDock3 = focusDock3,
                focusDock4 = focusDock4,
                focusDock5 = focusDock5,
                focusDock6 = focusDock6,
                focusEdit = focusDockEdit,
                focusSettings = focusDockSettings
            )
        }
    }
}

@Composable
fun BottomDockBar(
    apps: List<AppItem>,
    slotAssignments: Map<String, String>,
    onLaunchTarget: (String) -> Unit,
    onOpenSlotPicker: (String) -> Unit,
    onNavigateToAllApps: () -> Unit,
    onNavigateToSettings: () -> Unit,
    focusSearch: FocusRequester,
    focusDock1: FocusRequester,
    focusDock2: FocusRequester,
    focusDock3: FocusRequester,
    focusDock4: FocusRequester,
    focusDock5: FocusRequester,
    focusDock6: FocusRequester,
    focusEdit: FocusRequester,
    focusSettings: FocusRequester
) {
    val dockSlots = listOf(
        Triple(SlotKeys.DOCK_1, "Aptoide", Icons.Default.Apps),
        Triple(SlotKeys.DOCK_2, "YouTube", Icons.Default.PlayArrow),
        Triple(SlotKeys.DOCK_3, "AnyDesk", Icons.Default.DisplaySettings),
        Triple(SlotKeys.DOCK_4, "AutoStart", Icons.Default.FlashOn),
        Triple(SlotKeys.DOCK_5, "Clock", Icons.Default.Schedule),
        Triple(SlotKeys.DOCK_6, "Skype", Icons.Default.VideoCall)
    )

    val focusRequesters = listOf(
        focusDock1, focusDock2, focusDock3, focusDock4, focusDock5, focusDock6
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(98.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Search Action Button
                DockIconButton(
                    label = "Search",
                    icon = Icons.Default.Search,
                    onClick = onNavigateToAllApps,
                    modifier = Modifier.focusRequester(focusSearch)
                )

                // Divider Line
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(1.dp)
                        .height(58.dp)
                        .background(Color(0x66FFFFFF))
                )

                // 6 Dock Apps
                dockSlots.forEachIndexed { index, (slotKey, defaultTitle, defaultIcon) ->
                    val target = slotAssignments[slotKey] ?: ""
                    val foundApp = apps.find { it.packageName == target }
                    val displayTitle = foundApp?.appName ?: defaultTitle
                    val focusReq = focusRequesters[index]

                    DockAppButton(
                        title = displayTitle,
                        vectorIcon = defaultIcon,
                        appItem = foundApp,
                        onClick = {
                            if (target.isNotEmpty()) {
                                onLaunchTarget(target)
                            }
                        },
                        modifier = Modifier.focusRequester(focusReq)
                    )
                }

                // Divider Line
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(1.dp)
                        .height(58.dp)
                        .background(Color(0x66FFFFFF))
                )

                // Edit Slots Action Button
                DockIconButton(
                    label = "Edit Slots",
                    icon = Icons.Default.Tune,
                    onClick = { onOpenSlotPicker("CHOOSER") },
                    modifier = Modifier.focusRequester(focusEdit)
                )

                // Settings Action Button
                DockIconButton(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    onClick = onNavigateToSettings,
                    modifier = Modifier.focusRequester(focusSettings)
                )
            }
        }
    }
}

@Composable
fun DockIconButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.02f else 1.0f, label = "scale")

    Button(
        onClick = onClick,
        modifier = modifier
            .width(110.dp)
            .height(82.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            },
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        elevation = null,
        contentPadding = PaddingValues(2.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DockAppButton(
    title: String,
    vectorIcon: ImageVector,
    appItem: AppItem?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.02f else 1.0f, label = "scale")

    Button(
        onClick = onClick,
        modifier = modifier
            .width(110.dp)
            .height(82.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            },
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        elevation = null,
        contentPadding = PaddingValues(2.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (appItem?.icon != null) {
                AsyncImage(
                    model = appItem.icon,
                    contentDescription = title,
                    modifier = Modifier
                        .size(21.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = vectorIcon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GridTileCard(
    title: String,
    vectorIcon: ImageVector,
    appItem: AppItem?,
    isUnassigned: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.04f else 1.0f, label = "scale")

    val cardBorder = if (active) {
        BorderStroke(1.5.dp, Color.White)
    } else {
        BorderStroke(1.2.dp, Color(0x99FFFFFF))
    }

    val cardBg = Color.Transparent

    Card(
        modifier = modifier
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
            .focusable()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        border = cardBorder,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(2.dp)
            ) {
                if (isUnassigned) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add App",
                        tint = Color(0xB3FFFFFF),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Add App",
                        color = Color(0xB3FFFFFF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                } else {
                    if (appItem?.icon != null) {
                        AsyncImage(
                            model = appItem.icon,
                            contentDescription = title,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Icon(
                            imageVector = vectorIcon,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(66.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun SpotlightHeroCard(
    title: String,
    subtitle: String,
    appItem: AppItem?,
    isUnassigned: Boolean = false,
    onClick: () -> Unit,
    onConfigureSlot: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.02f else 1.0f, label = "scale")

    Card(
        modifier = modifier
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
            .focusable()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.2.dp, if (active) Color.White else Color(0x99FFFFFF)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = if (active) 12.dp else 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7A23B))
                .padding(12.dp)
        ) {
            // Header tag "SPOTLIGHT" at top-left
            Text(
                text = "SPOTLIGHT",
                color = Color(0xFF0B1B4A),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.1.sp,
                modifier = Modifier.align(Alignment.TopStart)
            )

            // Centered Middle Content: Icon and Start Button
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (appItem?.icon != null) {
                        AsyncImage(
                            model = appItem.icon,
                            contentDescription = title,
                            modifier = Modifier
                                .size(195.dp)
                                .clip(RoundedCornerShape(32.dp))
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(195.dp)
                        )
                    }

                    Button(
                        onClick = onClick,
                        modifier = Modifier.height(85.dp),
                        shape = RoundedCornerShape(36.dp),
                        border = BorderStroke(2.5.dp, Color.White),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(horizontal = 40.dp, vertical = 0.dp),
                        elevation = null
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (isUnassigned) "Assign App" else "Start",
                                color = Color.White,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = if (isUnassigned) Icons.Default.Add else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickIconButton(icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color(0x44FFFFFF))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun ActionButtonPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.08f else 1.0f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(40.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(),
        shape = RoundedCornerShape(20.dp),
        color = CloudTerracotta,
        border = if (isFocused) BorderStroke(2.dp, Color.White) else null,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AppCard(
    appItem: AppItem,
    isAutoStart: Boolean,
    onCLick: () -> Unit,
    onLongClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.08f else 1.0f, label = "scale")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(105.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onCLick() },
                    onLongPress = { onLongClick() }
                )
            },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, if (active) Color.White else Color(0x99FFFFFF)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AsyncImage(
                    model = appItem.icon,
                    contentDescription = appItem.appName,
                    modifier = Modifier
                        .size(51.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = appItem.appName,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun AllAppsView(
    apps: List<AppItem>,
    autoStartPackage: String?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickIconButton(icon = Icons.Default.Menu, onClick = onOpenDrawer)
                Text(
                    text = "All Applications (${apps.size})",
                    color = CloudCream,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search apps...", color = CloudTextMuted) },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = CloudTextMuted)
                },
                modifier = Modifier
                    .width(300.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CloudTerracotta,
                    unfocusedBorderColor = Color(0xFF3B3733),
                    focusedContainerColor = Color(0x9922201D),
                    unfocusedContainerColor = Color(0x661C1A18),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 130.dp),
            state = gridState,
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        coroutineScope.launch {
                            gridState.scrollBy(-dragAmount)
                        }
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppCard(
                    appItem = app,
                    isAutoStart = app.packageName == autoStartPackage,
                    onCLick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) }
                )
            }
        }
    }
}

@Composable
fun FullLauncherSettingsView(
    viewModel: LauncherViewModel,
    apps: List<AppItem>,
    favoritePackages: Set<String>,
    spotlightPackage: String?,
    autoStartPackage: String?,
    autoBootDelaySeconds: Int,
    slotAssignments: Map<String, String>,
    onToggleFavorite: (String) -> Unit,
    onSetSpotlightApp: (String?) -> Unit,
    onSelectAutoStartApp: (String?) -> Unit,
    onSelectAutoBootDelay: (Int) -> Unit,
    onOpenSlotPicker: (String) -> Unit,
    onResetSlots: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isOverlayGranted = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(context) else true
    }

    val settingsListState = rememberLazyListState()
    LazyColumn(
        state = settingsListState,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    coroutineScope.launch {
                        settingsListState.scrollBy(-dragAmount)
                    }
                }
            },
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickIconButton(icon = Icons.Default.Menu, onClick = onOpenDrawer)
                Text(
                    text = "Full Launcher Settings",
                    color = CloudCream,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Section 1: Spotlight Hero App Configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE1E293B)),
                border = BorderStroke(1.2.dp, Color(0x99FFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(26.dp))
                        Text("Spotlight Hero App Configurator", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        "Configure which application is highlighted in the large left Spotlight card.",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val currentSpot = apps.find { it.packageName == spotlightPackage }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (currentSpot?.icon != null) {
                                AsyncImage(model = currentSpot.icon, contentDescription = null, modifier = Modifier.size(36.dp))
                            } else {
                                Icon(Icons.Default.Cloud, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(32.dp))
                            }
                            Column {
                                Text("Current Spotlight App", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(
                                    currentSpot?.appName ?: (spotlightPackage ?: "Sync2app (Default)"),
                                    color = Color(0xFF38BDF8),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onOpenSlotPicker(SlotKeys.SPOTLIGHT) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                            ) {
                                Text("Change Spotlight App")
                            }

                            if (spotlightPackage != null) {
                                Button(
                                    onClick = { onSetSpotlightApp(null) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                                ) {
                                    Text("Reset Default")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Auto-Boot & Startup Management
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE1E293B)),
                border = BorderStroke(1.2.dp, Color(0x99FFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(26.dp))
                        Text("Auto-Boot & Startup Configuration", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        "Configure which application launches automatically when the device boots up.",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Auto-Start App", color = Color.White, fontWeight = FontWeight.SemiBold)
                            val autoApp = apps.find { it.packageName == autoStartPackage }
                            Text(
                                autoApp?.appName ?: (autoStartPackage ?: "None (Disabled)"),
                                color = Color(0xFF38BDF8),
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (autoStartPackage != null) {
                                    onSelectAutoStartApp(null)
                                } else if (apps.isNotEmpty()) {
                                    onSelectAutoStartApp(apps.first().packageName)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (autoStartPackage != null) Color(0xFFEF4444) else Color(0xFF0EA5E9)
                            )
                        ) {
                            Text(if (autoStartPackage != null) "Disable Boot Launch" else "Set Auto App")
                        }
                    }

                    // Auto-Boot Delay Selector
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                            Text("Auto-Boot Delay Timer", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val delays = listOf(0 to "0s (Immediate)", 3 to "3s Delay", 5 to "5s Delay", 10 to "10s Delay")
                            delays.forEach { (sec, label) ->
                                val isSelected = autoBootDelaySeconds == sec
                                Button(
                                    onClick = { onSelectAutoBootDelay(sec) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) Color(0xFFF97316) else Color(0x44FFFFFF)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(label, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("System Overlay Permission", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (isOverlayGranted) "Granted (App can display over other apps)" else "Not Granted (Required for auto-boot)",
                                color = if (isOverlayGranted) Color(0xFF22C55E) else Color(0xFFEF4444),
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.openOverlaySettings(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manage Permission", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Section 3: Bento Card Slot Manager
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE1E293B)),
                border = BorderStroke(1.2.dp, Color(0x99FFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Layers, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(26.dp))
                            Text("Bento Grid Card Slots (11 Cards)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onResetSlots,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset All Default", fontSize = 12.sp)
                        }
                    }

                    Text(
                        "Click any slot to customize its launch application or system action.",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        viewModel.defaultSlots.forEach { slotDef ->
                            val currentTarget = slotAssignments[slotDef.key] ?: slotDef.defaultTarget
                            val resolvedApp = apps.find { it.packageName == currentTarget }
                            val targetLabel = when (currentTarget) {
                                SlotKeys.ACTION_SEARCH -> "System Search Action"
                                SlotKeys.ACTION_SETTINGS -> "System Settings Action"
                                SlotKeys.ACTION_FILES -> "Files Action"
                                else -> resolvedApp?.appName ?: currentTarget
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(10.dp))
                                    .background(Color.Transparent)
                                    .clickable { onOpenSlotPicker(slotDef.key) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(slotDef.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Slot: ${slotDef.key}", color = Color(0xFF64748B), fontSize = 11.sp)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(targetLabel, color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 4: System Quick Access & Hardware Shortcuts
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE1E293B)),
                border = BorderStroke(1.2.dp, Color(0x99FFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(26.dp))
                        Text("Android System & Hardware Shortcuts", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.openSystemSettings(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("System Settings", fontSize = 13.sp)
                        }

                        Button(
                            onClick = { viewModel.openWifiSettings(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Wi-Fi Settings", fontSize = 13.sp)
                        }

                        Button(
                            onClick = { viewModel.openBluetoothSettings(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bluetooth", fontSize = 13.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.openDisplaySettings(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.DisplaySettings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Display Settings", fontSize = 13.sp)
                        }

                        Button(
                            onClick = { viewModel.openStorageSettings(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Storage", fontSize = 13.sp)
                        }

                        Button(
                            onClick = { viewModel.openAppManagerSettings(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("App Manager", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Section 5: Favorite Applications
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE1E293B)),
                border = BorderStroke(1.2.dp, Color(0x99FFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFEAB308), modifier = Modifier.size(26.dp))
                        Text("Starred Favorites Manager", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        apps.take(12).forEach { app ->
                            val isFav = favoritePackages.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(8.dp))
                                    .background(Color.Transparent)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(model = app.icon, contentDescription = null, modifier = Modifier.size(32.dp))
                                    Text(app.appName, color = Color.White, fontSize = 14.sp)
                                }
                                Button(
                                    onClick = { onToggleFavorite(app.packageName) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isFav) CloudTerracotta else Color(0xFF334155))
                                ) {
                                    Text(if (isFav) "Starred" else "Star App", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

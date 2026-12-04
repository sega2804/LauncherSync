package com.crypticsamsara.cloudapplauncher.ui

import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crypticsamsara.cloudapplauncher.data.AppItem
import com.crypticsamsara.cloudapplauncher.data.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object SlotKeys {
    const val SPOTLIGHT = "spotlight"
    const val GRID_1 = "grid_1"
    const val GRID_2 = "grid_2"
    const val GRID_3 = "grid_3"
    const val GRID_4 = "grid_4"

    const val DOCK_1 = "dock_1"
    const val DOCK_2 = "dock_2"
    const val DOCK_3 = "dock_3"
    const val DOCK_4 = "dock_4"
    const val DOCK_5 = "dock_5"
    const val DOCK_6 = "dock_6"

    const val ACTION_SEARCH = "action_search"
    const val ACTION_SETTINGS = "action_settings"
    const val ACTION_FILES = "action_files"
    const val ACTION_EDIT_SLOTS = "action_edit_slots"

    // Legacy fallback keys
    const val COL_A_BIG = "grid_1"
    const val COL_A_MEDIUM = "grid_2"
    const val COL_A_SMALL1 = "grid_3"
    const val COL_A_SMALL2 = "grid_4"
    const val COL_A_SMALL3 = "dock_1"
    const val COL_B_TOP = "dock_2"
    const val COL_B_BOTTOM = "dock_3"
    const val COL_C_TOP = "dock_4"
    const val COL_C_MID = "dock_5"
    const val COL_C_BOTTOM = "dock_6"
}

data class SlotConfig(
    val key: String,
    val title: String,
    val defaultTarget: String
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application)
    private val prefs = application.getSharedPreferences("BoxLauncherPrefs", Context.MODE_PRIVATE)

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())
    val apps: StateFlow<List<AppItem>> = _apps

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _autoStartPackage = MutableStateFlow(prefs.getString("autostart_package", null))
    val autoStartPackage: StateFlow<String?> = _autoStartPackage

    private val _autoBootDelaySeconds = MutableStateFlow(prefs.getInt("autostart_delay", 0))
    val autoBootDelaySeconds: StateFlow<Int> = _autoBootDelaySeconds

    private val _favoritePackages = MutableStateFlow<Set<String>>(
        prefs.getStringSet("favorite_packages", emptySet()) ?: emptySet()
    )
    val favoritePackages: StateFlow<Set<String>> = _favoritePackages

    private val _spotlightPackage = MutableStateFlow(prefs.getString("spotlight_package", null))
    val spotlightPackage: StateFlow<String?> = _spotlightPackage

    // Live connectivity states
    private val _isWifiConnected = MutableStateFlow(false)
    val isWifiConnected: StateFlow<Boolean> = _isWifiConnected

    private val _isBluetoothEnabled = MutableStateFlow(false)
    val isBluetoothEnabled: StateFlow<Boolean> = _isBluetoothEnabled

    // Default Slot Configuration definitions
    val defaultSlots = listOf(
        SlotConfig(SlotKeys.SPOTLIGHT, "Sync2app", "com.crypticsamsara.cloudapplauncher"),
        SlotConfig(SlotKeys.GRID_1, "Files", SlotKeys.ACTION_FILES),
        SlotConfig(SlotKeys.GRID_2, "CloudApp Launcher", "com.crypticsamsara.cloudapplauncher"),
        SlotConfig(SlotKeys.GRID_3, "Chrome", "com.android.chrome"),
        SlotConfig(SlotKeys.GRID_4, "Drive", "com.google.android.apps.docs"),
        SlotConfig(SlotKeys.DOCK_1, "Aptoide", "cm.aptoide.pt"),
        SlotConfig(SlotKeys.DOCK_2, "YouTube", "com.google.android.youtube"),
        SlotConfig(SlotKeys.DOCK_3, "AnyDesk", "com.anydesk.anydeskandroid"),
        SlotConfig(SlotKeys.DOCK_4, "AutoStart", ""),
        SlotConfig(SlotKeys.DOCK_5, "Clock", "com.google.android.deskclock"),
        SlotConfig(SlotKeys.DOCK_6, "Skype", "com.skype.raider")
    )

    private val _slotAssignments = MutableStateFlow<Map<String, String>>(loadSlotAssignments())
    val slotAssignments: StateFlow<Map<String, String>> = _slotAssignments

    val favoriteApps: StateFlow<List<AppItem>> = combine(_apps, _favoritePackages) { appList, favSet ->
        if (favSet.isEmpty()) {
            emptyList()
        } else {
            appList.filter { favSet.contains(it.packageName) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spotlightApp: StateFlow<AppItem?> = combine(_apps, _spotlightPackage, _slotAssignments) { appList, spotPkg, slots ->
        val targetPkg = spotPkg ?: slots[SlotKeys.SPOTLIGHT] ?: "com.crypticsamsara.cloudapplauncher"
        appList.find { it.packageName == targetPkg } ?: appList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val filteredApps: StateFlow<List<AppItem>> = combine(_apps, _searchQuery) { appList, query ->
        if (query.isBlank()) {
            appList
        } else {
            appList.filter { it.appName.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadApps()
        initConnectivityListeners()
    }

    private fun loadSlotAssignments(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        defaultSlots.forEach { slot ->
            val saved = prefs.getString("slot_${slot.key}", slot.defaultTarget)
            map[slot.key] = saved ?: slot.defaultTarget
        }
        return map
    }

    fun setSlotTarget(slotKey: String, targetPackageOrAction: String) {
        prefs.edit().putString("slot_$slotKey", targetPackageOrAction).apply()
        val currentMap = _slotAssignments.value.toMutableMap()
        currentMap[slotKey] = targetPackageOrAction
        _slotAssignments.value = currentMap

        if (slotKey == SlotKeys.SPOTLIGHT) {
            prefs.edit().putString("spotlight_package", targetPackageOrAction).apply()
            _spotlightPackage.value = targetPackageOrAction
        }
    }

    fun resetAllSlotsToDefault() {
        val editor = prefs.edit()
        val map = mutableMapOf<String, String>()
        defaultSlots.forEach { slot ->
            editor.remove("slot_${slot.key}")
            map[slot.key] = slot.defaultTarget
        }
        editor.remove("spotlight_package")
        editor.apply()
        _spotlightPackage.value = null
        _slotAssignments.value = map
    }

    fun loadApps() {
        viewModelScope.launch {
            _apps.value = repository.getInstalledApps()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setAutoStartApp(packageName: String?) {
        prefs.edit().apply {
            if (packageName == null) {
                remove("autostart_package")
            } else {
                putString("autostart_package", packageName)
            }
            apply()
        }
        _autoStartPackage.value = packageName
    }

    fun setAutoBootDelay(seconds: Int) {
        prefs.edit().putInt("autostart_delay", seconds).apply()
        _autoBootDelaySeconds.value = seconds
    }

    fun toggleFavorite(packageName: String) {
        val currentSet = _favoritePackages.value.toMutableSet()
        if (currentSet.contains(packageName)) {
            currentSet.remove(packageName)
        } else {
            currentSet.add(packageName)
        }
        prefs.edit().putStringSet("favorite_packages", currentSet).apply()
        _favoritePackages.value = currentSet
    }

    fun setSpotlightApp(packageName: String?) {
        val target = packageName ?: "com.crypticsamsara.cloudapplauncher"
        prefs.edit().apply {
            if (packageName == null) {
                remove("spotlight_package")
            } else {
                putString("spotlight_package", packageName)
            }
            apply()
        }
        _spotlightPackage.value = packageName
        setSlotTarget(SlotKeys.SPOTLIGHT, target)
    }

    fun launchApp(appItem: AppItem, context: Context) {
        appItem.intent?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun launchPackageOrAction(target: String, context: Context, onOpenAllApps: () -> Unit = {}) {
        when (target) {
            SlotKeys.ACTION_SEARCH -> onOpenAllApps()
            SlotKeys.ACTION_SETTINGS -> openSystemSettings(context)
            SlotKeys.ACTION_FILES -> openStorageSettings(context)
            else -> {
                val app = _apps.value.find { it.packageName == target }
                if (app != null) {
                    launchApp(app, context)
                } else {
                    val pm = context.packageManager
                    val intent = pm.getLaunchIntentForPackage(target)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }
    }

    fun openSystemSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openWifiSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openBluetoothSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openDisplaySettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openStorageSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openAppManagerSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openOverlaySettings(context: Context) {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun initConnectivityListeners() {
        val context = getApplication<Application>()
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val builder = NetworkRequest.Builder()
            cm.registerNetworkCallback(builder.build(), object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val caps = cm.getNetworkCapabilities(network)
                    if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        _isWifiConnected.value = true
                    }
                }

                override fun onLost(network: Network) {
                    val activeNetwork = cm.activeNetwork
                    val caps = cm.getNetworkCapabilities(activeNetwork)
                    _isWifiConnected.value = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
                }
            })
            // Initial check
            val activeNetwork = cm.activeNetwork
            val caps = cm.getNetworkCapabilities(activeNetwork)
            _isWifiConnected.value = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            val btAdapter = BluetoothAdapter.getDefaultAdapter()
            _isBluetoothEnabled.value = btAdapter?.isEnabled == true
            val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
            context.registerReceiver(object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                        val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                        _isBluetoothEnabled.value = (state == BluetoothAdapter.STATE_ON)
                    }
                }
            }, filter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

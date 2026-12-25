package com.example.media

import android.content.Context
import android.content.Intent
import android.media.MediaRouter
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CastDeviceItem(
    val id: String,
    val name: String,
    val description: String,
    val isSelected: Boolean,
)

/**
 * Safe MediaRouter wrapper for discovering wireless audio/video cast routes and launching
 * Android's native Cast / Wireless Display settings without needing Play Services Cast SDK keys.
 */
class CastController(private val context: Context) {
    private val mediaRouter: MediaRouter? = runCatching {
        context.getSystemService(Context.MEDIA_ROUTER_SERVICE) as? MediaRouter
    }.getOrNull()

    private val _devices = MutableStateFlow<List<CastDeviceItem>>(emptyList())
    val devices: StateFlow<List<CastDeviceItem>> = _devices.asStateFlow()

    private val _activeRouteName = MutableStateFlow<String?>(null)
    val activeRouteName: StateFlow<String?> = _activeRouteName.asStateFlow()

    private var callbackRegistered = false

    private val routerCallback = object : MediaRouter.SimpleCallback() {
        override fun onRouteAdded(router: MediaRouter?, info: MediaRouter.RouteInfo?) = refreshRoutes()
        override fun onRouteRemoved(router: MediaRouter?, info: MediaRouter.RouteInfo?) = refreshRoutes()
        override fun onRouteChanged(router: MediaRouter?, info: MediaRouter.RouteInfo?) = refreshRoutes()
        override fun onRouteSelected(router: MediaRouter?, type: Int, info: MediaRouter.RouteInfo?) = refreshRoutes()
        override fun onRouteUnselected(router: MediaRouter?, type: Int, info: MediaRouter.RouteInfo?) = refreshRoutes()
    }

    fun startDiscovery() {
        val router = mediaRouter ?: return
        if (!callbackRegistered) {
            runCatching {
                router.addCallback(
                    MediaRouter.ROUTE_TYPE_LIVE_AUDIO or MediaRouter.ROUTE_TYPE_LIVE_VIDEO,
                    routerCallback,
                    MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN,
                )
                callbackRegistered = true
            }
        }
        refreshRoutes()
    }

    fun stopDiscovery() {
        val router = mediaRouter ?: return
        if (callbackRegistered) {
            runCatching { router.removeCallback(routerCallback) }
            callbackRegistered = false
        }
    }

    fun refreshRoutes() {
        val router = mediaRouter ?: run {
            _devices.value = emptyList()
            return
        }
        val items = mutableListOf<CastDeviceItem>()
        var selectedName: String? = null
        runCatching {
            val selectedRoute = router.getSelectedRoute(MediaRouter.ROUTE_TYPE_LIVE_VIDEO)
            val selectedRouteName = runCatching { selectedRoute?.name?.toString() }.getOrNull()
            val count = router.routeCount
            for (i in 0 until count) {
                val info = router.getRouteAt(i) ?: continue
                val name = runCatching { info.name?.toString() }.getOrNull() ?: continue
                val desc = runCatching { info.description?.toString() }.getOrNull().orEmpty()
                val isSelected = selectedRouteName != null && name == selectedRouteName && !name.equals("Phone", ignoreCase = true)
                if (isSelected) selectedName = name
                items.add(
                    CastDeviceItem(
                        id = "${i}_$name",
                        name = name,
                        description = desc.ifBlank { "Wireless media output" },
                        isSelected = isSelected,
                    ),
                )
            }
        }
        _devices.value = items
        _activeRouteName.value = selectedName
    }

    fun selectRouteByName(name: String): Boolean {
        val router = mediaRouter ?: return false
        return runCatching {
            for (i in 0 until router.routeCount) {
                val info = router.getRouteAt(i) ?: continue
                val routeName = runCatching { info.name?.toString() }.getOrNull()
                if (routeName == name) {
                    router.selectRoute(MediaRouter.ROUTE_TYPE_LIVE_VIDEO, info)
                    refreshRoutes()
                    return@runCatching true
                }
            }
            false
        }.getOrDefault(false)
    }

    fun disconnectCast() {
        val router = mediaRouter ?: return
        runCatching {
            val defaultRoute = router.defaultRoute
            router.selectRoute(MediaRouter.ROUTE_TYPE_LIVE_VIDEO, defaultRoute)
            refreshRoutes()
        }
    }

    fun openSystemCastSettings() {
        val castIntent = Intent(Settings.ACTION_CAST_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
            context.startActivity(castIntent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    fun release() {
        stopDiscovery()
    }
}

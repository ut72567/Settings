package com.shivansh.settings.core.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.BluetoothStatus
import com.shivansh.settings.core.model.ConnectivityOverview
import com.shivansh.settings.core.model.EthernetStatus
import com.shivansh.settings.core.model.MobileNetworkStatus
import com.shivansh.settings.core.model.NetworkDiagnosticsResult
import com.shivansh.settings.core.model.SimSlotInfo
import com.shivansh.settings.core.model.VpnStatus
import com.shivansh.settings.core.model.WifiStatus
import com.shivansh.settings.core.permissions.PermissionChecker
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.NetworkInterface

class ConnectivityRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getOverview(): ConnectivityOverview = withContext(dispatchers.io) {
        ConnectivityOverview(
            wifi = readWifiStatus(),
            bluetooth = readBluetoothStatus(),
            mobile = readMobileNetworkStatus(),
            isAirplaneModeOn = readAirplaneMode(),
            vpn = readVpnStatus(),
            ethernet = readEthernetStatus(),
            diagnostics = runNetworkDiagnostics(),
        )
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private fun readWifiStatus(): WifiStatus {
        val pm = context.packageManager
        if (!pm.hasSystemFeature(PackageManager.FEATURE_WIFI)) {
            return WifiStatus(false, false, false, null, null, null, null, null, null)
        }
        val wifiManager = context.applicationContext.getSystemService(WifiManager::class.java)
            ?: return WifiStatus(false, false, false, null, null, null, null, null, null)
        val hasWifiPerm = permissionChecker.hasPermission(Manifest.permission.ACCESS_WIFI_STATE)
        val hasLocationPerm = permissionChecker.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val isEnabled = runCatching { wifiManager.isWifiEnabled }.getOrDefault(false)

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)
        val isWifiTransport = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        var ssid: String? = null
        var bssid: String? = null
        var linkSpeed: Int? = null
        var freq: Int? = null
        var rssi: Int? = null
        var ipAddress: String? = null

        val wifiInfo: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (caps?.transportInfo as? WifiInfo) ?: runCatching { wifiManager.connectionInfo }.getOrNull()
        } else {
            runCatching { wifiManager.connectionInfo }.getOrNull()
        }

        if (hasWifiPerm && wifiInfo != null && wifiInfo.networkId != -1) {
            val rawSsid = wifiInfo.ssid?.trim('"')
            ssid = if (rawSsid.isNullOrBlank() || rawSsid == "<unknown ssid>") null else rawSsid
            bssid = wifiInfo.bssid?.takeIf { it != "02:00:00:00:00:00" }
            linkSpeed = wifiInfo.linkSpeed.takeIf { it > 0 }
            freq = wifiInfo.frequency.takeIf { it > 0 }
            rssi = wifiInfo.rssi.takeIf { it > -127 }
            val rawIp = wifiInfo.ipAddress
            if (rawIp != 0) {
                ipAddress = String.format(
                    "%d.%d.%d.%d",
                    rawIp and 0xff,
                    rawIp shr 8 and 0xff,
                    rawIp shr 16 and 0xff,
                    rawIp shr 24 and 0xff,
                )
            }
        }

        return WifiStatus(
            isSupported = true,
            isEnabled = isEnabled,
            isConnected = isWifiTransport || ssid != null,
            ssid = ssid,
            bssid = bssid,
            linkSpeedMbps = linkSpeed,
            frequencyMhz = freq,
            rssiDbm = rssi,
            ipAddress = ipAddress,
            permissionMissing = !hasLocationPerm && isEnabled,
        )
    }

    @SuppressLint("MissingPermission")
    private fun readBluetoothStatus(): BluetoothStatus {
        val pm = context.packageManager
        if (!pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)) {
            return BluetoothStatus(false, false, null, 0, emptyList())
        }
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
            ?: return BluetoothStatus(false, false, null, 0, emptyList())

        val requiredPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Manifest.permission.BLUETOOTH_CONNECT
        } else {
            Manifest.permission.BLUETOOTH
        }
        val hasPerm = permissionChecker.hasPermission(requiredPerm)
        val isEnabled = runCatching { adapter.isEnabled }.getOrDefault(false)
        if (!hasPerm) {
            return BluetoothStatus(
                isSupported = true,
                isEnabled = isEnabled,
                adapterName = null,
                bondedDeviceCount = 0,
                bondedDeviceNames = emptyList(),
                permissionMissing = true,
            )
        }
        val bonded = runCatching { adapter.bondedDevices.orEmpty() }.getOrDefault(emptySet())
        return BluetoothStatus(
            isSupported = true,
            isEnabled = isEnabled,
            adapterName = runCatching { adapter.name }.getOrNull(),
            bondedDeviceCount = bonded.size,
            bondedDeviceNames = bonded.mapNotNull { it.name }.sorted(),
            permissionMissing = false,
        )
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private fun readMobileNetworkStatus(): MobileNetworkStatus {
        val pm = context.packageManager
        if (!pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)) {
            return MobileNetworkStatus(false, null, "Not supported", "No SIM", null, emptyList())
        }
        val tm = context.getSystemService(TelephonyManager::class.java)
            ?: return MobileNetworkStatus(false, null, "Unavailable", "Unknown", null, emptyList())

        val hasPhonePerm = permissionChecker.hasPermission(Manifest.permission.READ_PHONE_STATE)
        val simStateLabel = when (tm.simState) {
            TelephonyManager.SIM_STATE_READY -> "Ready"
            TelephonyManager.SIM_STATE_ABSENT -> "No SIM inserted"
            TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN required"
            TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK required"
            TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Network locked"
            else -> "Unavailable"
        }

        val operator = tm.networkOperatorName?.takeIf { it.isNotBlank() }
        val networkType = if (hasPhonePerm) {
            networkTypeToLabel(tm.dataNetworkType)
        } else {
            "Permission required"
        }

        val isDataEnabled = if (hasPhonePerm) {
            runCatching { tm.isDataEnabled }.getOrNull()
        } else {
            null
        }

        val simSlots = if (hasPhonePerm) {
            val sm = context.getSystemService(SubscriptionManager::class.java)
            runCatching { sm?.activeSubscriptionInfoList.orEmpty() }
                .getOrDefault(emptyList())
                .map { info ->
                    SimSlotInfo(
                        slotIndex = info.simSlotIndex + 1,
                        displayName = info.displayName?.toString().orEmpty().ifBlank { "SIM ${info.simSlotIndex + 1}" },
                        carrierName = info.carrierName?.toString().orEmpty().ifBlank { "Unknown" },
                        countryIso = info.countryIso.orEmpty().uppercase(),
                        isEmbedded = info.isEmbedded,
                    )
                }
        } else {
            emptyList()
        }

        return MobileNetworkStatus(
            isSupported = true,
            networkOperatorName = operator,
            networkTypeLabel = networkType,
            simStateLabel = simStateLabel,
            isDataEnabled = isDataEnabled,
            simSlots = simSlots,
            permissionMissing = !hasPhonePerm,
        )
    }

    private fun networkTypeToLabel(type: Int): String = when (type) {
        TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
        TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
        TelephonyManager.NETWORK_TYPE_HSPAP,
        TelephonyManager.NETWORK_TYPE_HSPA,
        TelephonyManager.NETWORK_TYPE_HSDPA,
        TelephonyManager.NETWORK_TYPE_HSUPA,
        TelephonyManager.NETWORK_TYPE_UMTS,
        -> "3G"
        TelephonyManager.NETWORK_TYPE_EDGE,
        TelephonyManager.NETWORK_TYPE_GPRS,
        -> "2G"
        TelephonyManager.NETWORK_TYPE_IWLAN -> "Wi-Fi Calling"
        else -> "Disconnected / Unknown"
    }

    private fun readAirplaneMode(): Boolean {
        return Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.AIRPLANE_MODE_ON,
            0,
        ) == 1
    }

    private fun readVpnStatus(): VpnStatus {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return VpnStatus(false, null)
        val active = cm.activeNetwork ?: return VpnStatus(false, null)
        val caps = cm.getNetworkCapabilities(active) ?: return VpnStatus(false, null)
        val isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        return VpnStatus(
            isActive = isVpn,
            transportLabel = if (isVpn) "Active VPN tunnel" else "No active VPN",
        )
    }

    private fun readEthernetStatus(): EthernetStatus {
        val supported = context.packageManager.hasSystemFeature("android.hardware.ethernet")
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val active = cm?.activeNetwork
        val caps = active?.let { cm.getNetworkCapabilities(it) }
        val isEth = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
        val props = active?.let { cm.getLinkProperties(it) }
        val ethIp = if (isEth) {
            props?.linkAddresses?.firstOrNull { it.address is Inet4Address }?.address?.hostAddress
        } else {
            findEthernetInterfaceIp()
        }
        return EthernetStatus(
            isSupported = supported || isEth || ethIp != null,
            isConnected = isEth,
            interfaceName = if (isEth) props?.interfaceName else null,
            ipAddress = ethIp,
        )
    }

    private fun findEthernetInterfaceIp(): String? {
        return runCatching {
            NetworkInterface.getNetworkInterfaces()?.toList()
                ?.firstOrNull { it.name.startsWith("eth") && it.isUp }
                ?.inetAddresses?.toList()
                ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
                ?.hostAddress
        }.getOrNull()
    }

    private fun runNetworkDiagnostics(): NetworkDiagnosticsResult {
        val cm = context.getSystemService(ConnectivityManager::class.java)
            ?: return NetworkDiagnosticsResult("Unavailable", false, false, emptyList(), null, null, null, false)
        val active = cm.activeNetwork
            ?: return NetworkDiagnosticsResult("Offline", false, false, emptyList(), null, null, null, false)
        val caps = cm.getNetworkCapabilities(active)
        val props = cm.getLinkProperties(active)

        val transport = when {
            caps == null -> "Unknown"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Other"
        }

        val dns = props?.dnsServers?.mapNotNull { it.hostAddress }.orEmpty()
        val gateway = props?.routes?.firstOrNull { it.isDefaultRoute }?.gateway?.hostAddress

        return NetworkDiagnosticsResult(
            activeTransport = transport,
            hasInternetCapability = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true,
            hasValidatedInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true,
            dnsServers = dns,
            gatewayAddress = gateway,
            linkDownstreamKbps = caps?.linkDownstreamBandwidthKbps?.takeIf { it > 0 },
            linkUpstreamKbps = caps?.linkUpstreamBandwidthKbps?.takeIf { it > 0 },
            isMetered = cm.isActiveNetworkMetered,
        )
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    fun setWifiEnabledPrivileged(enabled: Boolean): Boolean {
        val wifi = context.applicationContext.getSystemService(WifiManager::class.java) ?: return false
        return runCatching { wifi.setWifiEnabled(enabled) }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    fun setBluetoothEnabledLegacy(enabled: Boolean): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return false
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return false
        return runCatching { if (enabled) adapter.enable() else adapter.disable() }.getOrDefault(false)
    }
}

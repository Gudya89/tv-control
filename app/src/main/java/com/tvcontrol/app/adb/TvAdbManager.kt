package com.tvcontrol.app.adb

import android.content.Context
import com.tvcontrol.app.data.TvAppInfo
import dadb.AdbKeyPair
import dadb.Dadb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class TvAdbManager(context: Context) {
    private val keyDir = File(context.filesDir, "adb")
    private val privateKeyFile = File(keyDir, "adbkey")
    private val publicKeyFile = File(keyDir, "adbkey.pub")

    private val mutex = Mutex()
    private var dadb: Dadb? = null

    val isConnected: Boolean
        get() = dadb != null

    private fun getOrCreateKeyPair(): AdbKeyPair {
        if (!privateKeyFile.exists() || !publicKeyFile.exists()) {
            keyDir.mkdirs()
            AdbKeyPair.generate(privateKeyFile, publicKeyFile)
        }
        return AdbKeyPair.read(privateKeyFile, publicKeyFile)
    }

    suspend fun connect(host: String, port: Int): Result<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                dadb?.close()
                dadb = null

                val keyPair = getOrCreateKeyPair()
                val connection = Dadb.create(
                    host = host,
                    port = port,
                    keyPair = keyPair,
                    connectTimeout = 5000,
                    socketTimeout = 10000
                )
                val model = connection.shell("getprop ro.product.model").output.trim()
                val brand = connection.shell("getprop ro.product.brand").output.trim()
                dadb = connection
                listOf(brand, model).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Android TV" }
            }.onFailure {
                dadb?.close()
                dadb = null
            }
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching { dadb?.close() }
            dadb = null
        }
    }

    suspend fun shell(command: String): Result<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val client = dadb ?: return@withLock Result.failure(IllegalStateException("Нет подключения к ТВ"))
            runCatching {
                client.shell(command).output.trim()
            }
        }
    }

    suspend fun sendKeyEvent(keyCode: Int): Result<String> = shell("input keyevent $keyCode")

    suspend fun sendText(text: String): Result<String> {
        if (text.isBlank()) return Result.success("")
        val escaped = text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("'", "'\"'\"'")
            .replace(" ", "%s")
        return shell("input text '$escaped'")
    }

    suspend fun launchApp(packageName: String): Result<String> =
        shell("monkey -p $packageName -c android.intent.category.LEANBACK_LAUNCHER 1 || monkey -p $packageName -c android.intent.category.LAUNCHER 1")

    suspend fun forceStop(packageName: String): Result<String> =
        shell("am force-stop $packageName")

    suspend fun clearData(packageName: String): Result<String> =
        shell("pm clear $packageName")

    suspend fun setAppEnabled(packageName: String, enabled: Boolean): Result<String> {
        val cmd = if (enabled) "pm enable $packageName" else "pm disable-user --user 0 $packageName"
        return shell(cmd)
    }

    suspend fun uninstallApp(packageName: String): Result<String> =
        shell("pm uninstall --user 0 $packageName")

    suspend fun listApps(): Result<List<TvAppInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            val client = mutex.withLock {
                dadb ?: throw IllegalStateException("Нет подключения к ТВ")
            }

            fun queryPackages(args: String): Set<String> {
                val out = client.shell("pm list packages $args").output
                return out.lineSequence()
                    .map { it.trim() }
                    .filter { it.startsWith("package:") }
                    .map { it.removePrefix("package:").trim() }
                    .filter { it.isNotEmpty() }
                    .toSet()
            }

            val userPkgs = queryPackages("-3")
            val systemPkgs = queryPackages("-s")
            val disabledPkgs = queryPackages("-d")
            val allPkgs = (userPkgs + systemPkgs).sorted()

            allPkgs.map { pkg ->
                TvAppInfo(
                    packageName = pkg,
                    label = formatPackageLabel(pkg),
                    isSystem = pkg in systemPkgs && pkg !in userPkgs,
                    isDisabled = pkg in disabledPkgs
                )
            }
        }
    }

    private fun formatPackageLabel(packageName: String): String {
        return KNOWN_LABELS[packageName] ?: packageName
            .substringAfterLast('.')
            .replace('_', ' ')
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

    companion object {
        const val KEY_HOME = 3
        const val KEY_BACK = 4
        const val KEY_DPAD_UP = 19
        const val KEY_DPAD_DOWN = 20
        const val KEY_DPAD_LEFT = 21
        const val KEY_DPAD_RIGHT = 22
        const val KEY_DPAD_CENTER = 23
        const val KEY_VOLUME_UP = 24
        const val KEY_VOLUME_DOWN = 25
        const val KEY_POWER = 26
        const val KEY_MENU = 82
        const val KEY_PLAY_PAUSE = 85
        const val KEY_NEXT = 87
        const val KEY_PREVIOUS = 88
        const val KEY_MUTE = 164
        const val KEY_SETTINGS = 176

        private val KNOWN_LABELS = mapOf(
            "com.google.android.youtube.tv" to "YouTube TV",
            "com.netflix.ninja" to "Netflix",
            "com.amazon.amazonvideo.livingroom" to "Prime Video",
            "ru.kinopoisk.tv" to "Кинопоиск",
            "ru.ivi.client" to "Иви",
            "tv.okko.androidtv" to "Okko",
            "com.vk.tv" to "VK Видео",
            "com.google.android.apps.tv.launcherx" to "Google TV Home",
            "com.android.vending" to "Play Маркет",
            "com.android.tv.settings" to "Настройки ТВ",
            "org.videolan.vlc" to "VLC",
            "com.mxtech.videoplayer.ad" to "MX Player",
            "com.liskovsoft.smarttubetv.beta" to "SmartTube",
            "com.yablio.sendfilestotv" to "Send Files to TV"
        )
    }
}

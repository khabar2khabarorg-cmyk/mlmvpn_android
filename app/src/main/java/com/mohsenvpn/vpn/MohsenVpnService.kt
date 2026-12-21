package com.mohsenvpn.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.Os
import com.mohsenvpn.MainActivity
import hev.htproxy.TProxyService
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

class MohsenVpnService : VpnService() {
    private var tun: ParcelFileDescriptor? = null
    private var aether: Process? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopTunnel()
            ACTION_START -> {
                startForeground(NOTIFICATION_ID, notification("در حال راه‌اندازی موتور Aether"))
                Thread({ startTunnel() }, "mohsen-vpn-start").start()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTunnel() {
        try {
            val abi = Build.SUPPORTED_ABIS.firstOrNull { it == "arm64-v8a" || it == "armeabi-v7a" }
                ?: throw IllegalStateException("این دستگاه با ABI پشتیبانی‌شده سازگار نیست")
            // Android extracts jniLibs into the executable nativeLibraryDir.
            // Executing a copied binary from filesDir can fail with EACCES on modern Android.
            val binary = File(applicationInfo.nativeLibraryDir, "libaether.so")
            if (!binary.isFile || !binary.canExecute()) {
                throw IllegalStateException("فایل اجرایی Aether در پوشهٔ native برنامه پیدا نشد یا مجوز اجرا ندارد: ${binary.absolutePath}")
            }

            val log = File(filesDir, "aether.log")
            aether = ProcessBuilder(binary.absolutePath, "--masque", "--turbo", "-4")
                .redirectErrorStream(true)
                .redirectOutput(log)
                .start()

            if (!waitForSocks()) {
                val detail = if (log.exists()) log.readText().takeLast(1200) else "بدون گزارش"
                throw IllegalStateException("Aether SOCKS5 روی پورت 1819 آماده نشد: $detail")
            }

            val builder = Builder()
                .setSession("MOHSEN VPN • Aether")
                .setMtu(1400)
                .addAddress("198.18.0.1", 30)
                .addAddress("fd00:1:fd00:1::1", 126)
                .addDnsServer("1.1.1.1")
                .addDnsServer("1.0.0.1")
                .addRoute("0.0.0.0", 0)
                .addRoute("::", 0)
                .addDisallowedApplication(packageName)
            if (Build.VERSION.SDK_INT >= 29) builder.setMetered(false)
            tun = builder.establish() ?: throw IllegalStateException("Android نتوانست رابط VPN را ایجاد کند")

            val config = File(filesDir, "hev.yml")
            config.writeText(
                "tunnel:\n  name: tun0\n  mtu: 1400\n  ipv4: 198.18.0.1\n  ipv6: 'fd00:1:fd00:1::1'\n" +
                "socks5:\n  address: 127.0.0.1\n  port: 1819\n  domain-address-type: unspec\n  udp: 'udp'\n" +
                "misc:\n  log-level: info\n  tcp-buffer-size: 32768\n"
            )

            if (!TProxyService.TProxyStartService(config.absolutePath, tun!!.fd)) {
                throw IllegalStateException("پل TUN-to-SOCKS نتوانست شروع شود")
            }

            isRunning = true
            updateNotification("تونل راه‌اندازی شد؛ در انتظار تأیید عبور ترافیک")
            monitorCore()
        } catch (error: Exception) {
            isRunning = false
            updateNotification("خطای اتصال: ${error.message ?: "نامشخص"}")
            stopTunnel()
        }
    }

    private fun waitForSocks(): Boolean {
        repeat(90) {
            if (aether?.isAlive != true) return false
            try {
                Socket().use { it.connect(InetSocketAddress("127.0.0.1", 1819), 500) }
                return true
            } catch (_: Exception) {
                try { Thread.sleep(1000) } catch (_: InterruptedException) { return false }
            }
        }
        return false
    }

    private fun monitorCore() {
        while (isRunning) {
            if (aether?.isAlive != true || !TProxyService.TProxyIsRunning()) {
                updateNotification("تونل متوقف شد؛ اتصال برقرار نیست")
                stopTunnel()
                return
            }
            try { Thread.sleep(2500) } catch (_: InterruptedException) { return }
        }
    }

    private fun stopTunnel() {
        isRunning = false
        try { TProxyService.TProxyStopService() } catch (_: Exception) {}
        try { tun?.close() } catch (_: Exception) {}
        tun = null
        try { aether?.destroy() } catch (_: Exception) {}
        aether = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun notification(message: String): Notification {
        val channelId = "mohsen_vpn"
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channelId, "MOHSEN VPN", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("MOHSEN VPN")
            .setContentText(message)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(message: String) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification(message))
    }

    companion object {
        const val ACTION_START = "com.mohsenvpn.START"
        const val ACTION_STOP = "com.mohsenvpn.STOP"
        private const val NOTIFICATION_ID = 42
        @Volatile var isRunning: Boolean = false
            private set
    }
}

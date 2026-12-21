package com.mohsenvpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.mohsenvpn.vpn.MohsenVpnService

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var action: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.statusText)
        action = findViewById(R.id.connectButton)
        action.setOnClickListener {
            if (MohsenVpnService.isRunning) {
                startService(Intent(this, MohsenVpnService::class.java).setAction(MohsenVpnService.ACTION_STOP))
            } else {
                val consent = VpnService.prepare(this)
                if (consent != null) startActivityForResult(consent, REQUEST_VPN)
                else startVpn()
            }
        }
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) render()
    }

    @Deprecated("Deprecated in Android API, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_VPN && resultCode == RESULT_OK) startVpn()
        render()
    }

    private fun startVpn() {
        val intent = Intent(this, MohsenVpnService::class.java).setAction(MohsenVpnService.ACTION_START)
        startForegroundService(intent)
        status.text = "در حال آماده‌سازی مسیر امن…"
        action.text = "در حال اتصال"
        action.isEnabled = false
        action.postDelayed({ action.isEnabled = true; render() }, 1800)
    }

    private fun render() {
        val connected = MohsenVpnService.isRunning
        status.text = if (connected) "اتصال برقرار است" else "آماده برای اتصال"
        action.text = if (connected) "قطع اتصال" else "اتصال هوشمند"
        action.isEnabled = true
    }

    companion object { private const val REQUEST_VPN = 701 }
}

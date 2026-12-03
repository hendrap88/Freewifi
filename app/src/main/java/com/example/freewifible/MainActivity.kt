package com.example.freewifible

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.ParcelUuid
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.UUID

class MainActivity : Activity() {

    private lateinit var status: TextView
    private var advertiser: BluetoothLeAdvertiser? = null
    private var isAdvertising = false

    private val callback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
            runOnUiThread {
                isAdvertising = true
                status.text = "FREE WIFI AKTIF"
            }
        }

        override fun onStartFailure(errorCode: Int) {
            runOnUiThread {
                isAdvertising = false
                status.text = "Gagal: $errorCode"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        status = TextView(this).apply {
            text = "FREE WIFI SIAP"
            textSize = 22f
        }

        val start = Button(this).apply {
            text = "MULAI SIARAN"
            setOnClickListener { mulai() }
        }

        val stop = Button(this).apply {
            text = "STOP"
            setOnClickListener { berhenti() }
        }

        setContentView(
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(30, 60, 30, 30)
                addView(status)
                addView(start)
                addView(stop)
            }
        )
    }

    private fun hasAdvertisePermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val permissions = arrayOf(
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT
        )
        return permissions.all {
            checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    private fun mulai() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val permissions = arrayOf(
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT
            )
            val missing = permissions.filter {
                checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) {
                requestPermissions(missing.toTypedArray(), 10)
                return
            }
        }

        val manager =
            getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter

        if (adapter == null) {
            status.text = "BLE tidak tersedia"
            return
        }

        if (!adapter.isEnabled) {
            status.text = "Aktifkan Bluetooth"
            return
        }

        advertiser = adapter.bluetoothLeAdvertiser
        if (advertiser == null) {
            status.text = "BLE tidak tersedia"
            return
        }

        if (isAdvertising) {
            advertiser?.stopAdvertising(callback)
        }

        val data = AdvertiseData.Builder()
            .addManufacturerData(0xFFFF, "FREE WIFI".toByteArray(Charsets.UTF_8))
            .addServiceUuid(
                ParcelUuid(UUID.fromString("0000FD6F-0000-1000-8000-00805F9B34FB"))
            )
            .build()

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
            .setConnectable(false)
            .setTimeout(0)
            .build()

        advertiser?.startAdvertising(settings, data, callback)
    }

    @SuppressLint("MissingPermission")
    private fun berhenti() {
        if (isAdvertising && hasAdvertisePermission()) {
            advertiser?.stopAdvertising(callback)
        }
        isAdvertising = false
        status.text = "SIARAN BERHENTI"
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 10 &&
            grantResults.isNotEmpty() &&
            grantResults.all { it == PackageManager.PERMISSION_GRANTED }
        ) {
            mulai()
        } else if (requestCode == 10) {
            status.text = "Izin Bluetooth ditolak"
        }
    }

    override fun onDestroy() {
        berhenti()
        super.onDestroy()
    }
}
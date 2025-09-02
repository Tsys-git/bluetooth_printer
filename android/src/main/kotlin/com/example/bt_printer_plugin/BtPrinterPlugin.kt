package com.example.bt_printer_plugin

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.Build
import androidx.annotation.NonNull
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.io.IOException
import java.util.*

class BtPrinterPlugin : FlutterPlugin, MethodChannel.MethodCallHandler {
    private lateinit var channel: MethodChannel
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null

    // Standard UUID for SPP (Serial Port Profile)
    private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    override fun onAttachedToEngine(@NonNull binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, "bt_printer_plugin")
        channel.setMethodCallHandler(this)
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "getPairedDevices" -> {
                val devices = getPairedDevices()
                result.success(devices)
            }

            "connect" -> {
                val address = call.argument<String>("address")
                if (address == null) {
                    result.error("INVALID_ADDRESS", "Bluetooth address is null", null)
                    return
                }
                val connected = connect(address)
                result.success(connected)
            }

            "printRawData" -> {
                val data = call.argument<String>("data")
                if (data == null) {
                    result.error("INVALID_DATA", "Print data is null", null)
                    return
                }
                val printed = printRaw(data)
                result.success(printed)
            }

            else -> {
                result.notImplemented()
            }
        }
    }

    private fun getPairedDevices(): List<Map<String, String>> {
        val pairedDevices: Set<BluetoothDevice>? = bluetoothAdapter?.bondedDevices
        val devicesList = ArrayList<Map<String, String>>()
        pairedDevices?.forEach { device ->
            devicesList.add(
                mapOf(
                    "name" to (device.name ?: "Unknown"),
                    "address" to device.address
                )
            )
        }
        return devicesList
    }

    private fun connect(address: String): Boolean {
        try {
            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return false

            val device = bluetoothAdapter.getRemoteDevice(address)

            bluetoothSocket?.close() // Close existing socket if any
            bluetoothSocket = device.createRfcommSocketToServiceRecord(MY_UUID)

            bluetoothAdapter.cancelDiscovery()
            bluetoothSocket?.connect()

            return bluetoothSocket?.isConnected == true
        } catch (e: IOException) {
            e.printStackTrace()
            return false
        }
    }

    private fun printRaw(data: String): Boolean {
        return try {
            val outputStream = bluetoothSocket?.outputStream
            if (outputStream != null) {
                outputStream.write(data.toByteArray(Charsets.UTF_8))
                outputStream.flush()
                true
            } else {
                false
            }
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    override fun onDetachedFromEngine(@NonNull binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
        bluetoothSocket?.close()
    }
}

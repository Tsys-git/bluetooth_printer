package com.example.bt_printer_plugin

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.io.IOException
import java.io.OutputStream
import java.util.*

class BtPrinterPlugin : FlutterPlugin, MethodChannel.MethodCallHandler {

    private lateinit var channel: MethodChannel
    private var bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "bt_printer_plugin")
        channel.setMethodCallHandler(this)
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "getPairedDevices" -> {
                try {
                    val devices = bluetoothAdapter?.bondedDevices?.map {
                        mapOf("name" to it.name, "address" to it.address)
                    } ?: emptyList()
                    result.success(devices)
                } catch (e: Exception) {
                    Log.e("BT_PRINTER", "Failed to get paired devices", e)
                    result.error(
                        "GET_DEVICES_ERROR",
                        "Could not fetch paired devices",
                        e.localizedMessage
                    )
                }
            }

            "connect" -> {
                val address = call.argument<String>("address")
                print("address : $address");
                if (address.isNullOrEmpty()) {
                    result.error("INVALID_ADDRESS", "Bluetooth address is null or empty", null)
                    return
                }
                val success = connectToDevice(address)
                result.success(success)
            }

            "printRawData" -> {
                val data = call.argument<String>("data")
                if (data.isNullOrEmpty()) {
                    result.error("INVALID_DATA", "Print data is null or empty", null)
                    return
                }
                val success = sendRawData(data)
                result.success(success)
            }

            else -> result.notImplemented()
        }
    }

    private fun connectToDevice(address: String): Boolean {
        return try {
            // Close existing connection if any
            socket?.close()

            val device: BluetoothDevice? = bluetoothAdapter?.getRemoteDevice(address)
            if (device == null) {
                Log.e("BT_PRINTER", "Device not found for address: $address")
                return false
            }

            val uuid = device.uuids?.firstOrNull()?.uuid
                ?: UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

            socket = device.createRfcommSocketToServiceRecord(uuid)
            bluetoothAdapter?.cancelDiscovery()
            socket?.connect()
            outputStream = socket?.outputStream
            true
        } catch (e: IOException) {
            Log.e("BT_PRINTER", "Connection failed", e)
            false
        } catch (e: SecurityException) {
            Log.e("BT_PRINTER", "Bluetooth permission denied", e)
            false
        } catch (e: Exception) {
            Log.e("BT_PRINTER", "Unexpected error while connecting", e)
            false
        }
    }

    private fun sendRawData(data: String): Boolean {
        return try {
            if (outputStream == null) {
                Log.e("BT_PRINTER", "OutputStream is null. Connect first.")
                return false
            }
            outputStream?.write(data.toByteArray(Charsets.UTF_8))
            outputStream?.flush()
            true
        } catch (e: IOException) {
            Log.e("BT_PRINTER", "Error writing to output stream", e)
            false
        } catch (e: Exception) {
            Log.e("BT_PRINTER", "Unexpected print error", e)
            false
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        try {
            outputStream?.close()
            socket?.close()
        } catch (e: IOException) {
            Log.e("BT_PRINTER", "Error closing resources", e)
        }
        channel.setMethodCallHandler(null)
    }
}

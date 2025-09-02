import 'dart:async';
import 'package:flutter/services.dart';

class BtPrinterPlugin {
  static const MethodChannel _channel = MethodChannel('bt_printer_plugin');

  static Future<List<Map<String, String>>> getPairedDevices() async {
    final List? devices = await _channel.invokeMethod<List>('getPairedDevices');
    if (devices == null) return [];

    return devices.map<Map<String, String>>((device) {
      final map = Map<String, String>.from(device as Map);
      return map;
    }).toList();
  }

  static Future<bool> connect(String address) async {
    final bool? result =
    await _channel.invokeMethod<bool>('connect', {'address': address});
    return result ?? false;
  }

  static Future<bool> printRaw(String data) async {
    final bool? result =
    await _channel.invokeMethod<bool>('printRawData', {'data': data});
    return result ?? false;
  }
}

import 'package:flutter/services.dart';

import 'bt_printer_plugin_platform_interface.dart';

class BtPrinterPlugin {
  static const MethodChannel _channel = MethodChannel('bt_printer_plugin');

  static Future<List<Map<String, String>>> getPairedDevices() async {
    final devices = await _channel.invokeMethod<List>('getPairedDevices');

    if (devices == null) return [];

    return devices.map((item) {
      final map = (item as Map).map((key, value) {
        return MapEntry(
          key?.toString() ?? '',
          value?.toString() ?? '',
        );
      });
      return Map<String, String>.from(map);
    }).toList();
  }


  static Future<bool> connect(String address) async {
    return await _channel.invokeMethod<bool>('connect', {"address": address}) ??
        false;
  }

  static Future<bool> printRaw(String data) async {
    return await _channel.invokeMethod<bool>('printRawData', {"data": data}) ??
        false;
  }

  Future<String?> getPlatformVersion() {
    return BtPrinterPluginPlatform.instance.getPlatformVersion();
  }
}

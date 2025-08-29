import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'bt_printer_plugin_platform_interface.dart';

/// An implementation of [BtPrinterPluginPlatform] that uses method channels.
class MethodChannelBtPrinterPlugin extends BtPrinterPluginPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('bt_printer_plugin');

  @override
  Future<String?> getPlatformVersion() async {
    final version =
        await methodChannel.invokeMethod<String>('getPlatformVersion');
    return version;
  }
}

import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'bt_printer_plugin_method_channel.dart';

abstract class BtPrinterPluginPlatform extends PlatformInterface {
  /// Constructs a BtPrinterPluginPlatform.
  BtPrinterPluginPlatform() : super(token: _token);

  static final Object _token = Object();

  static BtPrinterPluginPlatform _instance = MethodChannelBtPrinterPlugin();

  /// The default instance of [BtPrinterPluginPlatform] to use.
  ///
  /// Defaults to [MethodChannelBtPrinterPlugin].
  static BtPrinterPluginPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [BtPrinterPluginPlatform] when
  /// they register themselves.
  static set instance(BtPrinterPluginPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }
}

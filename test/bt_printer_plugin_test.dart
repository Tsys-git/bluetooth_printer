import 'package:flutter_test/flutter_test.dart';
import 'package:bt_printer_plugin/bt_printer_plugin.dart';
import 'package:bt_printer_plugin/bt_printer_plugin_platform_interface.dart';
import 'package:bt_printer_plugin/bt_printer_plugin_method_channel.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockBtPrinterPluginPlatform
    with MockPlatformInterfaceMixin
    implements BtPrinterPluginPlatform {
  @override
  Future<String?> getPlatformVersion() => Future.value('42');
}

void main() {
  final BtPrinterPluginPlatform initialPlatform =
      BtPrinterPluginPlatform.instance;

  test('$MethodChannelBtPrinterPlugin is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelBtPrinterPlugin>());
  });

  test('getPlatformVersion', () async {
    BtPrinterPlugin btPrinterPlugin = BtPrinterPlugin();
    MockBtPrinterPluginPlatform fakePlatform = MockBtPrinterPluginPlatform();
    BtPrinterPluginPlatform.instance = fakePlatform;

    expect(await btPrinterPlugin.getPlatformVersion(), '42');
  });
}

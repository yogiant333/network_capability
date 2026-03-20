import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:network_capability/network_capability_method_channel.dart';

void main() {
  MethodChannelNetworkCapability platform = MethodChannelNetworkCapability();
  const MethodChannel channel = MethodChannel('network_capability');

  TestWidgetsFlutterBinding.ensureInitialized();

  setUp(() {
    channel.setMockMethodCallHandler((MethodCall methodCall) async {
      return '42';
    });
  });

  tearDown(() {
    channel.setMockMethodCallHandler(null);
  });

  test('getPlatformVersion', () async {
    expect(await platform.getPlatformVersion(), '42');
  });
}

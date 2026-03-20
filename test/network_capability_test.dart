import 'package:flutter_test/flutter_test.dart';
import 'package:network_capability/network_capability.dart';
import 'package:network_capability/network_capability_platform_interface.dart';
import 'package:network_capability/network_capability_method_channel.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockNetworkCapabilityPlatform 
    with MockPlatformInterfaceMixin
    implements NetworkCapabilityPlatform {

  @override
  Future<String?> getPlatformVersion() => Future.value('42');

  @override
  Future<bool?> changeNetwork(String type) {
    // TODO: implement changeNetwork
    throw UnimplementedError();
  }

  @override
  Future<bool?> resetNetwork() {
    // TODO: implement resetNetwork
    throw UnimplementedError();
  }
}

void main() {
  final NetworkCapabilityPlatform initialPlatform = NetworkCapabilityPlatform.instance;

  test('$MethodChannelNetworkCapability is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelNetworkCapability>());
  });

  test('getPlatformVersion', () async {
    NetworkCapability networkCapabilityPlugin = NetworkCapability();
    MockNetworkCapabilityPlatform fakePlatform = MockNetworkCapabilityPlatform();
    NetworkCapabilityPlatform.instance = fakePlatform;
  
    expect(await NetworkCapability.getPlatformVersion(), '42');
  });
}

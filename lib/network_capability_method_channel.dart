import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'network_capability_platform_interface.dart';

/// An implementation of [NetworkCapabilityPlatform] that uses method channels.
class MethodChannelNetworkCapability extends NetworkCapabilityPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('network_capability');

  @override
  Future<String?> getPlatformVersion() async {
    final version =
        await methodChannel.invokeMethod<String>('getPlatformVersion');
    return version;
  }

  @override
  Future<bool?> changeNetwork(String type) async {
    final version =
        await methodChannel.invokeMethod<bool>('changeNetwork', {'type': type});
    return version;
  }

  @override
  Future<bool?> resetNetwork() async {
    final version = await methodChannel.invokeMethod<bool>('resetNetwork');
    return version;
  }
}

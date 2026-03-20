import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'network_capability_method_channel.dart';

abstract class NetworkCapabilityPlatform extends PlatformInterface {
  /// Constructs a NetworkCapabilityPlatform.
  NetworkCapabilityPlatform() : super(token: _token);

  static final Object _token = Object();

  static NetworkCapabilityPlatform _instance = MethodChannelNetworkCapability();

  /// The default instance of [NetworkCapabilityPlatform] to use.
  ///
  /// Defaults to [MethodChannelNetworkCapability].
  static NetworkCapabilityPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [NetworkCapabilityPlatform] when
  /// they register themselves.
  static set instance(NetworkCapabilityPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }

  Future<bool?> changeNetwork(String type) {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }

  Future<bool?> resetNetwork() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }
}

import 'network_capability_platform_interface.dart';

class NetworkCapability {
  static String WIFI = 'WIFI';
  static String SIM = 'SIM';
  static String LAN = 'LAN';

  static Future<String?> getPlatformVersion() {
    return NetworkCapabilityPlatform.instance.getPlatformVersion();
  }

  //切换网络时，如果该网络未开启，会卡在这里
  static Future<bool?> changeNetwork(String type) {
    return NetworkCapabilityPlatform.instance.changeNetwork(type);
  }

  static Future<bool?> resetNetwork() {
    return NetworkCapabilityPlatform.instance.resetNetwork();
  }
}

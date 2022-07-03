package com.yy.network_capability

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import androidx.annotation.NonNull
import androidx.annotation.RequiresApi
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result


/** NetworkCapabilityPlugin */
class NetworkCapabilityPlugin : FlutterPlugin, MethodCallHandler {
    /// The MethodChannel that will the communication between Flutter and native Android
    ///
    /// This local reference serves to register the plugin with the Flutter Engine and unregister it
    /// when the Flutter Engine is detached from the Activity
    private lateinit var channel: MethodChannel
    private lateinit var connectivityManager: ConnectivityManager

    override fun onAttachedToEngine(@NonNull flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "network_capability")
        channel.setMethodCallHandler(this)
        connectivityManager =
            flutterPluginBinding.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    }

    /**
     * 是否已经回复
     */
    var hasReplay = false

    var thread: Thread? = null

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onMethodCall(@NonNull call: MethodCall, @NonNull result: Result) {
        println("NetworkCapabilityPlugin: " + call.method)
        when (call.method) {
            "getPlatformVersion" -> {
                result.success("Android ${Build.VERSION.RELEASE}")
            }
            "changeNetwork" -> {


                val callBack = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        super.onAvailable(network)


                        println("onAvailable")
                        println(network.toString())
                        // 可以通过下面代码将app接下来的请求都绑定到这个网络下请求
                        val re = if (Build.VERSION.SDK_INT >= 23) {
                            connectivityManager.bindProcessToNetwork(network);
                        } else {
                            // 23后这个方法舍弃了
                            ConnectivityManager.setProcessDefaultNetwork(network);
                        }
                        println("bindProcessToNetwork: $re  $hasReplay")
//                        if (!hasReplay) {
                            hasReplay = true

                            try {
                                result.success(re)
                                thread!!.interrupt()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
//                        }
                        // 调用这个方法会没法上网
//                        connectivityManager.unregisterNetworkCallback(this)
                    }

                    override fun onUnavailable() {
                        super.onUnavailable()
                        println("onUnavailable $hasReplay")
//                        if (!hasReplay) {
                            hasReplay = true

                            try {
                                result.success(false)
                                thread!!.interrupt()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
//                        }
//                        connectivityManager.unregisterNetworkCallback(this)
                        //指定网络失败，则重置网络
                        resetNetwork()
                    }
                }




                hasReplay = false
                val builder = NetworkRequest.Builder()
                val type = call.argument<String>("type")
                // 设置指定的网络传输类型
                if (type.equals("WIFI")) {
                    builder.addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                } else if (type.equals("SIM")) {
                    builder.addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR) //(蜂窝传输) 等于手机网络
                } else {
                    if (!hasReplay) {
                        hasReplay = true
                        result.success(false)
                    }
                    return
                }
                // 设置感兴趣的网络功能
                builder.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)

                thread = Thread() {
                    kotlin.run {
                        try {//5s后未返回结果，则返回失败
                            Thread.sleep(5000)
                            if (!hasReplay) {
                                println("5s后未返回结果，返回失败")
                                connectivityManager.unregisterNetworkCallback(callBack)
                                resetNetwork()
                                hasReplay = true

                                try {
                                    result.success(false)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                thread!!.start()


                connectivityManager.requestNetwork(builder.build(), callBack)
            }
            "resetNetwork" -> {
                // 也可以在将来某个时间取消这个绑定网络的设置
                val re = if (Build.VERSION.SDK_INT >= 23) {
                    connectivityManager.bindProcessToNetwork(null);
                } else {
                    ConnectivityManager.setProcessDefaultNetwork(null);
                }
                println("resetNetwork: $re")
                try {
                    result.success(re)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            else -> {
                result.notImplemented()
            }
        }
    }

    fun resetNetwork(): Boolean {
        println("resetNetwork")
        return if (Build.VERSION.SDK_INT >= 23) {
            connectivityManager.bindProcessToNetwork(null);
        } else {
            ConnectivityManager.setProcessDefaultNetwork(null);
        }
    }

    override fun onDetachedFromEngine(@NonNull binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }
}

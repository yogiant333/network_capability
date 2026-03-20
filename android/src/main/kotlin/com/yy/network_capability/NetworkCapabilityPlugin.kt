package com.yy.network_capability

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.*
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.annotation.RequiresApi
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result
import io.flutter.plugin.common.PluginRegistry
import java.util.*

/** NetworkCapabilityPlugin */
class NetworkCapabilityPlugin : FlutterPlugin, MethodCallHandler, ActivityAware,
    PluginRegistry.ActivityResultListener {
    /// The MethodChannel that will the communication between Flutter and native Android
    ///
    /// This local reference serves to register the plugin with the Flutter Engine and unregister it
    /// when the Flutter Engine is detached from the Activity
    private lateinit var channel: MethodChannel
    private lateinit var connectivityManager: ConnectivityManager

    override fun onAttachedToEngine(@NonNull flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        context = flutterPluginBinding.applicationContext
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "network_capability")
        channel.setMethodCallHandler(this)
        connectivityManager =
            flutterPluginBinding.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }


    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onMethodCall(@NonNull call: MethodCall, @NonNull result: Result) {
        println("NetworkCapabilityPlugin: " + call.method)
        when (call.method) {
            "getPlatformVersion" -> {
                result.success("Android ${Build.VERSION.RELEASE}")
            }

            "changeNetwork" -> {
                if (requestWriteSettings()) {
                    result.success(false)
                    return
                }

                val callBack = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        super.onAvailable(network)
                        println("onAvailable")
                        println(network.toString())
                        // 可以通过下面代码将app接下来的请求都绑定到这个网络下请求
                        val re = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            connectivityManager.bindProcessToNetwork(network);
                        } else {
                            // 23后这个方法舍弃了
                            ConnectivityManager.setProcessDefaultNetwork(network);
                        }
                        // 调用这个方法会没法上网
//                        connectivityManager.unregisterNetworkCallback(this)
                    }

                    override fun onUnavailable() {
                        super.onUnavailable()
                        println("onUnavailable")
//                        connectivityManager.unregisterNetworkCallback(this)
                        //指定网络失败，则重置网络
                        resetNetwork()
                    }
                }

                val builder = NetworkRequest.Builder()
                val type = call.argument<String>("type")
                // 设置指定的网络传输类型
                if (type.equals("WIFI")) {
                    builder.addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                } else if (type.equals("SIM")) {
                    builder.addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR) //(蜂窝传输) 等于手机网络
                } else if (type.equals("LAN")) {
                    builder.addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET) //(蜂窝传输) 等于手机网络
                }

                // 设置感兴趣的网络功能
                builder.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                connectivityManager.requestNetwork(builder.build(), callBack)
                result.success(true)
            }

            "resetNetwork" -> {
                if (requestWriteSettings()) {
                    result.success(false)
                }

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


    /**
     *
     * 申请权限
     *
     */
    private fun requestWriteSettings(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            println("requestWriteSettings")
            //大于等于23 请求权限
            return if (!Settings.System.canWrite(context)) {
                println("申请权限")
                Toast.makeText(context, "请允许设置网络权限", Toast.LENGTH_SHORT).show()
                val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                intent.data = Uri.parse("package:" + context?.packageName)
                activity?.startActivityForResult(intent, sRequestCode)

                true
            } else {
                println("已拥有权限")
                false
            }
        } else {
            //小于23直接设置
            println("无需申请权限")
            return false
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

    private var context: Context? = null
    private var activity: Activity? = null

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
    }

    override fun onDetachedFromActivityForConfigChanges() {
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
    }

    override fun onDetachedFromActivity() {
    }

    val sRequestCode = 11111
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        println("onActivityResult")
        when (requestCode) {
            sRequestCode -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        println("RESULT_OK: " + data.toString())
                    }

                    Activity.RESULT_CANCELED -> {
                        println("RESULT_CANCELED: " + data.toString())
                    }

                    else -> {
                        println("resultCode: $resultCode")
                    }
                }
            }

            else -> {
            }
        }
        return false
    }
}

package edu.rdp.resource_distribution_app

import android.content.Intent
import android.net.Uri
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(engine: FlutterEngine) {
        super.configureFlutterEngine(engine)
        MethodChannel(engine.dartExecutor.binaryMessenger, "sharekind/maps").setMethodCallHandler { call, result ->
            if (call.method != "directions") {
                result.notImplemented()
            } else {
                val uri = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
                    .appendQueryParameter("api", "1")
                    .appendQueryParameter("destination", call.arguments as String).build()
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    result.success(null)
                } catch (e: Exception) {
                    result.error("maps", "No map app or browser available", null)
                }
            }
        }
    }
}

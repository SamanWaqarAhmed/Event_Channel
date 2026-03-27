package com.mfsys.ca.event_channel

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.EventChannel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager


class MainActivity : FlutterActivity() {

    private val CHANNEL = "com.mfsys.ca.event_channel"
    private val VOLUME_CHANNEL = "com.mfsys.ca.volume_channel"

    // object to listen to volume updates
    private var volumeReceiver: BroadcastReceiver? = null
    // google recommended API to get device location
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    // listener that receive location updates
    private var locationCallback: LocationCallback? = null
    // setup area for channel
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

    // create location service update (start,stop,update)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

                       // Location Updates

        EventChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
            .setStreamHandler(object : EventChannel.StreamHandler {  //defines what happens when flutter start and stop listening

                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                    startLocationUpdates(events)   // call function that starts or stops GPS
                }

                override fun onCancel(arguments: Any?) {
                    stopLocationUpdates()          // stops GPS to save battery
                }
            })


                             // Volume Updates

        EventChannel(flutterEngine.dartExecutor.binaryMessenger, VOLUME_CHANNEL)
            .setStreamHandler(object : EventChannel.StreamHandler {

                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                            // get,set android audio system
                    val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                           // listener for broadcast events
                    volumeReceiver = object : BroadcastReceiver() {
                           // runs when volume changes
                        override fun onReceive(context: Context?, intent: Intent?) {
                          // current music volume level
                            val volume =
                                audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                          // sends data to flutter
                            events?.success(volume)
                        }
                    }
                  // start listening for volume change events
                    registerReceiver(
                        volumeReceiver,
                        IntentFilter("android.media.VOLUME_CHANGED_ACTION")
                    )
                }

                override fun onCancel(arguments: Any?) {
                 // stop listening when flutter cancel
                    volumeReceiver?.let {
                        unregisterReceiver(it)
                    }
                }
            })
    }

    @SuppressLint("MissingPermission")
    // starts GPS tracking
    private fun startLocationUpdates(events: EventChannel.EventSink?) {
    // check for the permissions
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return  // stop function if permission not granted
        }
        // configure location updates
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 3000
        ).build()
             // new location updates
        locationCallback = object : LocationCallback() {
            // run when new location arrive
            override fun onLocationResult(result: LocationResult) {
                // get latest GPS coordinates
                val location = result.lastLocation
                val data = HashMap<String, Double>()
                data["latitude"] = location?.latitude ?: 0.0
                data["longitude"] = location?.longitude ?: 0.0
                // sends data to flutter
                events?.success(data)
            }
        }
             // starts GPS updates
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            // ensure callback run on main thread
            Looper.getMainLooper()
        )
    }
            // stop GPS
    private fun stopLocationUpdates() {
        locationCallback?.let {
            // stop location updates
            fusedLocationClient.removeLocationUpdates(it)
        }
    }
}

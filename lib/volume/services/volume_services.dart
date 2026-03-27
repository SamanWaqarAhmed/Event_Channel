import 'package:flutter/services.dart';

class VolumeService {
  static const EventChannel _channel =
  EventChannel("com.mfsys.ca.volume_channel");

  Stream getVolumeStream() {
    return _channel.receiveBroadcastStream();
  }
}

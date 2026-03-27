import 'dart:async';
import 'package:flutter/services.dart';

class LocationService {
  static const EventChannel _eventChannel = EventChannel('com.mfsys.ca.event_channel');

  Stream<Map<dynamic, dynamic>> getLocationStream() {
    return _eventChannel
        .receiveBroadcastStream()
        .map((event) => Map<dynamic, dynamic>.from(event));
  }
}

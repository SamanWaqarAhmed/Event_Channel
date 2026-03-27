import 'package:flutter/material.dart';
import '../../volume/services/volume_services.dart';
import '../services/location_services.dart';


class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final LocationService _locationService = LocationService();
  final VolumeService _volumeService = VolumeService();

  String latitude = "0.0";
  String longitude = "0.0";
  int volumeLevel = 0;

  Stream? _locationStream;
  Stream? _volumeStream;

  @override
  void initState() {
    super.initState();

    // LOCATION
    _locationStream = _locationService.getLocationStream();

    _locationStream!.listen((event) {
      setState(() {
        latitude = event["latitude"].toString();
        longitude = event["longitude"].toString();
      });
    });

    // VOLUME
    _volumeStream = _volumeService.getVolumeStream();

    _volumeStream!.listen((event) {
      setState(() {
        volumeLevel = event;
      });
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text("EventChannel Demo"),
        backgroundColor: Colors.blue,
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [

            // LOCATION
            Text("Latitude: $latitude"),
            const SizedBox(height: 10),
            Text("Longitude: $longitude"),

            const SizedBox(height: 40),

            // VOLUME
            const Text(
              "Volume Level",
              style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
            ),

            const SizedBox(height: 10),

            Text(
              "$volumeLevel",
              style: const TextStyle(fontSize: 28),
            ),
          ],
        ),
      ),
    );
  }
}

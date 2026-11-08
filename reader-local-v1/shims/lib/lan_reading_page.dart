import 'package:flutter/material.dart';
import 'lan_reading_sync.dart';

// No entry point can reach this placeholder in Arc Reader; the LAN scope is null.
class LanReadingPage extends StatelessWidget {
  const LanReadingPage({super.key, required this.sync, required this.reduceMotion});
  final LanReadingSync sync;
  final bool reduceMotion;
  @override
  Widget build(BuildContext context) => const Scaffold(
    body: Center(child: Text('本地阅读器无需局域网服务')),
  );
}

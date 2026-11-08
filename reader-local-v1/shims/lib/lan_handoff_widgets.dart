import 'package:flutter/material.dart';
import 'catalog.dart';
import 'library_state.dart';
import 'lan_reading_sync.dart';

// Intentionally does not insert any inherited LAN service.
class LanSyncScope extends StatelessWidget {
  const LanSyncScope({super.key, this.sync, required this.child});
  final LanReadingSync? sync;
  final Widget child;
  static LanReadingSync? maybeOf(BuildContext context) => null;
  @override
  Widget build(BuildContext context) => child;
}

// Replaces the optional nearby-device toast with a transparent pass-through.
class LanHandoffMonitor extends StatelessWidget {
  const LanHandoffMonitor({
    super.key,
    required this.handoff,
    required this.onContinue,
    required this.reduceMotion,
    required this.noticeWrapper,
    required this.child,
  });
  final DisabledLanHandoff? handoff;
  final Future<void> Function(LanHandoffReceipt) onContinue;
  final bool reduceMotion;
  final Widget Function(Widget) noticeWrapper;
  final Widget child;
  @override
  Widget build(BuildContext context) => child;
}

class LanSendBookSheet extends StatelessWidget {
  const LanSendBookSheet({
    super.key,
    required this.sync,
    required this.book,
    required this.position,
    required this.reduceMotion,
  });
  final LanReadingSync sync;
  final Novel book;
  final ReadingPosition position;
  final bool reduceMotion;
  @override
  Widget build(BuildContext context) => const SizedBox.shrink();
}

import 'dart:async';
import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Arc Reader private on-device reading clock. Never claims historic reading
/// minutes from legacy chapter position timestamps.
class ArcReadingStats extends ChangeNotifier {
  ArcReadingStats._();
  static final ArcReadingStats instance = ArcReadingStats._();
  static const storageKey = 'arc_reader_daily_seconds_v1';
  SharedPreferences? _prefs;
  final Map<String, int> _seconds = {};
  Future<void> _writes = Future.value();

  static String dateKey(DateTime value) =>
      '${value.year.toString().padLeft(4, '0')}-'
      '${value.month.toString().padLeft(2, '0')}-'
      '${value.day.toString().padLeft(2, '0')}';

  Future<void> load() async {
    if (_prefs != null) return;
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(storageKey);
    if (raw != null) {
      try {
        final decoded = jsonDecode(raw);
        if (decoded is Map) {
          for (final entry in decoded.entries) {
            if (entry.key is String && entry.value is num) {
              _seconds[entry.key as String] = (entry.value as num).toInt().clamp(0, 86400);
            }
          }
        }
      } catch (_) { /* Empty stats are safer than corrupting book records. */ }
    }
    _prefs = prefs;
    notifyListeners();
  }

  int secondsFor(DateTime day) => _seconds[dateKey(day)] ?? 0;
  int get todaySeconds => secondsFor(DateTime.now());

  int get streak {
    var cursor = DateTime.now();
    // A rest day today does not destroy an otherwise active streak.
    if (secondsFor(cursor) < 60) cursor = cursor.subtract(const Duration(days: 1));
    var consecutive = 0;
    while (consecutive < 3660 && secondsFor(cursor) >= 60) {
      consecutive++;
      cursor = cursor.subtract(const Duration(days: 1));
    }
    return consecutive;
  }

  void addSeconds(String date, int seconds) {
    if (seconds <= 0) return;
    _seconds.update(date, (value) => value + seconds, ifAbsent: () => seconds);
    // Keep a rolling five-year window, not unbounded preferences.
    if (_seconds.length > 1850) {
      final keys = _seconds.keys.toList()..sort();
      for (final key in keys.take(keys.length - 1850)) { _seconds.remove(key); }
    }
    notifyListeners();
    final snapshot = jsonEncode(_seconds);
    final prefs = _prefs;
    if (prefs != null) {
      _writes = _writes.catchError((Object _) {}).then(
        (_) async { await prefs.setString(storageKey, snapshot); },
      );
    }
  }
}

/// Counts one second only when the actual reader is ready and foreground.
/// Suspend when a settings route covers it or Android goes inactive.
class ArcReaderSession {
  ArcReaderSession({required this.isReadable});
  final bool Function() isReadable;
  Timer? _ticker;
  String? _day;
  int _pending = 0;

  void start() {
    if (_ticker != null) return;
    _ticker = Timer.periodic(const Duration(seconds: 1), (_) {
      if (!isReadable()) { _flush(); return; }
      final key = ArcReadingStats.dateKey(DateTime.now());
      if (_day != null && _day != key) _flush();
      _day = key;
      _pending++;
      if (_pending >= 20) _flush();
    });
  }

  void _flush() {
    final day = _day, seconds = _pending;
    _day = null;
    _pending = 0;
    if (day != null && seconds > 0) ArcReadingStats.instance.addSeconds(day, seconds);
  }

  void stop() { _ticker?.cancel(); _ticker = null; _flush(); }
}

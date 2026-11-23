import 'dart:math' as math;
import 'dart:ui' show FontFeature;

import 'package:flutter/foundation.dart' show ValueListenable, ValueNotifier;
import 'package:flutter/material.dart';
import 'package:flutter/scheduler.dart';

/// FMV-GAUGE-SLOSH-001: a read-only liquid meter for reader brightness.
/// Input gestures belong to ReaderBrightnessGesture, never to this overlay.
class ArcSloshBrightnessGauge extends StatefulWidget {
  const ArcSloshBrightnessGauge({
    super.key,
    required this.level,
    this.reduceMotion = false,
  });
  final ValueListenable<double?> level;
  final bool reduceMotion;
  @override
  State<ArcSloshBrightnessGauge> createState() =>
      _ArcSloshBrightnessGaugeState();
}

class _ArcSloshBrightnessGaugeState extends State<ArcSloshBrightnessGauge>
    with TickerProviderStateMixin {
  late final AnimationController _visibility = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 190),
    reverseDuration: const Duration(milliseconds: 300),
  )..addStatusListener(_status);
  late final Ticker _ticker = createTicker(_frame);
  Duration? _lastFrame;
  double _target = .5, _liquid = .5, _velocity = 0;
  bool _shown = false;

  @override
  void initState() {
    super.initState();
    widget.level.addListener(_sync);
    _sync();
  }

  void _status(AnimationStatus status) {
    if (status == AnimationStatus.dismissed &&
        widget.level.value == null && mounted && _shown) {
      setState(() => _shown = false);
    }
  }

  void _sync() {
    final value = widget.level.value;
    if (value == null) {
      _ticker.stop();
      _lastFrame = null;
      if (widget.reduceMotion) {
        _visibility.value = 0;
        if (_shown && mounted) setState(() => _shown = false);
      } else {
        _visibility.reverse();
      }
      return;
    }
    _target = value.clamp(0.0, 1.0);
    if (!_shown) {
      _shown = true;
      _liquid = widget.reduceMotion
          ? _target
          : (_target - .08).clamp(0.0, 1.0);
      _velocity = 0;
    }
    if (widget.reduceMotion) {
      _ticker.stop();
      _liquid = _target;
      _velocity = 0;
      _visibility.value = 1;
    } else {
      _visibility.forward();
      if (!_ticker.isActive) {
        _lastFrame = null;
        _ticker.start();
      }
    }
    if (mounted) setState(() {});
  }

  void _frame(Duration elapsed) {
    if (!mounted) return;
    final seconds = _lastFrame == null
        ? 1 / 60
        : (elapsed - _lastFrame!).inMicroseconds / 1000000;
    _lastFrame = elapsed;
    final dt = seconds.clamp(.001, .034) / 2;
    for (var i = 0; i < 2; i++) {
      final acceleration = 215 * (_target - _liquid) - 25 * _velocity;
      _velocity += acceleration * dt;
      _liquid += _velocity * dt;
      if (_liquid < 0) {
        _liquid = 0;
        _velocity = math.max(0, -_velocity * .24);
      } else if (_liquid > 1) {
        _liquid = 1;
        _velocity = math.min(0, -_velocity * .24);
      }
    }
    if ((_liquid - _target).abs() < .0005 && _velocity.abs() < .005) {
      _liquid = _target;
      _velocity = 0;
      _ticker.stop();
      _lastFrame = null;
    }
    setState(() {});
  }

  @override
  void didUpdateWidget(covariant ArcSloshBrightnessGauge old) {
    super.didUpdateWidget(old);
    if (old.level != widget.level) {
      old.level.removeListener(_sync);
      widget.level.addListener(_sync);
      _sync();
    } else if (old.reduceMotion != widget.reduceMotion) {
      _sync();
    }
  }

  @override
  void dispose() {
    widget.level.removeListener(_sync);
    _ticker.dispose();
    _visibility.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (!_shown) return const SizedBox.shrink();
    final dark = Theme.of(context).brightness == Brightness.dark;
    final percent = (_target * 100).round();
    return IgnorePointer(
      child: FadeTransition(
        key: const ValueKey('arc-liquid-brightness-fade'),
        // Gesture-start signals the notifier immediately; never wait for
        // the asynchronous Android brightness read to begin this fade.
        opacity: CurvedAnimation(
          parent: _visibility,
          curve: Curves.easeOutCubic,
          reverseCurve: Curves.easeInCubic,
        ),
        child: Semantics(
          liveRegion: true,
          label: '阅读亮度 $percent%',
          child: SizedBox(
            key: const ValueKey('arc-liquid-brightness-gauge'),
            width: 26,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                // Only one capsule: no surrounding frosted card, padding,
                // shadow or second inset capsule. Half the previous meter.
                SizedBox(
                  width: 26,
                  height: 83,
                  child: CustomPaint(
                    key: const ValueKey('arc-liquid-brightness-fluid'),
                    painter: _BrightnessLiquidPainter(
                      level: _liquid,
                      velocity: widget.reduceMotion ? 0 : _velocity,
                      dark: dark,
                    ),
                  ),
                ),
                const SizedBox(height: 6),
                SizedBox(
                  width: 26,
                  child: Text(
                    '$percent%',
                    key: const ValueKey('arc-liquid-brightness-percent'),
                    textAlign: TextAlign.center,
                    maxLines: 1,
                    style: TextStyle(
                      color: dark ? Colors.white : Colors.black,
                      fontSize: 10.5,
                      fontWeight: FontWeight.w700,
                      letterSpacing: -.5,
                      fontFeatures: const [FontFeature.tabularFigures()],
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _BrightnessLiquidPainter extends CustomPainter {
  const _BrightnessLiquidPainter({
    required this.level,
    required this.velocity,
    required this.dark,
  });
  final double level, velocity;
  final bool dark;

  @override
  void paint(Canvas canvas, Size size) {
    // One narrow, continuous monochrome capsule; the fill is clipped to
    // this exact silhouette. No nested tank or outer glass plate.
    final capsule = RRect.fromRectAndRadius(
      Offset.zero & size,
      Radius.circular(size.width / 2),
    );
    canvas.drawRRect(
      capsule,
      Paint()..color = dark ? Colors.black : Colors.white,
    );
    final inside = capsule.deflate(1.8);
    final inner = inside.outerRect;
    canvas.save();
    canvas.clipRRect(inside);

    final y = inner.bottom - inner.height * level.clamp(0.0, 1.0);
    final tilt = (velocity * 1.45).clamp(-3.0, 3.0);
    final swell = math.min(2.5, velocity.abs() * .85);
    final meniscus = Path()
      ..moveTo(inner.left, y + tilt)
      ..cubicTo(
        inner.left + inner.width * .29,
        y - swell,
        inner.left + inner.width * .70,
        y + swell,
        inner.right,
        y - tilt,
      );
    final liquid = Path.from(meniscus)
      ..lineTo(inner.right, inner.bottom)
      ..lineTo(inner.left, inner.bottom)
      ..close();
    canvas.drawPath(
      liquid,
      Paint()..color = dark ? Colors.white : Colors.black,
    );
    canvas.drawPath(
      meniscus,
      Paint()
        ..color = dark ? const Color(0xff808080) : const Color(0xffb0b0b0)
        ..style = PaintingStyle.stroke
        ..strokeWidth = .75,
    );
    // Single subtle glint on the inner surface; no second frame.
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromLTWH(inner.left + 2.2, inner.top + 5, 1.3, 24),
        const Radius.circular(1),
      ),
      Paint()
        ..color = dark
            ? const Color(0x77ffffff)
            : const Color(0x66ffffff),
    );
    canvas.restore();

    canvas.drawRRect(
      capsule.deflate(.65),
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.3
        ..color = dark ? Colors.white : Colors.black,
    );
  }

  @override
  bool shouldRepaint(covariant _BrightnessLiquidPainter old) =>
      old.level != level || old.velocity != velocity || old.dark != dark;
}

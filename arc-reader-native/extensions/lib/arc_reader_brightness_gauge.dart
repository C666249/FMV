import 'dart:math' as math;

import 'package:flutter/foundation.dart' show Listenable, ValueListenable, ValueNotifier;
import 'package:flutter/material.dart';
import 'package:flutter/scheduler.dart';

/// FMV-GAUGE-SLOSH-001: a read-only liquid meter for reader brightness.
/// Input gestures belong to ReaderBrightnessGesture, never to this overlay.
class ArcSloshBrightnessGauge extends StatefulWidget {
  // Fast enough to react on the very first drag frame while still fading.
  static const entranceDuration = Duration(milliseconds: 90);
  static const exitDuration = Duration(milliseconds: 260);
  static const releaseHold = Duration(milliseconds: 1500);

  const ArcSloshBrightnessGauge({
    super.key,
    required this.level,
    this.limitReached,
    this.reduceMotion = false,
  });
  final ValueListenable<double?> level;
  /// 0 or 1 on a freshly reached brightness boundary; null otherwise.
  final ValueListenable<double?>? limitReached;
  final bool reduceMotion;
  @override
  State<ArcSloshBrightnessGauge> createState() =>
      _ArcSloshBrightnessGaugeState();
}

class _ArcSloshBrightnessGaugeState extends State<ArcSloshBrightnessGauge>
    with TickerProviderStateMixin {
  late final AnimationController _visibility = AnimationController(
    vsync: this,
    duration: ArcSloshBrightnessGauge.entranceDuration,
    reverseDuration: ArcSloshBrightnessGauge.exitDuration,
  )..addStatusListener(_status);
  late final AnimationController _limitStretch = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 135),
    reverseDuration: const Duration(milliseconds: 210),
  )..addStatusListener(_limitStatus);
  late final Ticker _ticker = createTicker(_frame);
  bool _stretchTop = true;
  Duration? _lastFrame;
  double _target = .5, _liquid = .5, _velocity = 0;
  bool _shown = false;

  @override
  void initState() {
    super.initState();
    widget.level.addListener(_sync);
    widget.limitReached?.addListener(_onLimitReached);
    _sync();
  }

  void _limitStatus(AnimationStatus status) {
    if (status == AnimationStatus.completed) _limitStretch.reverse();
  }

  void _onLimitReached() {
    final limit = widget.limitReached?.value;
    if (limit == null || !_shown || widget.reduceMotion) return;
    // The gesture layer emits one haptic on each new boundary crossing.
    _stretchTop = limit >= 1.0;
    _limitStretch.forward(from: 0);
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
    if (old.limitReached != widget.limitReached) {
      old.limitReached?.removeListener(_onLimitReached);
      widget.limitReached?.addListener(_onLimitReached);
    }
  }

  @override
  void dispose() {
    widget.level.removeListener(_sync);
    widget.limitReached?.removeListener(_onLimitReached);
    _ticker.dispose();
    _limitStretch.dispose();
    _visibility.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (!_shown) return const SizedBox.shrink();
    final percent = (_target * 100).round();
    return IgnorePointer(
      child: AnimatedBuilder(
        animation: Listenable.merge([_visibility, _limitStretch]),
        builder: (context, child) {
          final progress = _visibility.value.clamp(0.0, 1.0);
          // Enter from the right edge; HUD stays fixed at screen midpoint.
          final slide = _visibility.status == AnimationStatus.reverse
              ? 12.0
              : 12.0;
          return Transform.translate(
            key: const ValueKey('arc-brightness-slide-from-right'),
            offset: Offset(slide * (1 - progress), 0),
            child: Transform.scale(
              alignment: Alignment.centerRight,
              scaleY: .96 + .04 * progress,
              child: Transform.scale(
                key: const ValueKey('arc-brightness-limit-stretch'),
                alignment: _stretchTop
                    ? Alignment.bottomCenter
                    : Alignment.topCenter,
                scaleY: 1 + (widget.reduceMotion
                    ? 0
                    : .19 * _limitStretch.value),
                child: child,
              ),
            ),
          );
        },
        child: FadeTransition(
          key: const ValueKey('arc-liquid-brightness-fade'),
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
              width: 8,
              height: 98,
              child: CustomPaint(
                key: const ValueKey('arc-liquid-brightness-fluid'),
                painter: _BrightnessLiquidPainter(
                  level: _liquid,
                  velocity: widget.reduceMotion ? 0 : _velocity,
                ),
              ),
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
  });
  final double level, velocity;

  @override
  void paint(Canvas canvas, Size size) {
    // ONE transparent glass shell (no inner tank, backdrop card or shadow).
    final capsule = RRect.fromRectAndRadius(
      Offset.zero & size,
      Radius.circular(size.width / 2),
    );
    // The page shows through the unfilled portion.
    canvas.drawRRect(capsule, Paint()..color = const Color(0x4dffffff));

    final y = size.height - size.height * level.clamp(0.0, 1.0);
    final tilt = (velocity * .78).clamp(-2.0, 2.0);
    final swell = math.min(2.1, velocity.abs() * .48);
    final liquid = Path()
      ..moveTo(0, y + tilt)
      ..cubicTo(
        size.width * .28, y - swell,
        size.width * .72, y + swell,
        size.width, y - tilt,
      )
      ..lineTo(size.width, size.height)
      ..lineTo(0, size.height)
      ..close();

    // Solid black liquid in both light and dark reader themes.
    // One clipping silhouette; do not paint another inset outline.
    canvas.save();
    canvas.clipRRect(capsule);
    canvas.drawPath(liquid, Paint()..color = Colors.black);
    canvas.restore();
    canvas.drawRRect(
      capsule.deflate(.30),
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = .6
        ..color = const Color(0x88000000),
    );
  }

  @override
  bool shouldRepaint(covariant _BrightnessLiquidPainter old) =>
      old.level != level || old.velocity != velocity;
}

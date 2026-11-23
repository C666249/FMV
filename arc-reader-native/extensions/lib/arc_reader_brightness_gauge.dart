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
    duration: const Duration(milliseconds: 220),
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
        opacity: _visibility,
        child: ScaleTransition(
          scale: _visibility.drive(Tween<double>(begin: .94, end: 1)),
          child: Semantics(
            liveRegion: true,
            label: '阅读亮度 $percent%',
            child: Container(
              key: const ValueKey('arc-liquid-brightness-gauge'),
              width: 96,
              padding: const EdgeInsets.fromLTRB(14, 17, 14, 12),
              decoration: BoxDecoration(
                color: dark
                    ? const Color(0xf02c3b37)
                    : const Color(0xf2f8faf7),
                borderRadius: BorderRadius.circular(29),
                border: Border.all(
                  color: dark
                      ? const Color(0x55dceee7)
                      : const Color(0x99ffffff),
                ),
                boxShadow: const [
                  BoxShadow(
                    color: Color(0x250d3229),
                    blurRadius: 30,
                    offset: Offset(0, 12),
                  ),
                ],
              ),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  SizedBox(
                    width: 52,
                    height: 166,
                    child: CustomPaint(
                      key: const ValueKey('arc-liquid-brightness-fluid'),
                      painter: _BrightnessLiquidPainter(
                        level: _liquid,
                        velocity: widget.reduceMotion ? 0 : _velocity,
                        dark: dark,
                      ),
                    ),
                  ),
                  const SizedBox(height: 13),
                  Text(
                    '$percent%',
                    key: const ValueKey('arc-liquid-brightness-percent'),
                    style: TextStyle(
                      color: dark
                          ? const Color(0xffe9f2ee)
                          : const Color(0xff20312d),
                      fontSize: 18,
                      fontWeight: FontWeight.w700,
                      letterSpacing: -.4,
                      fontFeatures: const [FontFeature.tabularFigures()],
                    ),
                  ),
                ],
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
    required this.dark,
  });
  final double level, velocity;
  final bool dark;

  @override
  void paint(Canvas canvas, Size size) {
    final outer = RRect.fromRectAndRadius(
      Offset.zero & size,
      const Radius.circular(26),
    );
    canvas.drawRRect(
      outer,
      Paint()
        ..color = dark
            ? const Color(0x603d6860)
            : const Color(0xb8dae4dd),
    );
    final inner = Rect.fromLTWH(5, 5, size.width - 10, size.height - 10);
    final tank = RRect.fromRectAndRadius(inner, const Radius.circular(22));
    canvas.save();
    canvas.clipRRect(tank);
    canvas.drawRect(
      inner,
      Paint()
        ..color = dark
            ? const Color(0xff182b27)
            : const Color(0xffe3eee7),
    );
    final y = inner.bottom - inner.height * level.clamp(0.0, 1.0);
    final tilt = (velocity * 3.3).clamp(-7.0, 7.0);
    final swell = math.min(5.0, velocity.abs() * 1.9);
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
      Paint()
        ..shader = LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: dark
              ? const [Color(0xffa8e9d1), Color(0xff488f83)]
              : const [Color(0xff89d9bd), Color(0xff327d70)],
        ).createShader(inner),
    );
    canvas.drawPath(
      meniscus,
      Paint()
        ..color = const Color(0x99ffffff)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.4,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromLTWH(
          inner.left + 3,
          inner.top + 6,
          3,
          inner.height * .57,
        ),
        const Radius.circular(2),
      ),
      Paint()..color = const Color(0x57ffffff),
    );
    canvas.restore();
    canvas.drawRRect(
      outer.deflate(.7),
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.4
        ..color = dark
            ? const Color(0x99ffffff)
            : const Color(0xc9ffffff),
    );
  }

  @override
  bool shouldRepaint(covariant _BrightnessLiquidPainter old) =>
      old.level != level || old.velocity != velocity || old.dark != dark;
}

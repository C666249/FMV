import 'package:flutter/foundation.dart' show ValueListenable, ValueNotifier;
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wenku8_flutter/arc_reader_brightness_gauge.dart';

void main() {
  testWidgets('slosh meter tracks changes and hides after release',
      (tester) async {
    final level = ValueNotifier<double?>(null);
    addTearDown(level.dispose);
    await tester.pumpWidget(MaterialApp(
      home: Scaffold(
        body: Center(child: ArcSloshBrightnessGauge(level: level)),
      ),
    ));
    expect(find.byKey(const ValueKey('arc-liquid-brightness-gauge')),
        findsNothing);
    level.value = .24;
    await tester.pump();
    expect(find.text('24%'), findsOneWidget);
    await tester.pump(const Duration(milliseconds: 300));
    level.value = .86;
    await tester.pump();
    expect(find.text('86%'), findsOneWidget);
    expect(find.byKey(const ValueKey('arc-liquid-brightness-fluid')),
        findsOneWidget);
    level.value = null;
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 400));
    expect(find.byKey(const ValueKey('arc-liquid-brightness-gauge')),
        findsNothing);
  });

  testWidgets('reduced motion still shows accurate brightness',
      (tester) async {
    final level = ValueNotifier<double?>(.375);
    addTearDown(level.dispose);
    await tester.pumpWidget(MaterialApp(
      home: Scaffold(
        body: Center(
          child: ArcSloshBrightnessGauge(level: level, reduceMotion: true),
        ),
      ),
    ));
    expect(find.text('38%'), findsOneWidget);
    level.value = 1;
    await tester.pump();
    expect(find.text('100%'), findsOneWidget);
  });
}

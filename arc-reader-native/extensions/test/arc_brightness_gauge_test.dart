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

  testWidgets('compact monochrome meter has no outer card and fades immediately',
      (tester) async {
    final level = ValueNotifier<double?>(null);
    addTearDown(level.dispose);
    await tester.pumpWidget(MaterialApp(
      home: Scaffold(
        body: Center(child: ArcSloshBrightnessGauge(level: level)),
      ),
    ));
    level.value = .65;
    await tester.pump();
    final gauge = find.byKey(
      const ValueKey('arc-liquid-brightness-gauge'),
    );
    final fluid = find.byKey(
      const ValueKey('arc-liquid-brightness-fluid'),
    );
    final percent = find.byKey(
      const ValueKey('arc-liquid-brightness-percent'),
    );
    expect(gauge, findsOneWidget);
    expect(tester.getSize(fluid), const Size(26, 83));
    expect(tester.getSize(gauge).width, 26);
    expect(tester.getSize(gauge).height, lessThan(120));
    expect(tester.getSize(percent).width, 26);
    expect(find.text('65%'), findsOneWidget);

    // The fade is running in the first animation frame, rather than
    // jumping from absent directly to a fully visible card.
    final fadeFinder = find.ancestor(
      of: gauge,
      matching: find.byType(FadeTransition),
    );
    expect(fadeFinder, findsOneWidget);
    final initial = tester.widget<FadeTransition>(fadeFinder);
    expect(initial.opacity.value, closeTo(0, .01));
    await tester.pump(const Duration(milliseconds: 60));
    final partial = tester.widget<FadeTransition>(fadeFinder);
    expect(partial.opacity.value, greaterThan(.01));
    expect(partial.opacity.value, lessThan(.99));

    await tester.pump(const Duration(milliseconds: 220));
    expect(tester.widget<FadeTransition>(fadeFinder).opacity.value,
        closeTo(1, .01));
    level.value = null;
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 340));
    expect(gauge, findsNothing);
  });

  testWidgets('dark theme uses black and white rather than green',
      (tester) async {
    final level = ValueNotifier<double?>(.42);
    addTearDown(level.dispose);
    await tester.pumpWidget(MaterialApp(
      theme: ThemeData(brightness: Brightness.dark),
      home: Scaffold(
        body: Center(child: ArcSloshBrightnessGauge(level: level)),
      ),
    ));
    final text = tester.widget<Text>(find.text('42%'));
    expect(text.style?.color, Colors.white);
    expect(tester.getSize(
      find.byKey(const ValueKey('arc-liquid-brightness-fluid')),
    ), const Size(26, 83));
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

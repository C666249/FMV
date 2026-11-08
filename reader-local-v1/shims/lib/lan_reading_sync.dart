import 'package:shared_preferences/shared_preferences.dart';
import 'catalog.dart';
import 'library_state.dart';
import 'local_books.dart';

// Arc Reader's LAN feature is intentionally disabled: no socket permission,
// background discovery, or network state is required in this local-only build.
class LanHandoffReceipt {
  const LanHandoffReceipt({this.online});
  final Object? online;
}

class LocalHandoffResolution {
  const LocalHandoffResolution({required this.book, required this.position});
  final Novel book;
  final ReadingPosition position;
}

class DisabledLanHandoff {
  LanHandoffReceipt? get received => null;
  Future<LocalHandoffResolution> resolveReceipt(LanHandoffReceipt receipt) async =>
      throw const FormatException('Arc Reader does not use LAN handoff');
  void dismissReceipt() {}
}

class LanReadingSync {
  LanReadingSync({
    required LibraryState state,
    required SharedPreferences preferences,
    required LocalBookStore? books,
    required NovelRepository repository,
  }) : books = books, repository = repository;
  final LocalBookStore? books;
  final NovelRepository repository;
  final DisabledLanHandoff handoff = DisabledLanHandoff();
  Future<void> initialize() async {}
  void dispose() {}
}

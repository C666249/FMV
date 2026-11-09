import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'catalog.dart';
import 'library_state.dart';
import 'offline_repository.dart';
import 'reading_stats.dart';
import 'app_ui.dart';

class ArcReadingDashboard extends StatelessWidget {
  const ArcReadingDashboard({super.key, required this.state, required this.repository});
  final LibraryState state;
  final NovelRepository repository;

  Novel? _book(int id) {
    if (repository is OfflineNovelRepository) {
      final offline = repository as OfflineNovelRepository;
      final book = offline.local?.book(id) ?? offline.cache.book(id)?.novel;
      if (book != null) return book;
    }
    return state.cachedNovel(id);
  }

  String _duration(int seconds) {
    if (seconds <= 0) return '0 分钟';
    final minutes = (seconds / 60).round();
    return minutes >= 60
        ? '${minutes ~/ 60}小时${minutes % 60}分'
        : '$minutes 分钟';
  }

  @override
  Widget build(BuildContext context) => AnimatedBuilder(
    animation: Listenable.merge([ArcReadingStats.instance, state.historyChanges]),
    builder: (context, _) {
      final stats = ArcReadingStats.instance;
      final now = DateTime.now();
      final theme = Theme.of(context);
      final colors = theme.colorScheme;
      final history = state.readingHistoryIds;
      final displayIds = history.take(3).toList();
      final week = List.generate(7, (i) =>
        DateTime(now.year, now.month, now.day).subtract(Duration(days: 6-i)));
      final month = List.generate(28, (i) =>
        DateTime(now.year, now.month, now.day).subtract(Duration(days: 27-i)));
      final peak = week.map(stats.secondsFor).fold<int>(1, (a,b) => a>b?a:b);
      return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
        Row(children: [
          Expanded(child: _stat(context, '今日阅读', _duration(stats.todaySeconds),
            CupertinoIcons.time)),
          const SizedBox(width: 12),
          Expanded(child: _stat(context, '连续阅读', '${stats.streak} 天',
            CupertinoIcons.flame)),
        ]),
        const SizedBox(height: 16),
        ContentPanel(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Row(children: [
            const Expanded(child: AppText('阅读日历',
              style: TextStyle(fontWeight: FontWeight.w700, fontSize: 15))),
            AppText('最近 28 天', style: TextStyle(
              fontSize: 12, color: colors.onSurfaceVariant)),
          ]),
          const SizedBox(height: 16),
          LayoutBuilder(builder: (context, constraints) {
            final cell = (constraints.maxWidth - 6 * 7) / 7;
            return Wrap(spacing: 7, runSpacing: 7, children: [
              for (final day in month)
                Tooltip(
                  message: '${ArcReadingStats.dateKey(day)} · ${_duration(stats.secondsFor(day))}',
                  child: AnimatedContainer(
                    duration: const Duration(milliseconds: 320),
                    curve: Curves.easeOutCubic,
                    width: cell,
                    height: 22,
                    decoration: BoxDecoration(
                      color: stats.secondsFor(day) == 0
                          ? colors.surfaceContainerHighest
                          : Color.lerp(
                              const Color(0xFFB9DBC0), const Color(0xFF3E8460),
                              (stats.secondsFor(day)/3600).clamp(0.15,1.0),
                            ),
                      borderRadius: BorderRadius.circular(6),
                    ),
                   )),
            ]);
          }),
          const SizedBox(height: 8),
          AppText('颜色越深，阅读越久',style: TextStyle(
            fontSize: 11,color: colors.onSurfaceVariant)),
        ])),
        const SizedBox(height: 16),
        ContentPanel(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          const AppText('阅读节律', style: TextStyle(fontSize: 15,fontWeight: FontWeight.w700)),
          const SizedBox(height: 18),
          SizedBox(height: 92, child: Row(crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              for (final day in week)
                Expanded(child: Column(mainAxisAlignment: MainAxisAlignment.end,children: [
                  Expanded(child: Align(alignment: Alignment.bottomCenter,
                    child: FractionallySizedBox(
                      widthFactor: 0.5,
                      heightFactor: (stats.secondsFor(day)/peak).clamp(.05,1.0),
                      alignment: Alignment.bottomCenter,
                      child: DecoratedBox(decoration: BoxDecoration(
                        color: colors.primary.withValues(alpha: .64),
                        borderRadius: BorderRadius.circular(6),
                      )),
                    ))),
                  const SizedBox(height: 8),
                  AppText('日一二三四五六'[day.weekday%7],
                    style: TextStyle(fontSize: 11,color:colors.onSurfaceVariant)),
                ])),
            ],
          )),
        ])),
        const SizedBox(height: 16),
        ContentPanel(child: Column(crossAxisAlignment: CrossAxisAlignment.start,children: [
          const AppText('最近阅读',style: TextStyle(fontSize:15,fontWeight:FontWeight.w700)),
          const SizedBox(height: 12),
          if (displayIds.isEmpty)
            AppText('还没有阅读记录',style: TextStyle(
              fontSize:12,color:colors.onSurfaceVariant)),
          for (final id in displayIds) ...[
            Builder(builder: (context) {
              final book = _book(id);
              final count = book == null ? 0
                  : (book.chapters.isNotEmpty ? book.chapters.length : book.chapterCount);
              final chapter = book == null ? state.chapterFor(id)
                  : state.chapterForNovel(book);
              final fraction = state.positionFor(id)?.fraction ?? 0.0;
              final progress = count == 0 ? 0.0
                  : ((chapter + fraction)/count).clamp(0.0,1.0);
              return Padding(padding: const EdgeInsets.symmetric(vertical:7),
                child: Column(crossAxisAlignment: CrossAxisAlignment.start,children: [
                  Row(children:[
                    Expanded(child: AppText(book?.title ?? '书籍 $id',
                      maxLines:1,overflow:TextOverflow.ellipsis,
                      style: const TextStyle(fontWeight:FontWeight.w600))),
                    AppText(count > 0 ? '${(progress*100).round()}%' : '第${chapter+1}章',
                      style: TextStyle(fontSize:12,color:colors.onSurfaceVariant)),
                  ]),
                  const SizedBox(height: 7),
                  ClipRRect(borderRadius:BorderRadius.circular(4),
                    child: LinearProgressIndicator(value: progress,
                      minHeight:5,backgroundColor:colors.surfaceContainerHighest)),
                ]));
            }),
          ],
          if (displayIds.isNotEmpty) ...[
            const SizedBox(height: 8),
            AppText('总进度按章节及章节内位置估算',
              style: TextStyle(fontSize:11,color:colors.onSurfaceVariant)),
          ],
        ])),
      ]);
    },
  );

  Widget _stat(BuildContext context,String label,String value,IconData icon) {
    final colors=Theme.of(context).colorScheme;
    return ContentPanel(child: Column(
      crossAxisAlignment:CrossAxisAlignment.start,children:[
        Row(children:[
          Icon(icon,size:16,color:colors.onSurfaceVariant),
          const SizedBox(width:7),
          Expanded(child:AppText(label,style:TextStyle(
            fontSize:12,color:colors.onSurfaceVariant))),
        ]),
        const SizedBox(height:12),
        AppText(value,style: const TextStyle(fontWeight:FontWeight.w800,fontSize:21)),
      ],
    ));
  }
}

/// Short, non-disruptive elastic rebound on returning from settings/details.
/// Uses the parent Navigator's secondary animation and respects reduce motion.
class ArcReturnJelly extends StatelessWidget {
  const ArcReturnJelly({super.key, required this.child});
  final Widget child;
  @override
  Widget build(BuildContext context) {
    final route = ModalRoute.of(context);
    final motion = route?.secondaryAnimation;
    if (motion == null || MediaQuery.disableAnimationsOf(context)) return child;
    return AnimatedBuilder(
      animation: motion,
      child: child,
      builder: (context, content) {
        final response = NovelMotion.jelly(1-motion.value);
        return Transform.scale(
          scale: 1+0.018*response,
          child: content,
        );
      },
    );
  }
}

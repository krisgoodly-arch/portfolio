import 'package:flutter/material.dart';

void main() => runApp(const FlutterPulseApp());

class FlutterPulseApp extends StatelessWidget {
  const FlutterPulseApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'FlutterPulse',
      debugShowCheckedModeBanner: false,
      theme: ThemeData.dark(useMaterial3: true).copyWith(
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF10B981),
          brightness: Brightness.dark,
        ),
        scaffoldBackgroundColor: const Color(0xFF0D1117),
      ),
      home: const DashboardPage(),
    );
  }
}

class DashboardPage extends StatefulWidget {
  const DashboardPage({super.key});

  @override
  State<DashboardPage> createState() => _DashboardPageState();
}

class _DashboardPageState extends State<DashboardPage> {
  final List<_Habit> _habits = [
    _Habit('API health check', true),
    _Habit('Review PR queue', true),
    _Habit('Deploy staging build', false),
  ];

  @override
  Widget build(BuildContext context) {
    final done = _habits.where((h) => h.done).length;
    final pct = (_habits.isEmpty ? 0 : (done / _habits.length * 100).round());

    return Scaffold(
      appBar: AppBar(title: const Text('FlutterPulse')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Card(
              color: const Color(0xFF161D2A),
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text('DAILY COMPLETION', style: TextStyle(fontSize: 11, color: Colors.white54)),
                    const SizedBox(height: 6),
                    Text('$pct%', style: const TextStyle(fontSize: 34, fontWeight: FontWeight.bold, color: Color(0xFF10B981))),
                    const SizedBox(height: 10),
                    LinearProgressIndicator(value: _habits.isEmpty ? 0 : done / _habits.length),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            Expanded(
              child: ListView.builder(
                itemCount: _habits.length,
                itemBuilder: (_, i) {
                  final h = _habits[i];
                  return CheckboxListTile(
                    value: h.done,
                    title: Text(h.title),
                    onChanged: (v) => setState(() => h.done = v ?? false),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _Habit {
  _Habit(this.title, this.done);
  final String title;
  bool done;
}

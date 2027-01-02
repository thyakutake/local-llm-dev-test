import 'package:design_register/document_link.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('DR-005 未登録から資料を開くまで', (tester) async {
    final opened = <Uri>[];
    Future<bool> open(Uri uri) async {
      opened.add(uri);
      return true;
    }
    Future<void> render(String? url) async {
      await tester.pumpWidget(MaterialApp(home: Scaffold(body: documentLink(url, open))));
      await tester.pumpAndSettle();
    }
    for (final url in [null, '']) {
      await render(url);
      expect(find.text('未登録'), findsOneWidget);
      expect(find.text('資料を開く'), findsNothing);
    }
    const url = 'https://example.org/ledger';
    await render(url);
    expect(opened, isEmpty);
    await tester.tap(find.text('資料を開く'));
    await tester.pumpAndSettle();
    expect(opened, [Uri.parse(url)]);
  });
}
